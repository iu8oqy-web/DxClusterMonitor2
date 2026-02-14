package com.nec.dxcluster.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nec.dxcluster.DXClusterApp
import com.nec.dxcluster.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Impostazioni"

        loadSettings()

        binding.btnSave.setOnClickListener {
            saveSettings()
        }
    }

    private fun loadSettings() {
        val app = application as DXClusterApp
        binding.editCallsign.setText(app.getCallsign())
        binding.editLoginCommands.setText(app.getLoginCommands())
    }

    private fun saveSettings() {
        val app = application as DXClusterApp
        val callsign = binding.editCallsign.text.toString().trim().uppercase()
        val commands = binding.editLoginCommands.text.toString().trim()

        if (callsign.length >= 3) {
            app.setCallsign(callsign)
            app.setLoginCommands(commands)
            Toast.makeText(this, "Salvato! Riavvia per applicare.", Toast.LENGTH_LONG).show()
            finish()
        } else {
            Toast.makeText(this, "Callsign non valido", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
