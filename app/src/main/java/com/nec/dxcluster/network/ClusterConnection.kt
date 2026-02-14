package com.nec.dxcluster.network

import android.util.Log
import com.nec.dxcluster.data.model.BandUtil
import com.nec.dxcluster.data.model.DXCluster
import com.nec.dxcluster.data.model.DXSpot
import com.nec.dxcluster.data.model.ModeUtil
import com.nec.dxcluster.util.CallsignUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Date

class ClusterConnection(
    private val cluster: DXCluster,
    private val callsign: String,
    private val loginCommands: String,
    private val scope: CoroutineScope
) {
    companion object {
        private const val TAG = "ClusterConnection"
        private const val TIMEOUT_MS = 15000
    }

    private var socket: Socket? = null
    private var reader: BufferedReader? = null
    private var writer: PrintWriter? = null
    private var job: Job? = null

    private val _spots = MutableSharedFlow<DXSpot>(extraBufferCapacity = 100)
    val spots: SharedFlow<DXSpot> = _spots

    fun connect() {
        job = scope.launch(Dispatchers.IO) {
            try {
                Log.d(TAG, "[${cluster.name}] Connecting to ${cluster.host}:${cluster.port}")
                
                socket = Socket().apply {
                    soTimeout = 120000
                    connect(InetSocketAddress(cluster.host, cluster.port), TIMEOUT_MS)
                }

                reader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
                writer = PrintWriter(socket!!.getOutputStream(), true)

                cluster.connected = true
                Log.d(TAG, "[${cluster.name}] Connected!")

                var loginSent = false
                
                while (isActive && socket?.isConnected == true) {
                    val line = reader?.readLine() ?: break
                    
                    Log.v(TAG, "[${cluster.name}] <- $line")

                    if (!loginSent && shouldSendLogin(line)) {
                        sendLogin()
                        loginSent = true
                        continue
                    }

                    parseSpot(line)?.let { spot ->
                        _spots.emit(spot)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "[${cluster.name}] Error: ${e.message}")
            } finally {
                cluster.connected = false
                cleanup()
            }
        }
    }

    private fun shouldSendLogin(line: String): Boolean {
        val lower = line.lowercase()
        return lower.contains("login") || lower.contains("call") ||
               lower.contains("enter") || lower.contains("welcome") ||
               lower.contains("please") || lower.contains("user") ||
               lower.endsWith(">") || lower.endsWith(":")
    }

    private suspend fun sendLogin() {
        writer?.println(callsign)
        Log.d(TAG, "[${cluster.name}] -> $callsign")

        if (loginCommands.isNotBlank()) {
            delay(500)
            loginCommands.split(";", "\n").filter { it.isNotBlank() }.forEach { cmd ->
                writer?.println(cmd.trim())
                Log.d(TAG, "[${cluster.name}] -> ${cmd.trim()}")
                delay(300)
            }
        }
    }

    private fun parseSpot(line: String): DXSpot? {
        val pattern = Regex("""DX\s+de\s+([A-Z0-9/]+)[-:\s]+(\d+\.?\d*)\s+([A-Z0-9/]+)\s*(.*?)\s*(\d{4})Z?""", RegexOption.IGNORE_CASE)
        
        val match = pattern.find(line) ?: return null
        
        return try {
            val spotter = match.groupValues[1].uppercase()
            val freq = match.groupValues[2].toDoubleOrNull() ?: return null
            val dxCall = match.groupValues[3].uppercase()
            val comment = match.groupValues[4].trim()

            if (freq < 1000 || freq > 500000) return null
            if (!CallsignUtils.isValidCallsign(dxCall)) return null

            val dxInfo = CallsignUtils.getCountryFromCallsign(dxCall)
            val spotterInfo = CallsignUtils.getCountryFromCallsign(spotter)

            DXSpot(
                timestamp = Date(),
                frequency = freq,
                dxCall = dxCall,
                dxCountry = dxInfo.country,
                dxFlag = dxInfo.flag,
                spotter = spotter,
                spotterCountry = spotterInfo.country,
                spotterFlag = spotterInfo.flag,
                comment = comment.take(50),
                band = BandUtil.fromFrequency(freq),
                mode = ModeUtil.fromComment(comment, freq),
                cluster = cluster.name
            )
        } catch (e: Exception) {
            null
        }
    }

    fun disconnect() {
        job?.cancel()
        cleanup()
        cluster.connected = false
    }

    private fun cleanup() {
        try {
            writer?.close()
            reader?.close()
            socket?.close()
        } catch (e: Exception) { }
        writer = null
        reader = null
        socket = null
    }
}
