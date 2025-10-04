package com.example.tiendaproductos.utils

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

fun generarCodigoQR(texto: String, tamaño: Int = 512): ImageBitmap {
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, tamaño, tamaño)
    val bitmap = Bitmap.createBitmap(tamaño, tamaño, Bitmap.Config.RGB_565)

    for (x in 0 until tamaño) {
        for (y in 0 until tamaño) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }
    return bitmap.asImageBitmap()
}
