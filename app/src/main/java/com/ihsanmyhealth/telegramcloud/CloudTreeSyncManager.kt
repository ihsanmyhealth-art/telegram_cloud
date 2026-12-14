package com.ihsanmyhealth.telegramcloud

import java.io.File

enum class OneWaySyncDirection(val label: String) {
    DOWN("Cloud → Local (Pull)"),
    UP("Local → Cloud (Push)")
}

object CloudTreeSyncManager {
    const val CLOUD_TREE_ROOT_NAME = "Telegram_cloud"

    // Visually render '÷' as '/' for display in the app while keeping '÷' under the hood
    fun displayPath(rawPath: String): String = rawPath.replace('÷', '/')

    // Convert a '÷' or '/' path like "home÷2026÷1.jpg" or "drihsan÷home÷2026÷1.jpg"
    // into local folder tree "<baseDir>/Telegram_cloud/home/2026/1.jpg"
    fun resolveFolderTreeDestination(
        baseDir: File,
        rawPath: String,
        rootPrefix: String = "drihsan"
    ): File {
        val slashPath = rawPath.replace('÷', '/').trim('/')
        val cleanRoot = rootPrefix.replace('÷', '/').trim('/')
        val stripped = if (cleanRoot.isNotEmpty() && (slashPath == cleanRoot || slashPath.startsWith("$cleanRoot/"))) {
            slashPath.removePrefix(cleanRoot).trimStart('/')
        } else {
            slashPath
        }
        val relative = if (stripped.isBlank()) "item.bin" else stripped
        val treeDir = File(baseDir, CLOUD_TREE_ROOT_NAME)
        return File(treeDir, relative)
    }

    // Remove cached entries that were deleted in Telegram (or no longer present in live channel state)
    fun pruneDeletedFromCache(
        cachedEntries: List<DivEntry>,
        liveMessageIds: Set<Long>,
        liveRawPaths: Set<String>
    ): List<DivEntry> {
        return cachedEntries.filter { entry ->
            val idMatch = entry.messageId > 0L && entry.messageId in liveMessageIds
            val pathMatch = entry.rawDivPath.isNotBlank() && entry.rawDivPath in liveRawPaths
            idMatch || pathMatch
        }
    }

    // Collect all files inside a local folder along with their relative '÷' subpath
    fun collectFolderUploadFiles(folder: File, parentDivFolder: String): List<Pair<File, String>> {
        if (!folder.exists()) return emptyList()
        if (folder.isFile) {
            return listOf(folder to parentDivFolder)
        }
        val rootPath = folder.absolutePath.trimEnd('/')
        return folder.walkTopDown()
            .filter { it.isFile }
            .map { file ->
                val rel = file.parentFile?.absolutePath?.trimEnd('/')
                    ?.removePrefix(rootPath)
                    ?.trim('/')
                    .orEmpty()
                val baseFolder = folder.name
                val segments = listOfNotNull(
                    parentDivFolder.takeIf { it.isNotBlank() },
                    baseFolder.takeIf { it.isNotBlank() },
                    rel.takeIf { it.isNotBlank() }?.replace('/', '÷')
                )
                file to segments.joinToString("÷")
            }
            .toList()
    }
}
