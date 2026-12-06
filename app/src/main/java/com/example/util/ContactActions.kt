package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ContactActions {

    fun formatKsh(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "KSH ${formatter.format(amount)}"
    }

    fun maskPhoneNumber(phone: String): String {
        return "07** *** ***"
    }

    fun formatPaymentTimestamp(createdAtMillis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a • dd MMM", Locale.getDefault())
        return sdf.format(Date(createdAtMillis))
    }

    fun formatRelativeTime(createdAtMillis: Long): String {
        val diffMinutes = ((System.currentTimeMillis() - createdAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 2 -> "Sasa hivi"
            diffMinutes < 60 -> "Dakika $diffMinutes zilizopita"
            diffMinutes < 24 * 60 -> "Saa ${diffMinutes / 60} zilizopita"
            else -> "Siku ${diffMinutes / (24 * 60)} zilizopita"
        }
    }

    fun openDialer(context: Context, phoneNumber: String) {
        val clean = phoneNumber.trim()
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Hakuna app ya kupiga simu kwenye simu hii.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareAppApk(context: Context) {
        val shareText = "Kazi Taita — Pata fundi au kazi haraka Taita Taveta (Voi, Wundanyi, Mwatate, Taveta). Inafanya kazi Offline!"
        try {
            val sourcePath = context.applicationInfo.sourceDir
            val sourceFile = if (!sourcePath.isNullOrBlank()) File(sourcePath) else null
            if (sourceFile != null && sourceFile.exists() && sourceFile.canRead()) {
                val destDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
                val destFile = File(destDir, "KaziTaita.apk")
                sourceFile.copyTo(destFile, overwrite = true)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    destFile
                )
                val apkIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Kazi Taita APK")
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(apkIntent, "Tuma Kazi Taita APK").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                return
            }
        } catch (_: Throwable) {
        }

        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Kazi Taita")
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            val chooser = Intent.createChooser(textIntent, "Shiriki Kazi Taita").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Hakuna app ya kushiriki kwenye simu hii.", Toast.LENGTH_SHORT).show()
        }
    }
}
