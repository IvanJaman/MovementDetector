package com.example.movementdetector

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.*

class MainActivity : ComponentActivity() {

    private val ESP32_NAME = "ESP32_MOTION_SENSOR"
    private val UUID_SPP: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private var socket: BluetoothSocket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var status by remember { mutableStateOf("Disconnected") }
            var data by remember { mutableStateOf("Waiting...") }

            MaterialTheme {
                Surface {

                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {

                        androidx.compose.foundation.layout.Column(
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "ESP32 Motion Detector",
                                style = MaterialTheme.typography.headlineMedium
                            )

                            androidx.compose.foundation.layout.Spacer(
                                modifier = androidx.compose.ui.Modifier.height(24.dp)
                            )

                            Button(
                                onClick = {

                                    status = "Connecting..."

                                    val adapter = BluetoothAdapter.getDefaultAdapter()

                                    val device: BluetoothDevice? =
                                        adapter.bondedDevices.find { it.name == ESP32_NAME }

                                    if (device == null) {
                                        status = "ESP32 not paired"
                                        return@Button
                                    }

                                    Thread {
                                        try {

                                            socket =
                                                device.createRfcommSocketToServiceRecord(UUID_SPP)

                                            socket!!.connect()

                                            runOnUiThread {
                                                status = "Connected"
                                            }

                                            val reader = BufferedReader(
                                                InputStreamReader(socket!!.inputStream)
                                            )

                                            while (true) {
                                                val line = reader.readLine()

                                                runOnUiThread {
                                                    data = line
                                                }
                                            }

                                        } catch (e: Exception) {
                                            runOnUiThread {
                                                status = "Error: ${e.message}"
                                            }
                                        }
                                    }.start()

                                },
                                modifier = androidx.compose.ui.Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(50.dp)
                            ) {
                                Text("Connect to ESP32")
                            }

                            androidx.compose.foundation.layout.Spacer(
                                modifier = androidx.compose.ui.Modifier.height(24.dp)
                            )

                            Text(
                                text = "Status: $status",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            androidx.compose.foundation.layout.Spacer(
                                modifier = androidx.compose.ui.Modifier.height(12.dp)
                            )

                            androidx.compose.material3.Card(
                                modifier = androidx.compose.ui.Modifier
                                    .fillMaxWidth(0.85f),
                                elevation = androidx.compose.material3.CardDefaults.cardElevation(6.dp)
                            ) {
                                Text(
                                    text = data,
                                    modifier = androidx.compose.ui.Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}