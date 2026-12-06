package com.example.matterstorage.view.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

fun openLanguageSettings(context: Context) {
    val intent =
        Intent(
            Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null)
        )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_LOCALE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}