package com.nec.dxcluster

import android.app.Application
import android.content.Context
import android.content.SharedPreferences

class DXClusterApp : Application() {

    lateinit var prefs: SharedPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = getSharedPreferences("dx_cluster_prefs", Context.MODE_PRIVATE)
    }

    fun getCallsign(): String {
        return prefs.getString("callsign", "NOCALL") ?: "NOCALL"
    }

    fun setCallsign(callsign: String) {
        prefs.edit().putString("callsign", callsign.uppercase()).apply()
    }

    fun getLoginCommands(): String {
        return prefs.getString("login_commands", "") ?: ""
    }

    fun setLoginCommands(commands: String) {
        prefs.edit().putString("login_commands", commands).apply()
    }

    companion object {
        lateinit var instance: DXClusterApp
            private set
    }
}
