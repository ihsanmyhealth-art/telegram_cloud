package com.ihsanmyhealth.telegramcloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

object TelegramDivRepository {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun sanitizeSegment(raw: String): String {
        return raw.trim()
            .replace('/', '÷')
            .replace('\', '÷')
            .trim('÷')
    }

    fun normalizeDivPath(rawPath: String, rootPrefix: String): String {
        val root = sanitizeSegment(rootPrefix).ifBlank { "drihsan" }
        val parts = rawPath.split('÷', '/').map { it.trim() }.filter { it.isNotBlank() }
        if (parts.isEmpty()) return root
        return if (parts.first().equals(root, ignoreCase = true)) {
            listOf(root) + parts.drop(1)
        } else {
            listOf(root) + parts
        }.joinToString("÷")
    }

    fun buildDivCaption(folderDivPath: String, fileName: String, rootPrefix: String): String {
        val folder = normalizeDivPath(folderDivPath, rootPrefix)
        val cleanFile = fileName.trim().replace('/', '_').replace('\', '_')
        return "$folder÷$cleanFile"
    }

    fun listFolderNodes(folderPath: String, entries: List<DivEntry>, rootPrefix: String): List<FileNode> {
        val normFolder = normalizeDivPath(folderPath, rootPrefix)
        val folderParts = normFolder.split('÷').filter { it.isNotBlank() }
        val folderDepth = folderParts.size

        val directFiles = mutableListOf<FileNode>()
        val childFolders = linkedMapOf<String, String>()

        entries.forEach { entry ->
            val captionPath = normalizeDivPath(entry.rawDivPath.ifBlank { "${entry.folderDivPath}÷${entry.fileName}" }, rootPrefix)
            val parts = captionPath.split('÷').filter { it.isNotBlank() }
            if (parts.size <= folderDepth) return@forEach
            val matchesPrefix = parts.subList(0, folderDepth).zip(folderParts).all { (a, b) -> a.equals(b, ignoreCase = true) }
            if (!matchesPrefix) return@forEach

            if (parts.size == folderDepth + 1) {
                val fName = parts.last().ifBlank { entry.fileName }
                directFiles += FileNode(
                    id = "tg_${entry.messageId}_${entry.telegramFileId}",
                    source = StorageSource.TELEGRAM_DIV,
                    path = captionPath,
                    name = fName,
                    isDir = false,
                    sizeBytes = entry.sizeBytes,
                    lastModifiedMs = entry.lastModifiedMs,
                    rawDivPath = captionPath,
                    telegramMessageId = entry.messageId,
                    telegramFileId = entry.telegramFileId,
                    mimeType = entry.mimeType,
                    eTag = entry.eTag
                )
            } else {
                val subName = parts[folderDepth]
                val subPath = parts.subList(0, folderDepth + 1).joinToString("÷")
                if (subName !in childFolders) {
                    childFolders[subName] = subPath
                }
            }
        }

        val dirNodes = childFolders.map { (subName, subPath) ->
            FileNode(
                id = "tg_dir|$subPath",
                source = StorageSource.TELEGRAM_DIV,
                path = subPath,
                name = subName,
                isDir = true,
                rawDivPath = subPath
            )
        }
        return dirNodes + directFiles
    }

    fun searchEntries(query: String, entries: List<DivEntry>): List<FileNode> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return emptyList()
        return entries.filter {
            it.fileName.lowercase(Locale.ROOT).contains(q) ||
                it.rawDivPath.lowercase(Locale.ROOT).contains(q) ||
                CloudTreeSyncManager.displayPath(it.rawDivPath).lowercase(Locale.ROOT).contains(q)
        }.map { entry ->
            FileNode(
                id = "tg_${entry.messageId}_${entry.telegramFileId}",
                source = StorageSource.TELEGRAM_DIV,
                path = entry.rawDivPath,
                name = entry.fileName.ifBlank { entry.rawDivPath.substringAfterLast('÷') },
                isDir = false,
                sizeBytes = entry.sizeBytes,
                lastModifiedMs = entry.lastModifiedMs,
                rawDivPath = entry.rawDivPath,
                telegramMessageId = entry.messageId,
                telegramFileId = entry.telegramFileId,
                mimeType = entry.mimeType,
                eTag = entry.eTag
            )
        }
    }

