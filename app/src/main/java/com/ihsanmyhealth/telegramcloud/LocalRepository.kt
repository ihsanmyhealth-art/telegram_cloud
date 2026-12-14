package com.ihsanmyhealth.telegramcloud

import android.content.ContentResolver
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object LocalRepository {
    val internalRoot: File
        get() = Environment.getExternalStorageDirectory()

    val downloadsDir: File
        get() = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).apply { mkdirs() }

    val stagingDir: File
        get() = File(downloadsDir, "Staging").apply { mkdirs() }

    val printQueueDir: File
        get() = File(downloadsDir, "Print-Queue").apply { mkdirs() }

    val backupsDir: File
        get() = File(downloadsDir, "App-Backups").apply { mkdirs() }

    val documentsDir: File
        get() = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).apply { mkdirs() }

    val picturesDir: File
        get() = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).apply { mkdirs() }

    val dcimDir: File
        get() = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).apply { mkdirs() }

    val recycleBinDir: File
        get() = File(internalRoot, ".TelegramDivRecycleBin").apply { mkdirs() }

    fun ensureDefaultFolders() {
        stagingDir.mkdirs()
        printQueueDir.mkdirs()
        recycleBinDir.mkdirs()
    }

    fun defaultPins(): List<PinnedItem> = listOf(
        PinnedItem("pin_tg_root", "drihsan (Telegram ÷)", StorageSource.TELEGRAM_DIV, "drihsan", true),
        PinnedItem("pin_staging", "Staging", StorageSource.LOCAL, stagingDir.absolutePath, true),
        PinnedItem("pin_printq", "Print-Queue", StorageSource.LOCAL, printQueueDir.absolutePath, true),
        PinnedItem("pin_downloads", "Downloads", StorageSource.LOCAL, downloadsDir.absolutePath, true)
    )

    fun storageSpace(): Pair<Long, Long> {
        return runCatching {
            val stat = StatFs(internalRoot.absolutePath)
            stat.totalBytes to stat.availableBytes
        }.getOrDefault(0L to 0L)
    }

    fun list(folderPath: String, showHidden: Boolean = false): List<FileNode> {
        val dir = File(folderPath)
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        return dir.listFiles()
            ?.filter { showHidden || !it.name.startsWith(".") }
            ?.map { toNode(it) }
            .orEmpty()
    }

    fun toNode(file: File): FileNode {
        return FileNode(
            id = "local|${file.absolutePath}",
            source = StorageSource.LOCAL,
            path = file.absolutePath,
            name = file.name,
            isDir = file.isDirectory,
            sizeBytes = if (file.isFile) file.length() else 0L,
            lastModifiedMs = file.lastModified()
        )
    }

    fun createFolder(parentPath: String, name: String): File {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Folder name cannot be empty." }
        val target = File(parentPath, cleanName)
        if (!target.exists() && !target.mkdirs()) error("Could not create folder '$cleanName'.")
        return target
    }

    fun rename(path: String, newName: String): File {
        val src = File(path)
        val cleanName = newName.trim()
        require(cleanName.isNotEmpty()) { "Name cannot be empty." }
        val dst = File(src.parentFile, cleanName)
        if (dst.exists()) error("An item named '$cleanName' already exists.")
        if (!src.renameTo(dst)) error("Rename failed for '${src.name}'.")
        return dst
    }

    fun batchRename(files: List<FileNode>, prefix: String, suffix: String, findText: String, replaceText: String, addNumber: Boolean): Int {
        var count = 0
        files.forEachIndexed { idx, node ->
            val src = File(node.path)
            if (!src.exists()) return@forEachIndexed
            val base = if (node.isDir) node.name else node.name.substringBeforeLast('.')
            val ext = if (node.isDir || !node.name.contains('.')) "" else ".${node.name.substringAfterLast('.')}"
            var nextBase = if (findText.isNotEmpty()) base.replace(findText, replaceText) else base
            nextBase = "$prefix$nextBase$suffix${if (addNumber) String.format(Locale.US, "_%02d", idx + 1) else ""}"
            val dstName = "$nextBase$ext".trim()
            if (dstName.isNotEmpty() && dstName != node.name) {
                val dst = File(src.parentFile, dstName)
                if (!dst.exists() && src.renameTo(dst)) count++
            }
        }
        return count
    }

    fun deleteRecursively(path: String) {
        val f = File(path)
        if (!f.exists()) return
        val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
        if (!ok) error("Could not delete '${f.name}'.")
    }

    fun moveToRecycleBin(path: String): TrashEntry {
        recycleBinDir.mkdirs()
        val src = File(path)
        if (!src.exists()) error("File not found: ${src.name}")
        val trashId = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val target = File(recycleBinDir, trashId)
        val size = computeSize(src)
        val moved = src.renameTo(target)
        if (!moved) {
            if (src.isDirectory) src.copyRecursively(target, overwrite = true) else src.copyTo(target, overwrite = true)
            if (src.isDirectory) src.deleteRecursively() else src.delete()
        }
        return TrashEntry(
            trashId = trashId,
            originalPath = src.absolutePath,
            fileName = src.name,
            isDir = target.isDirectory,
            sizeBytes = size,
            deletedAtMs = System.currentTimeMillis()
        )
    }

    fun restoreFromRecycleBin(entry: TrashEntry): File {
        val trashed = File(recycleBinDir, entry.trashId)
        if (!trashed.exists()) error("Item no longer exists in Recycle Bin.")
        val orig = File(entry.originalPath)
        orig.parentFile?.mkdirs()
        val finalDst = if (orig.exists()) {
            val base = orig.nameWithoutExtension
            val ext = if (entry.isDir || orig.extension.isBlank()) "" else ".${orig.extension}"
            File(orig.parentFile, "${base}_restored$ext")
        } else orig
        val ok = trashed.renameTo(finalDst)
        if (!ok) {
            if (trashed.isDirectory) trashed.copyRecursively(finalDst, overwrite = true) else trashed.copyTo(finalDst, overwrite = true)
            if (trashed.isDirectory) trashed.deleteRecursively() else trashed.delete()
        }
        return finalDst
    }

    fun deleteTrashItem(entry: TrashEntry) {
        val trashed = File(recycleBinDir, entry.trashId)
        if (trashed.exists()) {
            if (trashed.isDirectory) trashed.deleteRecursively() else trashed.delete()
        }
    }

    fun copyInto(srcFile: File, dstDir: File, targetName: String = srcFile.name): File {
        dstDir.mkdirs()
        val dst = File(dstDir, targetName)
        if (srcFile.isDirectory) srcFile.copyRecursively(dst, overwrite = true) else srcFile.copyTo(dst, overwrite = true)
        return dst
    }

    fun computeSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun compressToZip(sources: List<File>, destZipFile: File): File {
        destZipFile.parentFile?.mkdirs()
        ZipOutputStream(BufferedOutputStream(FileOutputStream(destZipFile))).use { zos ->
            val buf = ByteArray(16384)
            sources.forEach { src ->
                if (!src.exists()) return@forEach
                val baseParent = src.parentFile?.absolutePath ?: ""
                src.walkTopDown().forEach { f ->
                    val rel = f.absolutePath.removePrefix(baseParent).trimStart('/')
                    if (f.isDirectory) {
                        if (rel.isNotEmpty()) {
                            zos.putNextEntry(ZipEntry("$rel/"))
                            zos.closeEntry()
                        }
                    } else if (f.isFile && f.absolutePath != destZipFile.absolutePath) {
                        zos.putNextEntry(ZipEntry(rel))
                        BufferedInputStream(FileInputStream(f)).use { bis ->
                            var read: Int
                            while (bis.read(buf).also { read = it } != -1) {
                                zos.write(buf, 0, read)
                            }
                        }
                        zos.closeEntry()
                    }
                }
            }
        }
        return destZipFile
    }

    fun extractZip(zipFile: File, targetDir: File): Int {
        targetDir.mkdirs()
        val canonicalTarget = targetDir.canonicalPath + File.separator
        var extracted = 0
        val buf = ByteArray(16384)
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(targetDir, entry.name)
                if (!outFile.canonicalPath.startsWith(canonicalTarget) && outFile.canonicalPath != targetDir.canonicalPath) {
                    error("Unsafe ZIP entry path blocked: ${entry.name}")
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        var read: Int
                        while (zis.read(buf).also { read = it } != -1) {
                            bos.write(buf, 0, read)
                        }
                    }
                    extracted++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return extracted
    }

    fun checksum(file: File, algorithm: String): String {
        val md = MessageDigest.getInstance(algorithm)
        val buf = ByteArray(32768)
        FileInputStream(file).use { input ->
            var read: Int
            while (input.read(buf).also { read = it } != -1) {
                md.update(buf, 0, read)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    fun searchFiles(query: String, showHidden: Boolean = false, limit: Int = 200): List<FileNode> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return emptyList()
        val root = internalRoot
        if (!root.exists()) return emptyList()
        val matches = mutableListOf<FileNode>()
        root.walkTopDown()
            .onEnter { dir ->
                val name = dir.name
                val parentName = dir.parentFile?.name.orEmpty()
                val isAndroidPrivate = (parentName == "Android" && (name == "data" || name == "obb"))
                !isAndroidPrivate && (showHidden || !name.startsWith("."))
            }
            .forEach { file ->
                if (file.absolutePath == root.absolutePath) return@forEach
                val name = file.name
                if (!showHidden && name.startsWith(".")) return@forEach
                if (name.lowercase(Locale.ROOT).contains(q)) {
                    matches.add(toNode(file))
                }
            }
        return matches.sortedWith(
            compareByDescending<FileNode> { it.name.lowercase(Locale.ROOT) == q }
                .thenByDescending { it.name.lowercase(Locale.ROOT).startsWith(q) }
                .thenByDescending { it.isDir }
                .thenByDescending { it.lastModifiedMs }
        ).take(limit)
    }

    fun scanCategory(category: LibraryCategory, limit: Int = 250): List<FileNode> {
        val root = internalRoot
        if (!root.exists()) return emptyList()
        val matches = mutableListOf<FileNode>()
        root.walkTopDown()
            .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "Android" }
            .filter { it.isFile }
            .forEach { file ->
                val node = toNode(file)
                val ok = when (category) {
                    LibraryCategory.IMAGES -> node.isImage
                    LibraryCategory.VIDEOS -> node.isVideo
                    LibraryCategory.AUDIO -> node.isAudio
                    LibraryCategory.DOCUMENTS -> node.isOfficeDoc || node.isPdf || node.extension in setOf("txt", "md", "log")
                    LibraryCategory.APKS -> node.isApk
                    LibraryCategory.ARCHIVES -> node.isAnyArchive
                    LibraryCategory.RECENT -> true
                }
                if (ok) matches.add(node)
            }
        return matches.sortedByDescending { it.lastModifiedMs }.take(limit)
    }

    fun analyzeStorage(): StorageAnalysisReport {
        val (total, free) = storageSpace()
        val used = (total - free).coerceAtLeast(0L)
        val catBytes = mutableMapOf<LibraryCategory, Long>()
        val catCount = mutableMapOf<LibraryCategory, Int>()
        val allFiles = mutableListOf<FileNode>()

        internalRoot.walkTopDown()
            .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "Android" }
            .filter { it.isFile }
            .forEach { f ->
                val node = toNode(f)
                allFiles.add(node)
                val cat = when {
                    node.isImage -> LibraryCategory.IMAGES
                    node.isVideo -> LibraryCategory.VIDEOS
                    node.isAudio -> LibraryCategory.AUDIO
                    node.isOfficeDoc || node.isPdf || node.extension in setOf("txt", "md", "log") -> LibraryCategory.DOCUMENTS
                    node.isApk -> LibraryCategory.APKS
                    node.isAnyArchive -> LibraryCategory.ARCHIVES
                    else -> null
                }
                if (cat != null) {
                    catBytes[cat] = (catBytes[cat] ?: 0L) + node.sizeBytes
                    catCount[cat] = (catCount[cat] ?: 0) + 1
                }
            }

        val stats = listOf(
            LibraryCategory.IMAGES, LibraryCategory.VIDEOS, LibraryCategory.AUDIO,
            LibraryCategory.DOCUMENTS, LibraryCategory.ARCHIVES, LibraryCategory.APKS
        ).map { StorageCategoryStat(it, catBytes[it] ?: 0L, catCount[it] ?: 0) }
            .sortedByDescending { it.bytes }

        val largest = allFiles.sortedByDescending { it.sizeBytes }.take(50)

        val sizeGroups = allFiles.filter { it.sizeBytes >= 10_240L && it.sizeBytes <= 150L * 1024L * 1024L }
            .groupBy { it.sizeBytes }
            .values
            .filter { it.size >= 2 }
            .take(60)

        val duplicates = mutableListOf<DuplicateGroup>()
        sizeGroups.forEach { sameSize ->
            val byHash = sameSize.groupBy { node ->
                runCatching { checksum(File(node.path), "SHA-256") }.getOrDefault("")
            }
            byHash.forEach { (hash, list) ->
                if (hash.isNotBlank() && list.size >= 2) {
                    duplicates.add(DuplicateGroup(hash.take(10), list.first().sizeBytes, list))
                }
            }
        }

        return StorageAnalysisReport(
            totalBytes = total,
            freeBytes = free,
            usedBytes = used,
            categories = stats,
            largestFiles = largest,
            duplicateGroups = duplicates.sortedByDescending { it.sizeEach * it.files.size }.take(25),
            scannedCount = allFiles.size
        )
    }

    fun loadInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val apps = runCatching { pm.getInstalledApplications(PackageManager.GET_META_DATA) }.getOrDefault(emptyList())
        return apps.mapNotNull { info ->
            val isSys = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = runCatching { pm.getApplicationLabel(info).toString() }.getOrDefault(info.packageName)
            val version = runCatching { pm.getPackageInfo(info.packageName, 0).versionName.orEmpty() }.getOrDefault("")
            val apkFile = File(info.sourceDir)
            val iconBmp = runCatching { drawableToBitmap(pm.getApplicationIcon(info)) }.getOrNull()
            InstalledAppInfo(
                appName = label,
                packageName = info.packageName,
                versionName = version,
                apkPath = info.sourceDir,
                apkSizeBytes = if (apkFile.exists()) apkFile.length() else 0L,
                isSystem = isSys,
                icon = iconBmp
            )
        }.sortedWith(compareBy<InstalledAppInfo> { it.isSystem }.thenBy { it.appName.lowercase(Locale.ROOT) })
    }

    fun backupAppApk(app: InstalledAppInfo): File {
        val src = File(app.apkPath)
        val safeName = "${app.appName}_${app.versionName}".map {
            if (it.isLetterOrDigit() || it in setOf('.', '-', '_')) it else '_'
        }.joinToString("")
        val dst = File(backupsDir, "$safeName.apk")
        src.copyTo(dst, overwrite = true)
        return dst
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, 96, 96, true)
        }
        val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    fun resolveDisplayName(resolver: ContentResolver, uri: Uri): String {
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = c.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/').orEmpty().ifBlank { "shared_${System.currentTimeMillis()}" }
    }

    fun copyUriToFile(resolver: ContentResolver, uri: Uri, destDir: File, preferredName: String = ""): File {
        destDir.mkdirs()
        val rawName = preferredName.ifBlank { resolveDisplayName(resolver, uri) }
        val forbidden = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
        val safeName = rawName.map { if (it in forbidden) '_' else it }.joinToString("")
        val destFile = File(destDir, safeName)
        val input = resolver.openInputStream(uri) ?: error("Unable to read selected file.")
        input.use { stream -> destFile.outputStream().use { out -> stream.copyTo(out) } }
        return destFile
    }
}
