package com.kanu.foodie.ui.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class OrderStatus {
    ORDER_RECEIVED,
    PREPARING,
    ON_THE_WAY,
    NEARBY,
    DELIVERED
}

data class DriverLocation(
    val name: String = "Boru Golicha",
    val phone: String = "+251 (982) 9112-58",
    val vehicle: String = "Toyota Prius (White - #7A9B)",
    val distanceMeters: Int = 2200, // Distance from user's address
    val isNearGeofence: Boolean = false, // True if distance <= 500m
    val status: OrderStatus = OrderStatus.ON_THE_WAY,
    val isSimulating: Boolean = true
)

class TrackingViewModel : ViewModel() {

    private val _driverState = MutableStateFlow(DriverLocation())
    val driverState: StateFlow<DriverLocation> = _driverState.asStateFlow()

    private var simulationJob: Job? = null

    init {
        startSimulation()
    }

    fun startSimulation() {
        simulationJob?.cancel()
        _driverState.value = _driverState.value.copy(isSimulating = true)

        simulationJob = viewModelScope.launch {
            while (_driverState.value.distanceMeters > 0 && _driverState.value.isSimulating) {
                delay(1200) // update every 1.2 seconds
                val currentDist = _driverState.value.distanceMeters
                val nextDist = (currentDist - 120).coerceAtLeast(0)

                val nearGeofence = nextDist <= 500
                val status = when {
                    nextDist == 0 -> OrderStatus.DELIVERED
                    nextDist <= 500 -> OrderStatus.NEARBY
                    nextDist <= 1500 -> OrderStatus.ON_THE_WAY
                    else -> OrderStatus.PREPARING
                }

                _driverState.value = _driverState.value.copy(
                    distanceMeters = nextDist,
                    isNearGeofence = nearGeofence,
                    status = status
                )

                if (nextDist == 0) {
                    _driverState.value = _driverState.value.copy(isSimulating = false)
                    break
                }
            }
        }
    }

    fun toggleSimulation() {
        if (_driverState.value.isSimulating) {
            simulationJob?.cancel()
            _driverState.value = _driverState.value.copy(isSimulating = false)
        } else {
            if (_driverState.value.distanceMeters == 0) {
                _driverState.value = _driverState.value.copy(distanceMeters = 2200)
            }
            startSimulation()
        }
    }

    fun updateDistance(distance: Int) {
        simulationJob?.cancel()
        val nearGeofence = distance <= 500
        val status = when {
            distance == 0 -> OrderStatus.DELIVERED
            distance <= 500 -> OrderStatus.NEARBY
            distance <= 1500 -> OrderStatus.ON_THE_WAY
            else -> OrderStatus.PREPARING
        }
        _driverState.value = _driverState.value.copy(
            distanceMeters = distance,
            isNearGeofence = nearGeofence,
            status = status,
            isSimulating = false
        )
    }

    fun resetTracker() {
        simulationJob?.cancel()
        _driverState.value = DriverLocation()
        startSimulation()
    }
}
