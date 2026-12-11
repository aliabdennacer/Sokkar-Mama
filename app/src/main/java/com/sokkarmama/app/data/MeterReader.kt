package com.sokkarmama.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Reads the blood-sugar number from a photo of a glucose meter, on the phone (no internet).
 * Picks the tallest 2–3 digit number between 20 and 600 — on most meters the reading is the
 * biggest text on the screen. Seven-segment LCD digits are hard for any OCR, so the app always
 * asks Mom to confirm the number and lets her type it if the reading is wrong.
 */
object MeterReader {

    fun read(context: Context, uri: Uri, onResult: (Int?) -> Unit) {
        val image = try {
            InputImage.fromFilePath(context, uri)
        } catch (e: Exception) {
            onResult(null); return
        }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { text ->
                var best: Int? = null
                var bestHeight = 0
                for (block in text.textBlocks) for (line in block.lines) for (el in line.elements) {
                    val raw = el.text
                    if (raw.contains(':') || raw.contains('/') || raw.contains('.')) continue // time, date, units
                    val cleaned = raw
                        .replace('O', '0').replace('o', '0').replace('D', '0')
                        .replace('l', '1').replace('I', '1').replace('|', '1')
                        .replace('S', '5').replace('s', '5').replace('B', '8').replace('Z', '2')
                    val match = Regex("\\d{2,3}").find(cleaned) ?: continue
                    val value = match.value.toInt()
                    if (value !in 20..600) continue
                    val h = el.boundingBox?.height() ?: 0
                    if (h > bestHeight) {
                        bestHeight = h
                        best = value
                    }
                }
                onResult(best)
            }
            .addOnFailureListener { onResult(null) }
            .addOnCompleteListener { recognizer.close() }
    }

    /** Loads a small preview of the photo for the confirm screen. */
    fun preview(context: Context, uri: Uri, maxSide: Int = 900): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        val rotation = context.contentResolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        if (bmp != null && rotation != 0f) {
            val m = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        } else bmp
    } catch (e: Exception) {
        null
    }
}
