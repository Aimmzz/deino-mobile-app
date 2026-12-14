package com.deino.feature.prayer.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.common.result.AppError
import com.deino.core.common.result.AppResult
import com.deino.core.datastore.PrayerLocation
import com.deino.core.platform.location.DeviceLocator
import com.deino.core.platform.location.LocateResult
import com.deino.core.prayer.domain.PrayerRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SearchStatus { Idle, Searching, Done, Offline, Failed }

/** Hasil tombol "Gunakan lokasiku". */
enum class LocateStatus { Idle, Locating, Found, PermissionDenied, LocationOff, NotRecognized, Offline, Failed }

data class LocationUiState(
    val query: String = "",
    val results: List<PrayerLocation> = emptyList(),
    val selected: PrayerLocation? = null,
    val status: SearchStatus = SearchStatus.Idle,
    /** Sudah punya lokasi sebelumnya, jadi layar bisa ditutup tanpa memilih. */
    val canGoBack: Boolean = false,
    val canLocate: Boolean = false,
    val locateStatus: LocateStatus = LocateStatus.Idle,
)

@OptIn(FlowPreview::class)
class LocationViewModel(
    private val repository: PrayerRepository,
    private val locator: DeviceLocator,
) : ViewModel() {

    private val _state = MutableStateFlow(LocationUiState(canLocate = locator.isSupported))
    val state: StateFlow<LocationUiState> = _state.asStateFlow()

    private val _saved = Channel<Unit>(Channel.BUFFERED)
    val saved: Flow<Unit> = _saved.receiveAsFlow()

    init {
        viewModelScope.launch {
            val current = repository.location.first()
            _state.update { it.copy(selected = current, canGoBack = current != null) }
        }
        _state.map { it.query.trim() }
            .distinctUntilChanged()
            .debounce(SEARCH_DELAY_MS)
            .onEach(::search)
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query, locateStatus = LocateStatus.Idle) }
    }

    /** Dipanggil setelah UI meminta izin lokasi; [permitted] adalah hasilnya. */
    fun useMyLocation(permitted: Boolean) {
        if (!permitted) {
            _state.update { it.copy(locateStatus = LocateStatus.PermissionDenied) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(locateStatus = LocateStatus.Locating) }
            val status = when (val located = locator.currentArea()) {
                LocateResult.NoPermission -> LocateStatus.PermissionDenied
                LocateResult.LocationOff -> LocateStatus.LocationOff
                LocateResult.Failed -> LocateStatus.Failed
                is LocateResult.Found -> when (val match = repository.findLocation(located.area)) {
                    is AppResult.Failure -> if (match.error == AppError.Offline) LocateStatus.Offline else LocateStatus.Failed
                    is AppResult.Success -> match.data?.let { found ->
                        _state.update {
                            it.copy(query = "", results = listOf(found), selected = found, status = SearchStatus.Idle)
                        }
                        LocateStatus.Found
                    } ?: LocateStatus.NotRecognized
                }
            }
            _state.update { it.copy(locateStatus = status) }
        }
    }

    fun onSelect(location: PrayerLocation) {
        _state.update { it.copy(selected = location) }
    }

    fun save() {
        val selected = _state.value.selected ?: return
        viewModelScope.launch {
            repository.setLocation(selected)
            _saved.send(Unit)
        }
    }

    private suspend fun search(query: String) {
        if (query.length < MIN_QUERY) {
            // Hasil dari GPS tetap ditampilkan sampai pengguna mulai mengetik.
            if (_state.value.locateStatus != LocateStatus.Found) {
                _state.update { it.copy(results = emptyList(), status = SearchStatus.Idle) }
            }
            return
        }
        _state.update { it.copy(status = SearchStatus.Searching) }
        when (val result = repository.searchLocations(query)) {
            is AppResult.Success -> _state.update { it.copy(results = result.data, status = SearchStatus.Done) }
            is AppResult.Failure -> _state.update {
                it.copy(
                    results = emptyList(),
                    status = if (result.error == AppError.Offline) SearchStatus.Offline else SearchStatus.Failed,
                )
            }
        }
    }

    private companion object {
        const val SEARCH_DELAY_MS = 400L
        const val MIN_QUERY = 3
    }
}
