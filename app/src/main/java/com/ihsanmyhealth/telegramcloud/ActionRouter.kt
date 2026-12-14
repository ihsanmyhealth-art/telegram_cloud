package com.ihsanmyhealth.telegramcloud

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File

object ActionRouter {
    const val MOBI_OFFICE_PKG = "com.mobisystems.office"
    const val GEMINI_PKG = "com.google.android.apps.bard"
    const val GEMINI_WEB_URL = "https://gemini.google.com/app"

    fun mimeTypeFor(file: File): String {
        val ext = file.extension.lowercase()
        return when (ext) {
            "pdf" -> "application/pdf"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "doc" -> "application/msword"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "xls" -> "application/vnd.ms-excel"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "ppt" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "txt", "md", "log" -> "text/plain"
            "csv" -> "text/csv"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "heic", "heif" -> "image/heic"
            "gif" -> "image/gif"
            "mp4", "m4v" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "zip" -> "application/zip"
            "apk" -> "application/vnd.android.package-archive"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        }
    }

    fun openInMobiOffice(context: Context, localFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", localFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeTypeFor(localFile))
            setPackage(MOBI_OFFICE_PKG)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        runCatching { context.startActivity(intent) }.onFailure { openWithChooser(context, localFile) }
    }

    fun openWithChooser(context: Context, localFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", localFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeTypeFor(localFile))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open with"))
    }

    fun openContentUriWithChooser(context: Context, uri: Uri, mimeType: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open with"))
    }

    fun launchMobiOfficeApp(context: Context): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage(MOBI_OFFICE_PKG) ?: return false
        return runCatching { context.startActivity(launch) }.isSuccess
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(context: Context, packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
        }
        runCatching { context.startActivity(intent) }
    }

    fun sendToGeminiApp(context: Context, localFile: File): Boolean {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", localFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeTypeFor(localFile)
            putExtra(Intent.EXTRA_STREAM, uri)
            setPackage(GEMINI_PKG)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val canHandle = context.packageManager
            .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .isNotEmpty()
        return if (canHandle) runCatching { context.startActivity(intent) }.isSuccess else false
    }

    fun launchGeminiAppOrWeb(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(GEMINI_PKG)
        if (launch != null && runCatching { context.startActivity(launch) }.isSuccess) return
        openInBrowser(context, GEMINI_WEB_URL)
    }

    fun shareFile(context: Context, localFile: File, title: String = "Share file") {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", localFile)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeTypeFor(localFile)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    fun shareMultipleFiles(context: Context, localFiles: List<File>, title: String = "Share files") {
        if (localFiles.isEmpty()) return
        if (localFiles.size == 1) {
            shareFile(context, localFiles.first(), title)
            return
        }
        val uris = ArrayList<Uri>()
        localFiles.forEach { file ->
            uris.add(FileProvider.getUriForFile(context, "${context.packageName}.provider", file))
        }
        val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "*/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    fun openInBrowser(context: Context, rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        val normalized = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) trimmed else "https://$trimmed"
        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }.isSuccess
    }

    fun openInMaps(context: Context, lat: Double, lon: Double) {
        val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        runCatching { context.startActivity(intent) }.onFailure {
            openInBrowser(context, "https://maps.google.com/?q=$lat,$lon")
        }
    }

    fun openPrintToolEmbedded(context: Context, localFile: File?, hostedUrl: String, isDark: Boolean = false) {
        val intent = Intent(context, PrintToolActivity::class.java).apply {
            if (localFile != null && localFile.exists()) {
                putExtra(PrintToolActivity.EXTRA_FILE_PATH, localFile.absolutePath)
                putExtra(PrintToolActivity.EXTRA_FILE_NAME, localFile.name)
                putExtra(PrintToolActivity.EXTRA_FILE_MIME, mimeTypeFor(localFile))
            }
            putExtra(PrintToolActivity.EXTRA_HOSTED_URL, hostedUrl)
            putExtra(PrintToolActivity.EXTRA_IS_DARK, isDark)
        }
        context.startActivity(intent)
    }

    fun triggerMediaScan(context: Context, paths: List<String>) {
        if (paths.isEmpty()) return
        runCatching { MediaScannerConnection.scanFile(context, paths.toTypedArray(), null, null) }
    }

    fun editCacheFile(context: Context, divPath: String): File {
        val safeName = divPath.map { if (it.isLetterOrDigit() || it in setOf('.', '-', '_')) it else '_' }
            .joinToString("")
        return File(File(context.cacheDir, "editing").apply { mkdirs() }, safeName.takeLast(120))
    }

    fun shareCacheFile(context: Context, fileName: String): File {
        val safe = fileName.map { if (it in setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')) '_' else it }.joinToString("")
        return File(File(context.cacheDir, "share").apply { mkdirs() }, safe)
    }

    fun incomingCacheDir(context: Context): File = File(context.cacheDir, "incoming").apply { mkdirs() }
    fun cloudPhotoCacheDir(context: Context): File = File(context.cacheDir, "tg_photos").apply { mkdirs() }

    fun hasLocalChanges(edit: PendingEdit): Boolean {
        val f = File(edit.localFilePath)
        return f.exists() && (f.lastModified() > edit.baselineModifiedMs || f.length() != edit.baselineSize)
    }
}
