package com.example.matterstorage.view.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.matterstorage.R

enum class DeviceIcon(
    val key: String,
    @DrawableRes val res: Int,
    @StringRes val label: Int,
) {
    LIGHTBULB("lightbulb", R.drawable.device_lightbulb, R.string.common_lightbulbIcon_description),
    LIGHTSTRIP("lightstrip", R.drawable.device_lightstrip, R.string.common_lightbulbIcon_description),
    PLUG("plug", R.drawable.device_plug, R.string.common_plugIcon_description),
    SENSOR("sensor", R.drawable.device_motion_sensor, R.string.common_sensorIcon_description),
    SWITCH("switch", R.drawable.device_switch, R.string.common_switchIcon_description),
    THERMOSTAT("thermostat", R.drawable.device_thermostat, R.string.common_thermostatIcon_description),
    CAMERA("camera", R.drawable.device_camera_indoor, R.string.common_cameraIcon_description),
    LOCK("lock", R.drawable.device_lock, R.string.common_lockIcon_description),
    FAN("fan", R.drawable.device_fan, R.string.common_fanIcon_description);

    companion object {
        fun fromKey(key: String): DeviceIcon = entries.find { it.key == key } ?: LIGHTBULB
    }


}