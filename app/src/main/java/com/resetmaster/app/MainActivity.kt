package com.resetmaster.app

import android.app.Activity
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var status: TextView
    private lateinit var reset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        admin = ComponentName(this, ResetDeviceAdminReceiver::class.java)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }
        root.addView(TextView(this).apply {
            text = "RESET MASTER"
            textSize = 30f
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Authorized device reset utility"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        })
        status = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(8, 16, 8, 24)
        }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Enable device administrator"
            setOnClickListener { requestAdminActivation() }
        })
        reset = Button(this).apply {
            text = "FACTORY RESET"
            isEnabled = false
            setOnClickListener { confirmFactoryReset() }
        }
        root.addView(reset)
        root.addView(TextView(this).apply {
            text = "Warning: Factory reset permanently erases device data. Use only on a device you own or are authorized to manage."
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 0)
        })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun hasAuthorizedWipePermission(): Boolean =
        dpm.isDeviceOwnerApp(packageName) || dpm.isAdminActive(admin)

    private fun refreshStatus() {
        when {
            dpm.isDeviceOwnerApp(packageName) -> {
                status.text = "Status: Device Owner active. Authorized reset is available."
                reset.isEnabled = true
            }
            dpm.isAdminActive(admin) -> {
                status.text = "Status: Device Administrator active. Authorized reset is available."
                reset.isEnabled = true
            }
            else -> {
                status.text = "Status: Device Administrator is not active. Tap Enable device administrator and approve the Android prompt."
                reset.isEnabled = false
            }
        }
    }

    private fun requestAdminActivation() {
        if (dpm.isAdminActive(admin)) {
            Toast.makeText(this, "Device administrator is already active.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = android.content.Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "This permission allows RESET MASTER to erase this device after your explicit confirmation.")
        }
        startActivity(intent)
    }

    private fun confirmFactoryReset() {
        if (!hasAuthorizedWipePermission()) {
            Toast.makeText(this, "Activate RESET MASTER as a device administrator first.", Toast.LENGTH_LONG).show()
            refreshStatus()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Erase all device data?")
            .setMessage("This irreversible action will erase data stored on this device. Continue only if you own or are authorized to manage it.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Erase device") { _, _ -> performFactoryReset() }
            .show()
    }

    @Suppress("DEPRECATION")
    private fun performFactoryReset() {
        if (!hasAuthorizedWipePermission()) {
            Toast.makeText(this, "Reset blocked: activate device administrator first.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            dpm.wipeData(0)
        } catch (e: SecurityException) {
            Toast.makeText(this, "Android policy blocked reset: ${e.message}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not start reset: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
