package com.nec.dxcluster.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.nec.dxcluster.DXClusterApp
import com.nec.dxcluster.R
import com.nec.dxcluster.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: SpotAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "DX Cluster Monitor"
        supportActionBar?.subtitle = "powered by NEC IU8OQY"

        setupRecyclerView()
        setupObservers()
        checkCallsign()
    }

    private fun setupRecyclerView() {
        adapter = SpotAdapter { spot ->
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.qrz.com/db/${spot.dxCall}")))
        }
        binding.recyclerSpots.layoutManager = LinearLayoutManager(this)
        binding.recyclerSpots.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.clearSpots()
            viewModel.stopConnections()
            viewModel.startConnections()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.spots.collectLatest { spots ->
                adapter.submitList(spots)
                binding.textSpotCount.text = "${spots.size} spot"
                binding.layoutEmpty.visibility = if (spots.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        lifecycleScope.launch {
            viewModel.clusters.collectLatest { clusters ->
                binding.chipGroupClusters.removeAllViews()
                clusters.forEach { cluster ->
                    val chip = Chip(this@MainActivity).apply {
                        text = "${cluster.name} ${if (cluster.connected) "🟢" else "🔴"}"
                        isCheckable = true
                        isChecked = cluster.enabled
                        setOnCheckedChangeListener { _, _ ->
                            viewModel.toggleCluster(cluster.id)
                        }
                    }
                    binding.chipGroupClusters.addView(chip)
                }
            }
        }
    }

    private fun checkCallsign() {
        val callsign = (application as DXClusterApp).getCallsign()
        if (callsign == "NOCALL") {
            showCallsignDialog()
        } else {
            viewModel.startConnections()
        }
    }

    private fun showCallsignDialog() {
        val input = EditText(this).apply {
            hint = "Es: IU8OQY"
        }

        AlertDialog.Builder(this)
            .setTitle("Inserisci il tuo Callsign")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("Salva") { _, _ ->
                val call = input.text.toString().trim().uppercase()
                if (call.length >= 3) {
                    (application as DXClusterApp).setCallsign(call)
                    viewModel.startConnections()
                } else {
                    Toast.makeText(this, "Callsign non valido", Toast.LENGTH_SHORT).show()
                    showCallsignDialog()
                }
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_clear -> {
                viewModel.clearSpots()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopConnections()
    }
}
