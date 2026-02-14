package com.nec.dxcluster.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nec.dxcluster.DXClusterApp
import com.nec.dxcluster.data.model.DXCluster
import com.nec.dxcluster.data.model.DXSpot
import com.nec.dxcluster.network.ClusterConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DXClusterApp
    private val connections = ConcurrentHashMap<String, ClusterConnection>()

    private val _spots = MutableStateFlow<List<DXSpot>>(emptyList())
    val spots: StateFlow<List<DXSpot>> = _spots

    private val _clusters = MutableStateFlow<List<DXCluster>>(getDefaultClusters())
    val clusters: StateFlow<List<DXCluster>> = _clusters

    val callsign: String get() = app.getCallsign()

    private fun getDefaultClusters(): List<DXCluster> {
        return listOf(
            DXCluster(name = "VE7CC", host = "ve7cc.net", port = 23, enabled = true),
            DXCluster(name = "IZ3MEZ", host = "cluster.iz3mez.it", port = 8000, enabled = true),
            DXCluster(name = "HamQTH", host = "hamqth.com", port = 7300, enabled = true)
        )
    }

    fun startConnections() {
        val currentCallsign = app.getCallsign()
        val loginCommands = app.getLoginCommands()

        _clusters.value.filter { it.enabled }.forEach { cluster ->
            if (!connections.containsKey(cluster.id)) {
                val connection = ClusterConnection(cluster, currentCallsign, loginCommands, viewModelScope)
                connections[cluster.id] = connection

                viewModelScope.launch {
                    connection.spots.collect { spot ->
                        addSpot(spot)
                    }
                }

                connection.connect()
            }
        }
    }

    fun stopConnections() {
        connections.values.forEach { it.disconnect() }
        connections.clear()
    }

    private fun addSpot(spot: DXSpot) {
        _spots.update { current ->
            val isDuplicate = current.any {
                it.dxCall == spot.dxCall &&
                it.frequency == spot.frequency &&
                (Date().time - it.timestamp.time) < 300000
            }
            if (isDuplicate) current
            else (listOf(spot) + current).take(500)
        }
    }

    fun toggleCluster(clusterId: String) {
        _clusters.update { clusters ->
            clusters.map { cluster ->
                if (cluster.id == clusterId) {
                    val newEnabled = !cluster.enabled
                    if (newEnabled) {
                        val conn = ClusterConnection(cluster, callsign, app.getLoginCommands(), viewModelScope)
                        connections[clusterId] = conn
                        viewModelScope.launch { conn.spots.collect { addSpot(it) } }
                        conn.connect()
                    } else {
                        connections[clusterId]?.disconnect()
                        connections.remove(clusterId)
                    }
                    cluster.copy(enabled = newEnabled)
                } else cluster
            }
        }
    }

    fun clearSpots() {
        _spots.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        stopConnections()
    }
}
