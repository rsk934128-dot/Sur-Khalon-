package com.example.data.audio

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AudioExportHelper {

    fun saveWavToDownloads(context: Context, sourcePath: String, baseLabel: String): Result<String> {
        return runCatching {
            val sourceFile = File(sourcePath)
            require(sourceFile.exists() && sourceFile.length() > 0L) {
                "অডিও ফাইলটি খুঁজে পাওয়া যায়নি / Audio file not found"
            }

            val sanitized = baseLabel
                .replace(Regex("[^a-zA-Z0-9_-]+"), "_")
                .trim('_')
                .take(28)
                .ifBlank { "swar_clone" }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "${sanitized}_${timestamp}.wav"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "audio/wav")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SwarClone")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Downloads ফোল্ডারে ফাইল তৈরি করা যায়নি")

                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(out)
                    }
                } ?: error("ফাইলে ডেটা লেখা যায়নি")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Downloads/SwarClone/$fileName"
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "SwarClone",
                ).apply { mkdirs() }
                val dest = File(downloadsDir, fileName)
                sourceFile.copyTo(dest, overwrite = true)
                dest.name
            }
        }
    }
}
