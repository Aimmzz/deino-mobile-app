package com.deino.feature.quran.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.datastore.QuranReaderMode
import com.deino.core.platform.audio.AudioPlaybackState
import com.deino.core.platform.audio.AudioPlayer
import com.deino.core.platform.connectivity.ConnectivityObserver
import com.deino.core.platform.share.TextSharer
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.QuranConstants
import com.deino.core.quran.domain.model.Tafsir
import com.deino.core.quran.domain.reading.BookmarkRepository
import com.deino.core.quran.domain.reading.LastReadRepository
import com.deino.core.quran.domain.reading.QuranReadingRepository
import com.deino.core.quran.domain.reading.TafsirRepository
import com.deino.core.quran.domain.tilawah.TilawahRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Layar baca: mode per ayat (satu surah) dan mode halaman (604 halaman mushaf).
 * Teks selalu dari Room; tafsir dan audio diambil dari internet hanya saat diminta.
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class ReaderViewModel(
    initialSurah: Int,
    initialAyah: Int,
    private val reading: QuranReadingRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val tafsirRepository: TafsirRepository,
    private val lastReadRepository: LastReadRepository,
    private val tilawahRepository: TilawahRepository,
    private val settings: AppSettingsRepository,
    private val audioPlayer: AudioPlayer,
    private val sharer: TextSharer,
    connectivity: ConnectivityObserver,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ReaderUiState(
            currentAyah = initialAyah.coerceAtLeast(1),
            pendingScroll = initialAyah.takeIf { it > 1 }?.let { AyahRef(initialSurah, it) },
        ),
    )
    val state: StateFlow<ReaderUiState> = _state.asStateFlow()

    private val _effects = Channel<ReaderEffect>(Channel.BUFFERED)
    val effects: Flow<ReaderEffect> = _effects.receiveAsFlow()

    private val surahNumber = MutableStateFlow(initialSurah)
    private val tafsirCache = mutableMapOf<Pair<Int, Int>, Tafsir>()
    private var tafsirJob: Job? = null
    private val isOnline = connectivity.isOnline.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        surahNumber.flatMapLatest { reading.surah(it) }
            .onEach { surah -> _state.update { it.copy(surah = surah) } }
            .launchIn(viewModelScope)
        surahNumber.flatMapLatest { reading.ayahs(it) }
            .onEach { ayahs -> _state.update { it.copy(ayahs = ayahs) } }
            .launchIn(viewModelScope)
        surahNumber.flatMapLatest { bookmarkRepository.bookmarksInSurah(it) }
            .onEach { bookmarks -> _state.update { it.copy(bookmarks = bookmarks) } }
            .launchIn(viewModelScope)
        reading.surahs
            .onEach { list -> _state.update { it.copy(surahs = list.associateBy { s -> s.number }) } }
            .launchIn(viewModelScope)
        bookmarkRepository.labels
            .onEach { labels -> _state.update { it.copy(labels = labels) } }
            .launchIn(viewModelScope)
        settings.arabicFontScale
            .onEach { scale -> _state.update { it.copy(fontScale = scale) } }
            .launchIn(viewModelScope)
        audioPlayer.state.onEach(::onAudioState).launchIn(viewModelScope)

        viewModelScope.launch {
            val mode = settings.quranReaderMode.first()
            val lastRead = lastReadRepository.lastRead.first()
            val startAyah = initialAyah.coerceAtLeast(1)
            val page = reading.ayah(initialSurah, startAyah)?.page ?: 1
            _state.update {
                it.copy(
                    mode = mode,
                    currentPage = page,
                    lastReadBanner = lastRead?.takeIf { lr -> lr.surahNumber == initialSurah && initialAyah <= 0 },
                )
            }
            if (initialAyah > 0) lastReadRepository.save(initialSurah, startAyah)
            observeReadingPosition()
            recordPagesRead()
        }
    }

    fun onAction(action: ReaderAction) {
        when (action) {
            is ReaderAction.SetMode -> setMode(action.mode)
            is ReaderAction.VisibleAyahChanged -> _state.update { it.copy(currentAyah = action.ayahNumber) }
            is ReaderAction.PageChanged -> onPageChanged(action.page)
            ReaderAction.ScrollHandled -> _state.update { it.copy(pendingScroll = null) }
            ReaderAction.JumpToLastRead -> _state.value.lastReadBanner?.let { lr ->
                _state.update { it.copy(pendingScroll = AyahRef(lr.surahNumber, lr.ayahNumber), lastReadBanner = null) }
            }

            is ReaderAction.OpenActions -> _state.update { it.copy(sheet = ReaderSheet.Actions(action.ayah)) }
            ReaderAction.DismissSheet -> {
                tafsirJob?.cancel()
                _state.update { it.copy(sheet = null) }
            }
            is ReaderAction.ToggleBookmark -> viewModelScope.launch {
                val wasBookmarked = _state.value.bookmarks.containsKey(action.ayah.ayahNumber)
                bookmarkRepository.toggle(action.ayah.surahNumber, action.ayah.ayahNumber)
                if (!wasBookmarked) _effects.send(ReaderEffect.Message("Ayat ${action.ayah.ayahNumber} disimpan ke bookmark"))
            }
            is ReaderAction.SelectLabel -> viewModelScope.launch {
                val current = _state.value.bookmarks[action.ayah.ayahNumber]?.labelId
                val newLabel = action.labelId.takeIf { it != current }
                bookmarkRepository.setLabel(action.ayah.surahNumber, action.ayah.ayahNumber, newLabel)
            }
            is ReaderAction.CreateLabel -> viewModelScope.launch {
                val id = bookmarkRepository.createLabel(action.name, action.colorKey)
                if (id == null) {
                    _effects.send(ReaderEffect.Message("Label \"${action.name.trim()}\" sudah ada"))
                } else {
                    bookmarkRepository.setLabel(action.ayah.surahNumber, action.ayah.ayahNumber, id)
                }
            }

            is ReaderAction.OpenTafsir -> openTafsir(action.ayah, TafsirSource.Kemenag)
            is ReaderAction.SelectTafsirSource -> _state.update { state ->
                val sheet = state.sheet as? ReaderSheet.TafsirSheet ?: return@update state
                state.copy(sheet = sheet.copy(source = action.source))
            }
            ReaderAction.RetryTafsir -> (_state.value.sheet as? ReaderSheet.TafsirSheet)?.let {
                openTafsir(it.ayah, it.source)
            }

            is ReaderAction.Play -> play(action.ayah)
            ReaderAction.TogglePlayPause -> when (_state.value.audio?.status) {
                AudioStatus.Playing -> audioPlayer.pause()
                AudioStatus.Paused -> audioPlayer.resume()
                else -> Unit
            }
            ReaderAction.RetryAudio -> _state.value.audio?.let { audio ->
                viewModelScope.launch { reading.ayah(audio.surahNumber, audio.ayahNumber)?.let(::play) }
            }
            ReaderAction.StopAudio -> {
                audioPlayer.stop()
                _state.update { it.copy(audio = null) }
            }

            is ReaderAction.Copy -> {
                sharer.copy(action.ayah.shareText())
                _state.update { it.copy(sheet = null) }
                viewModelScope.launch { _effects.send(ReaderEffect.Message("Ayat disalin")) }
            }
            is ReaderAction.Share -> {
                _state.update { it.copy(sheet = null) }
                sharer.share(action.ayah.shareText())
            }

            ReaderAction.OpenFontSize -> _state.update { it.copy(sheet = ReaderSheet.FontSize) }
            is ReaderAction.SetFontScale -> viewModelScope.launch { settings.setArabicFontScale(action.scale) }
        }
    }

    private fun setMode(mode: QuranReaderMode) {
        val current = _state.value
        if (mode == current.mode) return
        viewModelScope.launch {
            settings.setQuranReaderMode(mode)
            when (mode) {
                QuranReaderMode.Page -> {
                    val page = current.ayahs.firstOrNull { it.ayahNumber == current.currentAyah }?.page
                        ?: current.currentPage
                    _state.update { it.copy(mode = mode, currentPage = page) }
                }
                QuranReaderMode.PerAyah -> {
                    val first = reading.firstAyahOfPage(current.currentPage)
                    if (first != null) surahNumber.value = first.surahNumber
                    _state.update {
                        it.copy(
                            mode = mode,
                            currentAyah = first?.ayahNumber ?: 1,
                            pendingScroll = first?.let { a -> AyahRef(a.surahNumber, a.ayahNumber) },
                        )
                    }
                }
            }
        }
    }

    private fun onPageChanged(page: Int) {
        _state.update { it.copy(currentPage = page) }
        viewModelScope.launch {
            val first = reading.firstAyahOfPage(page) ?: return@launch
            // Judul mengikuti surah di awal halaman.
            if (first.surahNumber != surahNumber.value) surahNumber.value = first.surahNumber
        }
    }

    /** Simpan posisi baca otomatis setelah pengguna berhenti menggulir sebentar. */
    private fun observeReadingPosition() {
        state.map { s ->
            when (s.mode) {
                QuranReaderMode.PerAyah -> s.surah?.let { surah -> surah.number to s.currentAyah }
                QuranReaderMode.Page -> s.currentPage.let { page -> -page to 0 }
            }
        }
            .filterNotNull()
            .distinctUntilChanged()
            .drop(1)
            .debounce(SAVE_POSITION_DELAY_MS)
            .onEach { (key, ayah) ->
                if (key > 0) {
                    lastReadRepository.save(key, ayah)
                } else {
                    reading.firstAyahOfPage(-key)?.let { lastReadRepository.save(it.surahNumber, it.ayahNumber) }
                }
            }
            .launchIn(viewModelScope)
    }

    /** Halaman dicatat sebagai dibaca setelah terbuka cukup lama, untuk progres khatam dan target. */
    private fun recordPagesRead() {
        viewModelScope.launch {
            state.map { s ->
                when (s.mode) {
                    QuranReaderMode.PerAyah -> s.ayahs.firstOrNull { it.ayahNumber == s.currentAyah }?.page
                    QuranReaderMode.Page -> s.currentPage
                }
            }
                .filterNotNull()
                .distinctUntilChanged()
                .collectLatest { page ->
                    delay(PAGE_READ_DWELL_MS)
                    tilawahRepository.recordPageRead(page)
                }
        }
    }

    private fun openTafsir(ayah: Ayah, source: TafsirSource) {
        val key = ayah.surahNumber to ayah.ayahNumber
        val cached = tafsirCache[key]
        if (cached != null) {
            _state.update { it.copy(sheet = ReaderSheet.TafsirSheet(ayah, source, TafsirContent.Loaded(cached))) }
            return
        }
        _state.update { it.copy(sheet = ReaderSheet.TafsirSheet(ayah, source, TafsirContent.Loading)) }
        tafsirJob?.cancel()
        tafsirJob = viewModelScope.launch {
            val content = if (!isOnline.value) {
                TafsirContent.Offline
            } else {
                when (val result = tafsirRepository.tafsir(ayah.surahNumber, ayah.ayahNumber)) {
                    is AppResult.Success -> {
                        tafsirCache[key] = result.data
                        TafsirContent.Loaded(result.data)
                    }
                    is AppResult.Failure -> when (result.error) {
                        AppError.Offline -> TafsirContent.Offline
                        is AppError.RateLimited -> TafsirContent.ServerBusy
                        else -> TafsirContent.Failed
                    }
                }
            }
            _state.update { state ->
                val sheet = state.sheet as? ReaderSheet.TafsirSheet ?: return@update state
                if (sheet.ayah != ayah) state else state.copy(sheet = sheet.copy(content = content))
            }
        }
    }

    private fun play(ayah: Ayah) {
        val surahName = _state.value.surahs[ayah.surahNumber]?.nameLatin.orEmpty()
        val base = AudioUi(surahName, ayah.surahNumber, ayah.ayahNumber, AudioStatus.Loading)
        _state.update { it.copy(audio = base, sheet = null) }
        if (!isOnline.value) {
            audioPlayer.stop()
            _state.update { it.copy(audio = base.copy(status = AudioStatus.Error)) }
            return
        }
        audioPlayer.play(ayah.audioUrl)
    }

    private fun onAudioState(playback: AudioPlaybackState) {
        val audio = _state.value.audio ?: return
        when (playback) {
            AudioPlaybackState.Idle -> Unit
            is AudioPlaybackState.Loading -> _state.update { it.copy(audio = audio.copy(status = AudioStatus.Loading)) }
            is AudioPlaybackState.Playing -> _state.update {
                it.copy(audio = audio.copy(status = AudioStatus.Playing, progress = playback.fraction()))
            }
            is AudioPlaybackState.Paused -> _state.update {
                it.copy(audio = audio.copy(status = AudioStatus.Paused, progress = playback.fraction()))
            }
            is AudioPlaybackState.Error -> _state.update { it.copy(audio = audio.copy(status = AudioStatus.Error)) }
            is AudioPlaybackState.Completed -> playNext(audio)
        }
    }

    /** Lanjut ke ayat berikutnya di surah yang sama; berhenti di akhir surah. */
    private fun playNext(audio: AudioUi) {
        viewModelScope.launch {
            val next = reading.ayah(audio.surahNumber, audio.ayahNumber + 1)
            if (next == null) {
                _state.update { it.copy(audio = null) }
                return@launch
            }
            if (_state.value.mode == QuranReaderMode.PerAyah && next.surahNumber == surahNumber.value) {
                _state.update { it.copy(pendingScroll = AyahRef(next.surahNumber, next.ayahNumber)) }
            }
            play(next)
        }
    }

    /** Ayat-ayat satu halaman mushaf, untuk mode halaman. */
    fun pageAyahs(page: Int): Flow<List<Ayah>> = reading.pageAyahs(page)

    private fun Ayah.shareText(): String {
        val surahName = _state.value.surahs[surahNumber]?.nameLatin.orEmpty()
        return "$textArabic\n\n$translation\n\n(QS. $surahName $surahNumber:$ayahNumber)"
    }

    override fun onCleared() {
        audioPlayer.release()
    }

    private companion object {
        const val SAVE_POSITION_DELAY_MS = 800L

        // Cukup lama untuk benar-benar membaca, bukan sekadar menggeser lewat.
        const val PAGE_READ_DWELL_MS = 15_000L
    }
}

private fun AudioPlaybackState.Playing.fraction(): Float =
    if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

private fun AudioPlaybackState.Paused.fraction(): Float =
    if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

internal val TOTAL_PAGES = QuranConstants.TOTAL_PAGES