    // Fetches recent updates/messages from Telegram Bot API and prunes entries whose messages were deleted
    suspend fun syncChannelUpdates(tgConfig: TelegramVaultConfig, existingCached: List<DivEntry>): List<DivEntry> =
        withContext(Dispatchers.IO) {
            val url = "https://api.telegram.org/bot${tgConfig.botToken}/getUpdates?timeout=1"
            val req = Request.Builder().url(url).get().build()
            val discovered = linkedMapOf<Long, DivEntry>()

            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Telegram getUpdates failed (${resp.code})")
                val bodyStr = resp.body?.string().orEmpty()
                val json = JSONObject(bodyStr)
                if (!json.optBoolean("ok", false)) {
                    error(json.optString("description", "Telegram API error"))
                }
                val resultArr = json.optJSONArray("result")
                if (resultArr != null) {
                    for (i in 0 until resultArr.length()) {
                        val upd = resultArr.optJSONObject(i) ?: continue
                        val msg = upd.optJSONObject("channel_post")
                            ?: upd.optJSONObject("edited_channel_post")
                            ?: upd.optJSONObject("message")
                            ?: continue
                        val chat = msg.optJSONObject("chat")
                        val chatIdStr = chat?.optLong("id", 0L)?.toString().orEmpty()
                        if (tgConfig.channelId.isNotBlank() && chatIdStr != tgConfig.channelId.trim()) continue

                        val msgId = msg.optLong("message_id", 0L)
                        if (msgId <= 0L) continue
                        val caption = msg.optString("caption", msg.optString("text", "")).trim()
                        val doc = msg.optJSONObject("document")
                        val photoArr = msg.optJSONArray("photo")
                        val bestPhoto = if (photoArr != null && photoArr.length() > 0) photoArr.optJSONObject(photoArr.length() - 1) else null
                        val video = msg.optJSONObject("video")

                        val fileId = doc?.optString("file_id", "")
                            ?: bestPhoto?.optString("file_id", "")
                            ?: video?.optString("file_id", "")
                            .orEmpty()
                        if (fileId.isBlank()) continue

                        val fileName = doc?.optString("file_name", "")
                            ?.ifBlank { null }
                            ?: if (caption.contains('÷')) caption.substringAfterLast('÷').trim() else "tg_$msgId.jpg"
                        val sizeBytes = doc?.optLong("file_size", 0L)
                            ?: bestPhoto?.optLong("file_size", 0L)
                            ?: video?.optLong("file_size", 0L)
                            ?: 0L
                        val mimeType = doc?.optString("mime_type", "")
                            ?: video?.optString("mime_type", "")
                            ?: if (bestPhoto != null) "image/jpeg" else "application/octet-stream"
                        val uniqueId = doc?.optString("file_unique_id", "")
                            ?: bestPhoto?.optString("file_unique_id", "")
                            ?: video?.optString("file_unique_id", "")
                            .orEmpty()

                        val rawDiv = if (caption.contains('÷')) normalizeDivPath(caption, tgConfig.rootPrefix)
                        else buildDivCaption(tgConfig.rootPrefix, fileName, tgConfig.rootPrefix)
                        val folderDiv = rawDiv.substringBeforeLast('÷', tgConfig.rootPrefix)

                        discovered[msgId] = DivEntry(
                            messageId = msgId,
                            telegramFileId = fileId,
                            rawDivPath = rawDiv,
                            folderDivPath = folderDiv,
                            fileName = fileName,
                            sizeBytes = sizeBytes,
                            lastModifiedMs = msg.optLong("date", 0L) * 1000L,
                            mimeType = mimeType,
                            eTag = uniqueId
                        )
                    }
                }
            }

            // If getUpdates returned live channel messages, prune any cached entries whose messageId is no longer present
            // or whose file_id is no longer resolvable when verified.
            if (discovered.isNotEmpty()) {
                val liveIds = discovered.keys.toSet()
                val livePaths = discovered.values.map { it.rawDivPath }.toSet()
                val prunedExisting = CloudTreeSyncManager.pruneDeletedFromCache(existingCached, liveIds, livePaths)
                val mergedById = linkedMapOf<Long, DivEntry>()
                discovered.forEach { (k, v) -> mergedById[k] = v }
                prunedExisting.forEach { e -> if (e.messageId !in mergedById) mergedById[e.messageId] = e }
                return@withContext mergedById.values.sortedByDescending { it.messageId }
            }

            // Verify cached entries against getFile so deleted Telegram messages/files are pruned from cache
            val verified = mutableListOf<DivEntry>()
            for (entry in existingCached) {
                if (entry.telegramFileId.isBlank()) continue
                val stillExists = runCatching {
                    val fUrl = "https://api.telegram.org/bot${tgConfig.botToken}/getFile?file_id=${entry.telegramFileId}"
                    http.newCall(Request.Builder().url(fUrl).get().build()).execute().use { r ->
                        if (!r.isSuccessful) false
                        else JSONObject(r.body?.string().orEmpty()).optBoolean("ok", false)
                    }
                }.getOrDefault(false)
                if (stillExists) verified += entry
            }
            verified
        }

