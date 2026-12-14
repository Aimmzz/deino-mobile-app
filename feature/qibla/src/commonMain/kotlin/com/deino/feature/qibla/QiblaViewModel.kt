package com.deino.feature.qibla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.platform.compass.Compass
import com.deino.core.platform.compass.CompassReading
import com.deino.core.platform.location.Coordinates
import com.deino.core.prayer.domain.PrayerRepository
import com.deino.core.prayer.qibla.QiblaRepository
import com.deino.core.prayer.qibla.RefreshResult
import com.deino.core.prayer.qibla.qiblaBearing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LocateStatus { Idle, Locating, NoPermission, LocationOff, Failed }

data class QiblaUiState(
    val loading: Boolean = true,
    val position: Coordinates? = null,
    val cityName: String? = null,
    val usesDevicePosition: Boolean = false,
    /** Arah kiblat, derajat dari utara sejati. */
    val bearing: Double? = null,
    val compassSupported: Boolean = true,
    val reading: CompassReading? = null,
    val locate: LocateStatus = LocateStatus.Idle,
    val canLocate: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class QiblaViewModel(
    private val repository: QiblaRepository,
    private val prayers: PrayerRepository,
    private val compass: Compass,
) : ViewModel() {
    private val locate = MutableStateFlow(LocateStatus.Idle)
    private val loading = MutableStateFlow(true)

    private val readings = repository.savedPosition.flatMapLatest { position ->
        if (position == null || !compass.isSupported) flowOf(null) else compass.readings(position).onStart<CompassReading?> { emit(null) }
    }

    val state: StateFlow<QiblaUiState> = combine(
        repository.savedPosition,
        prayers.location,
        readings,
        combine(locate, loading, repository.usesDevicePosition) { a, b, c -> Triple(a, b, c) },
    ) { position, city, reading, (locateStatus, isLoading, fromDevice) ->
        QiblaUiState(
            loading = isLoading && position == null,
            position = position,
            cityName = city?.name,
            usesDevicePosition = fromDevice,
            bearing = position?.let(::qiblaBearing),
            compassSupported = compass.isSupported,
            reading = reading,
            locate = locateStatus,
            canLocate = repository.canUseDevice,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QiblaUiState())

    init {
        viewModelScope.launch {
            // Tanpa posisi HP, perkirakan dari kab/kota jadwal sholat; ikut berubah bila kab/kotanya diganti.
            prayers.location.collect {
                repository.refreshFromCityIfNeeded()
                loading.value = false
            }
        }
    }

    /** Dipanggil setelah UI meminta izin lokasi; [granted] adalah hasilnya. */
    fun useDeviceLocation(granted: Boolean) {
        if (!granted) {
            locate.value = LocateStatus.NoPermission
            return
        }
        viewModelScope.launch {
            locate.value = LocateStatus.Locating
            locate.value = when (repository.refreshFromDevice()) {
                RefreshResult.Updated -> LocateStatus.Idle
                RefreshResult.NoPermission -> LocateStatus.NoPermission
                RefreshResult.LocationOff -> LocateStatus.LocationOff
                RefreshResult.Failed -> LocateStatus.Failed
            }
        }
    }
}

