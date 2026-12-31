package com.example.data

import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat

class SystemControlManager(private val context: Context) {

    private val cameraManager: CameraManager? =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager: AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val notificationManager: NotificationManager? =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    private val powerManager: PowerManager? =
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val connectivityManager: ConnectivityManager? =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager: WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    private var torchEnabledState = false
    private val torchCameraId: String? by lazy {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    private var torchCallback: CameraManager.TorchCallback? = null

    fun registerTorchCallback(onTorchChanged: (Boolean) -> Unit) {
        if (torchCallback != null) return
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == torchCameraId) {
                    torchEnabledState = enabled
                    onTorchChanged(enabled)
                }
            }
        }
        runCatching {
            cameraManager?.registerTorchCallback(callback, null)
            torchCallback = callback
        }
    }

    fun unregisterTorchCallback() {
        torchCallback?.let { cb ->
            runCatching { cameraManager?.unregisterTorchCallback(cb) }
        }
        torchCallback = null
    }

    fun readControlCentreState(): ControlCentreState {
        val wifiEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)
        val hasWifiTransport = hasNetworkTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val hasCellularTransport = hasNetworkTransport(NetworkCapabilities.TRANSPORT_CELLULAR)

        val btEnabled = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) bluetoothManager?.adapter?.isEnabled == true else false
            } else {
                @Suppress("DEPRECATION")
                bluetoothManager?.adapter?.isEnabled == true
            }
        }.getOrDefault(false)

        val autoRotate = runCatching {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0
            ) == 1
        }.getOrDefault(false)

        val airplaneMode = runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) == 1
        }.getOrDefault(false)

        val batterySaver = runCatching {
            powerManager?.isPowerSaveMode == true
        }.getOrDefault(false)

        val locationOn = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                locationManager?.isLocationEnabled == true
            } else {
                @Suppress("DEPRECATION")
                Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Secure.LOCATION_MODE,
                    Settings.Secure.LOCATION_MODE_OFF
                ) != Settings.Secure.LOCATION_MODE_OFF
            }
        }.getOrDefault(false)

        val dndOn = runCatching {
            val filter = notificationManager?.currentInterruptionFilter
                ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        }.getOrDefault(false)

        val brightnessRaw = runCatching {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                140
            )
        }.getOrDefault(140)
        val brightness = (brightnessRaw / 255f).coerceIn(0.05f, 1f)

        val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val volFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)

        val canWrite = Settings.System.canWrite(context)
        val hasDnd = notificationManager?.isNotificationPolicyAccessGranted == true

        return ControlCentreState(
            wifiEnabled = wifiEnabled || hasWifiTransport,
            wifiSubtitle = when {
                hasWifiTransport -> "Connected"
                wifiEnabled -> "On"
                else -> "Off"
            },
            bluetoothEnabled = btEnabled,
            bluetoothSubtitle = if (btEnabled) "On" else "Tap to manage",
            autoRotateEnabled = autoRotate,
            airplaneModeEnabled = airplaneMode,
            flashlightEnabled = torchEnabledState,
            flashlightAvailable = torchCameraId != null,
            mobileDataEnabled = hasCellularTransport,
            hotspotEnabled = false,
            batterySaverEnabled = batterySaver,
            locationEnabled = locationOn,
            dndEnabled = dndOn,
            brightness = brightness,
            volume = volFraction,
            isMuted = curVol == 0,
            canWriteSettings = canWrite,
            hasDndAccess = hasDnd
        )
    }

    fun readSystemMetrics(): SystemMetrics {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val actMgr = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actMgr?.getMemoryInfo(memInfo)
        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)
        val ramFreePct = if (totalRamMb > 0) ((availRamMb * 100L) / totalRamMb).toInt().coerceIn(0, 100) else 50

        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalBytes = statFs?.totalBytes ?: 1L
        val availBytes = statFs?.availableBytes ?: 0L
        val freeStoragePct = ((availBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
        val freeGb = availBytes.toFloat() / (1024f * 1024f * 1024f)
        val totalGb = totalBytes.toFloat() / (1024f * 1024f * 1024f)

        return SystemMetrics(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            ramFreePercent = ramFreePct,
            ramUsedMb = usedRamMb,
            ramTotalMb = totalRamMb,
            storageFreePercent = freeStoragePct,
            storageFreeGb = freeGb,
            storageTotalGb = totalGb,
            isDefaultLauncher = isNexoraDefaultHome()
        )
    }

    fun isNexoraDefaultHome(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        }.getOrNull()
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openDefaultLauncherSettings(activity: Activity?) {
        // Use official Android 10 (API 29) RoleManager HOME request when available
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && activity != null) {
            val roleManager = activity.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                runCatching {
                    activity.startActivityForResult(roleIntent, 9001)
                    return
                }
            }
        }
        startSettingsSafe(Settings.ACTION_HOME_SETTINGS)
    }

    fun toggleFlashlight(): String? {
        val camId = torchCameraId ?: return "Flashlight is not available on this device."
        return runCatching {
            val target = !torchEnabledState
            cameraManager?.setTorchMode(camId, target)
            torchEnabledState = target
            null
        }.getOrElse {
            "Camera flash is currently busy."
        }
    }

    fun openWifiPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startSettingsSafe(Settings.Panel.ACTION_INTERNET_CONNECTIVITY, Settings.ACTION_WIFI_SETTINGS)
        } else {
            startSettingsSafe(Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun openMobileDataPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startSettingsSafe(Settings.Panel.ACTION_INTERNET_CONNECTIVITY, Settings.ACTION_DATA_ROAMING_SETTINGS)
        } else {
            startSettingsSafe(Settings.ACTION_DATA_ROAMING_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
        }
    }

    fun openBluetoothSettings() {
        startSettingsSafe(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openAirplaneSettings() {
        startSettingsSafe(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun openHotspotSettings() {
        startSettingsSafe(Settings.ACTION_WIRELESS_SETTINGS)
    }

    fun openBatterySaverSettings() {
        startSettingsSafe(Settings.ACTION_BATTERY_SAVER_SETTINGS, Intent.ACTION_POWER_USAGE_SUMMARY)
    }

    fun openLocationSettings() {
        startSettingsSafe(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    }

    fun openCastSettings() {
        startSettingsSafe(Settings.ACTION_CAST_SETTINGS, Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun openSystemSettings() {
        startSettingsSafe(Settings.ACTION_SETTINGS)
    }

    fun openDisplaySettings() {
        startSettingsSafe(Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun toggleAutoRotate(): String? {
        return if (Settings.System.canWrite(context)) {
            runCatching {
                val current = Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.ACCELEROMETER_ROTATION,
                    0
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.ACCELEROMETER_ROTATION,
                    if (current == 1) 0 else 1
                )
                null
            }.getOrElse {
                openDisplaySettings()
                "Open Display settings to change rotation."
            }
        } else {
            openWriteSettingsPermission()
            "Allow Modify System Settings for direct rotation & brightness control."
        }
    }

    fun toggleDnd(): String? {
        val nm = notificationManager ?: return null
        return if (nm.isNotificationPolicyAccessGranted) {
            val isOn = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
            nm.setInterruptionFilter(
                if (isOn) NotificationManager.INTERRUPTION_FILTER_ALL
                else NotificationManager.INTERRUPTION_FILTER_PRIORITY
            )
            null
        } else {
            startSettingsSafe(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            "Grant Do Not Disturb access to toggle DND directly."
        }
    }

    fun setBrightness(fraction: Float, activity: Activity?) {
        val clamped = fraction.coerceIn(0.05f, 1.0f)
        // Always update current launcher window brightness smoothly for instant feedback
        activity?.window?.let { window ->
            val attrs = window.attributes
            attrs.screenBrightness = clamped
            window.attributes = attrs
        }
        // Persist system-wide brightness if user granted WRITE_SETTINGS
        if (Settings.System.canWrite(context)) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255).toInt().coerceIn(10, 255)
                )
            }
        }
    }

    fun openWriteSettingsPermission() {
        runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDndAccessPermission() {
        startSettingsSafe(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }

    fun setVolume(fraction: Float) {
        val am = audioManager ?: return
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * maxVol).toInt().coerceIn(0, maxVol)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    fun toggleMute(): Boolean {
        val am = audioManager ?: return false
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return if (current > 0) {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            true
        } else {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, (maxVol / 2).coerceAtLeast(1), 0)
            false
        }
    }

    fun sendMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }

    fun openMusicAppOrSettings() {
        val musicIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            context.startActivity(musicIntent)
            true
        }.getOrDefault(false)
        if (!opened) {
            startSettingsSafe(Settings.ACTION_SOUND_SETTINGS)
        }
    }

    private fun hasNetworkTransport(transport: Int): Boolean {
        return runCatching {
            val cm = connectivityManager ?: return@runCatching false
            val network = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
            caps.hasTransport(transport)
        }.getOrDefault(false)
    }

    private fun startSettingsSafe(primaryAction: String, fallbackAction: String? = null) {
        val ok = runCatching {
            val intent = Intent(primaryAction).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!ok && fallbackAction != null) {
            runCatching {
                val fb = Intent(fallbackAction).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fb)
            }
        }
    }
}
