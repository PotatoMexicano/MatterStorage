package com.example.matterstorage.view.components

import android.content.Context
import android.widget.Toast
import androidx.compose.ui.res.stringResource
import com.example.matterstorage.R
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

fun startQrScan(context: Context, onResult: (String) -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()

    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val text = barcode.rawValue

            if (text != null){
                onResult(text)
            }else{
                Toast.makeText(context, context.getString(R.string.qrScanner_emptyContent_message), Toast.LENGTH_LONG).show()
            }
        }
        .addOnFailureListener {
            Toast.makeText(context, context.getString(R.string.qrScanner_readError_message), Toast.LENGTH_LONG).show()
        }
}