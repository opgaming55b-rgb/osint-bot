package com.jarvis.assistant.command

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telephony.SmsManager

class CommandProcessor(private val context: Context) {

    fun process(input: String): String? {
        val normalized = input.lowercase().trim()
        val commands = normalized.split(" and ")
        val results = commands.mapNotNull { executeSingle(it.trim()) }
        return results.takeIf { it.isNotEmpty() }?.joinToString(" | ")
    }

    private fun executeSingle(command: String): String? {
        return when {
            command.contains("flash on") || command.contains("torch on") -> setFlashlight(true)
            command.contains("flash off") -> setFlashlight(false)
            command.contains("wifi on") || command.contains("wifi off") -> openWifiPanel()
            command.contains("bluetooth on") -> setBluetooth(true)
            command.contains("bluetooth off") -> setBluetooth(false)
            command.startsWith("open ") -> openApp(command.removePrefix("open ").trim())
            command.startsWith("call ") -> callContact(command.removePrefix("call ").trim())
            command.startsWith("send message to ") -> sendMessage(command.removePrefix("send message to ").trim())
            else -> null
        }
    }

    private fun setFlashlight(enabled: Boolean): String {
        return try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull()
            if (cameraId != null) {
                manager.setTorchMode(cameraId, enabled)
                if (enabled) "Flash enabled" else "Flash disabled"
            } else {
                "No camera found"
            }
        } catch (e: Exception) {
            "Flash error: ${e.message}"
        }
    }

    private fun openWifiPanel(): String {
        return try {
            val intent = Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Opened Wi-Fi panel"
        } catch (e: Exception) {
            "Wi-Fi control restricted"
        }
    }

    private fun setBluetooth(enable: Boolean): String {
        return try {
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: return "Bluetooth not supported"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                "Bluetooth toggle requires user consent"
            } else {
                if (enable) adapter.enable() else adapter.disable()
                "Bluetooth ${if (enable) "enabled" else "disabled"}"
            }
        } catch (e: Exception) {
            "Bluetooth error"
        }
    }

    private fun openApp(name: String): String {
        val packageName = when {
            name.contains("youtube") -> "com.google.android.youtube"
            name.contains("whatsapp") -> "com.whatsapp"
            else -> return "App not mapped"
        }
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                "Opened $name"
            } else {
                "$name not installed"
            }
        } catch (e: Exception) {
            "Failed opening app"
        }
    }

    private fun callContact(name: String): String {
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$name")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Opening dialer for $name"
        } catch (e: Exception) {
            "Call failed"
        }
    }

    private fun sendMessage(name: String): String {
        return try {
            SmsManager.getDefault()
            "Prepared message flow for $name"
        } catch (e: Exception) {
            "SMS failed"
        }
    }
}
