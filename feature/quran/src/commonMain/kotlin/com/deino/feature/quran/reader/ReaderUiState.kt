package com.deino.feature.quran.reader

import com.deino.core.datastore.QuranReaderMode
import com.deino.core.quran.domain.model.Ayah
import com.deino.core.quran.domain.model.Bookmark
import com.deino.core.quran.domain.model.BookmarkLabel
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.model.Surah
import com.deino.core.quran.domain.model.Tafsir

data class ReaderUiState(
    val mode: QuranReaderMode = QuranReaderMode.PerAyah,
    val surah: Surah? = null,
    val ayahs: List<Ayah> = emptyList(),
    /** Semua surah, untuk kepala surah di mode halaman. */
    val surahs: Map<Int, Surah> = emptyMap(),
    /** Ayat paling atas yang terlihat di mode per ayat. */
    val currentAyah: Int = 1,
    /** Halaman mushaf yang terbuka di mode halaman (1..604). */
    val currentPage: Int = 1,
    val fontScale: Float = 1f,
    /** Terakhir dibaca saat layar dibuka, hanya bila di surah ini. Dipakai untuk banner. */
    val lastReadBanner: LastRead? = null,
    val bookmarks: Map<Int, Bookmark> = emptyMap(),
    val labels: List<BookmarkLabel> = emptyList(),
    val sheet: ReaderSheet? = null,
    val audio: AudioUi? = null,
    /** Ayat yang perlu digulir ke layar di mode per ayat; dihapus lewat [ReaderAction.ScrollHandled]. */
    val pendingScroll: AyahRef? = null,
) {
    private val currentAyahData: Ayah? get() = ayahs.firstOrNull { it.ayahNumber == currentAyah }

    val subtitle: String
        get() = when (mode) {
            QuranReaderMode.PerAyah -> currentAyahData?.let { "Juz ${it.juz}, halaman ${it.page}" }.orEmpty()
            QuranReaderMode.Page -> "Halaman $currentPage"
        }
}

data class AyahRef(val surahNumber: Int, val ayahNumber: Int)

sealed interface ReaderSheet {
    data class Actions(val ayah: Ayah) : ReaderSheet

    data class TafsirSheet(val ayah: Ayah, val source: TafsirSource, val content: TafsirContent) : ReaderSheet

    data object FontSize : ReaderSheet
}

enum class TafsirSource(val title: String) {
    Kemenag("Kemenag"),
    QuraishShihab("Quraish Shihab"),
    Jalalayn("Jalalayn"),
}

sealed interface TafsirContent {
    data object Loading : TafsirContent
    data class Loaded(val tafsir: Tafsir) : TafsirContent
    data object Offline : TafsirContent
    data object ServerBusy : TafsirContent
    data object Failed : TafsirContent
}

data class AudioUi(
    val surahName: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val status: AudioStatus,
    val progress: Float = 0f,
)

enum class AudioStatus { Loading, Playing, Paused, Error }

sealed interface ReaderAction {
    data class SetMode(val mode: QuranReaderMode) : ReaderAction
    data class VisibleAyahChanged(val ayahNumber: Int) : ReaderAction
    data class PageChanged(val page: Int) : ReaderAction
    data object ScrollHandled : ReaderAction
    data object JumpToLastRead : ReaderAction

    data class OpenActions(val ayah: Ayah) : ReaderAction
    data object DismissSheet : ReaderAction
    data class ToggleBookmark(val ayah: Ayah) : ReaderAction
    data class SelectLabel(val ayah: Ayah, val labelId: Long) : ReaderAction
    data class CreateLabel(val ayah: Ayah, val name: String, val colorKey: String) : ReaderAction

    data class OpenTafsir(val ayah: Ayah) : ReaderAction
    data class SelectTafsirSource(val source: TafsirSource) : ReaderAction
    data object RetryTafsir : ReaderAction

    data class Play(val ayah: Ayah) : ReaderAction
    data object TogglePlayPause : ReaderAction
    data object RetryAudio : ReaderAction
    data object StopAudio : ReaderAction

    data class Copy(val ayah: Ayah) : ReaderAction
    data class Share(val ayah: Ayah) : ReaderAction

    data object OpenFontSize : ReaderAction
    data class SetFontScale(val scale: Float) : ReaderAction
}

sealed interface ReaderEffect {
    data class Message(val text: String) : ReaderEffect
}
