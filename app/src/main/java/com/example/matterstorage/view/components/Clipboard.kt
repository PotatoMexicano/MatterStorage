package com.example.matterstorage.view.components

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle

fun copyToClipboard(context: Context, label: String, text: String?) {

    if (text.isNullOrBlank()) return
    
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    val clip = ClipData.newPlainText(label, text)

    clip.description.extras = PersistableBundle().apply {
        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
    }

    clipboard.setPrimaryClip(clip)
}