    suspend fun uploadFile(
        tgConfig: TelegramVaultConfig,
        localFile: File,
        targetFolderDiv: String,
        fileName: String
    ): DivEntry = withContext(Dispatchers.IO) {
        val caption = buildDivCaption(targetFolderDiv, fileName, tgConfig.rootPrefix)
        val mime = ActionRouter.mimeTypeFor(localFile)
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", tgConfig.channelId.trim())
            .addFormDataPart("caption", caption)
            .addFormDataPart(
                "document",
                fileName,
                localFile.asRequestBody(mime.toMediaTypeOrNull())
            )
            .build()

        val req = Request.Builder()
            .url("https://api.telegram.org/bot${tgConfig.botToken}/sendDocument")
            .post(body)
            .build()

        http.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Telegram upload failed (${resp.code}): $raw")
            val json = JSONObject(raw)
            if (!json.optBoolean("ok", false)) error(json.optString("description", "Upload rejected"))
            val res = json.optJSONObject("result") ?: error("Missing result object")
            val msgId = res.optLong("message_id", 0L)
            val doc = res.optJSONObject("document")
            val fileId = doc?.optString("file_id", "")
                ?: res.optJSONArray("photo")?.let { arr -> arr.optJSONObject(arr.length() - 1)?.optString("file_id", "") }
                .orEmpty()
            val folderDiv = caption.substringBeforeLast('÷', tgConfig.rootPrefix)
            DivEntry(
                messageId = msgId,
                telegramFileId = fileId,
                rawDivPath = caption,
                folderDivPath = folderDiv,
                fileName = fileName,
                sizeBytes = doc?.optLong("file_size", localFile.length()) ?: localFile.length(),
                lastModifiedMs = System.currentTimeMillis(),
                mimeType = doc?.optString("mime_type", mime) ?: mime,
                eTag = doc?.optString("file_unique_id", "") ?: ""
            )
        }
    }

    suspend fun downloadFile(
        tgConfig: TelegramVaultConfig,
        telegramFileId: String,
        destFile: File
    ): File = withContext(Dispatchers.IO) {
        val metaUrl = "https://api.telegram.org/bot${tgConfig.botToken}/getFile?file_id=$telegramFileId"
        val filePath = http.newCall(Request.Builder().url(metaUrl).get().build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Telegram getFile failed (${resp.code})")
            val json = JSONObject(raw)
            if (!json.optBoolean("ok", false)) error(json.optString("description", "File not found in Telegram"))
            json.optJSONObject("result")?.optString("file_path", "").orEmpty()
        }
        if (filePath.isBlank()) error("Empty file_path from Telegram")

        val dlUrl = "https://api.telegram.org/file/bot${tgConfig.botToken}/$filePath"
        destFile.parentFile?.mkdirs()
        http.newCall(Request.Builder().url(dlUrl).get().build()).execute().use { resp ->
            if (!resp.isSuccessful) error("Telegram file download failed (${resp.code})")
            val inStream = resp.body?.byteStream() ?: error("Empty download stream")
            inStream.use { input -> destFile.outputStream().use { out -> input.copyTo(out) } }
        }
        destFile
    }

    suspend fun editCaption(
        tgConfig: TelegramVaultConfig,
        messageId: Long,
        newCaption: String
    ) = withContext(Dispatchers.IO) {
        if (messageId <= 0L) return@withContext
        val url = "https://api.telegram.org/bot${tgConfig.botToken}/editMessageCaption?chat_id=${tgConfig.channelId.trim()}&message_id=$messageId&caption=${java.net.URLEncoder.encode(newCaption, "UTF-8")}"
        http.newCall(Request.Builder().url(url).post(okhttp3.RequestBody.EMPTY).build()).execute().close()
    }

    suspend fun deleteMessage(
        tgConfig: TelegramVaultConfig,
        messageId: Long
    ) = withContext(Dispatchers.IO) {
        if (messageId <= 0L) return@withContext
        val url = "https://api.telegram.org/bot${tgConfig.botToken}/deleteMessage?chat_id=${tgConfig.channelId.trim()}&message_id=$messageId"
        http.newCall(Request.Builder().url(url).post(okhttp3.RequestBody.EMPTY).build()).execute().close()
    }
}
