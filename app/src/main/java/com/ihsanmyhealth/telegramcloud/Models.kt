package com.ihsanmyhealth.telegramcloud

import android.graphics.Bitmap
import android.net.Uri
import java.io.File
import java.util.Locale

enum class MobileTab {
    HOME, FILES, PHOTOS, PINNED, TOOLS
}

enum class StorageSource {
    LOCAL, CATEGORY, TELEGRAM_DIV
}

enum class SearchScope(val label: String) {
    FOLDER("Folder"),
    DEVICE("Device"),
    TELEGRAM("Telegram ÷")
}

enum class FileTypeFilter {
    ALL, DOCS, PDF, IMAGES, VIDEOS, AUDIO, ARCHIVES, FOLDERS
}

enum class SortField {
    NAME, DATE, SIZE, KIND
}

enum class MobileViewMode {
    LIST, GRID
}

enum class ClipboardOp {
    COPY, CUT
}

enum class LibraryCategory(val label: String) {
    IMAGES("Photos"),
    VIDEOS("Videos"),
    AUDIO("Audio"),
    DOCUMENTS("Documents"),
    ARCHIVES("Archives"),
    APKS("APKs"),
    RECENT("Recent")
}

enum class PrintMode {
    EMBEDDED, HOSTED
}

enum class MapLayerStyle(val label: String) {
    STREET("Street"),
    SATELLITE("Satellite"),
    TERRAIN("Terrain")
}

enum class PhotoSubTab {
    TIMELINE, ALBUMS, MAP, FAVORITES, CLOUD
}

enum class PhotoFilter {
    ALL, PHOTOS, VIDEOS, CAMERA, SCREENSHOTS
}

data class HubConfig(
    val printPortalUrl: String = "",
    val printMode: PrintMode = PrintMode.EMBEDDED,
    val accentStyle: AccentStyle = AccentStyle.FINDER_BLUE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useRecycleBin: Boolean = true,
    val showHiddenFiles: Boolean = false,
    val sortField: SortField = SortField.NAME,
    val sortAscending: Boolean = true,
    val viewMode: MobileViewMode = MobileViewMode.LIST,
    val photoGridColumns: Int = 3,
    val mapLayerStyle: MapLayerStyle = MapLayerStyle.STREET,
    val defaultUploadFolderPath: String = "drihsan÷Personal"
)

data class TelegramVaultConfig(
    val botToken: String = "",
    val channelId: String = "",
    val rootPrefix: String = "drihsan",
    val apiId: Int = 0,
    val apiHash: String = ""
) {
    val isConfigured: Boolean
        get() = botToken.isNotBlank() && channelId.isNotBlank()
}

data class DivEntry(
    val messageId: Long,
    val telegramFileId: String,
    val rawDivPath: String,
    val folderDivPath: String,
    val fileName: String,
    val sizeBytes: Long = 0L,
    val lastModifiedMs: Long = 0L,
    val mimeType: String = "",
    val eTag: String = ""
)

data class LocationRef(
    val source: StorageSource,
    val path: String,
    val category: LibraryCategory? = null
) {
    val key: String
        get() = "${source.name}|${category?.name.orEmpty()}|${path.trimEnd('÷', '/')}"

    fun displayTitle(downloadsPath: String, rootPrefix: String): String {
        return when (source) {
            StorageSource.CATEGORY -> category?.label ?: "Library"
            StorageSource.LOCAL -> {
                val clean = path.trimEnd('/')
                if (clean.isBlank() || clean == LocalRepository.internalRoot.absolutePath.trimEnd('/')) "Internal"
                else if (clean == downloadsPath.trimEnd('/')) "Downloads"
                else File(clean).name.ifBlank { clean }
            }
            StorageSource.TELEGRAM_DIV -> {
                val visual = CloudTreeSyncManager.displayPath(path.ifBlank { rootPrefix.ifBlank { "drihsan" } })
                visual.substringAfterLast('/').ifBlank { visual }
            }
        }
    }
}

data class BreadcrumbSegment(
    val label: String,
    val location: LocationRef
)

data class FileNode(
    val id: String,
    val source: StorageSource,
    val path: String,
    val name: String,
    val isDir: Boolean,
    val sizeBytes: Long = 0L,
    val lastModifiedMs: Long = 0L,
    val rawDivPath: String = "",
    val telegramMessageId: Long = 0L,
    val telegramFileId: String = "",
    val mimeType: String = "",
    val eTag: String = ""
) {
    val extension: String
        get() = if (isDir || !name.contains('.')) "" else name.substringAfterLast('.').lowercase(Locale.ROOT)

    val isImage: Boolean
        get() = extension in setOf("jpg", "jpeg", "png", "webp", "heic", "heif", "gif", "bmp")

    val isVideo: Boolean
        get() = extension in setOf("mp4", "m4v", "mkv", "mov", "avi", "webm", "3gp")

    val isAudio: Boolean
        get() = extension in setOf("mp3", "wav", "m4a", "flac", "ogg", "aac", "opus")

    val isPdf: Boolean
        get() = extension == "pdf"

    val isOfficeDoc: Boolean
        get() = extension in setOf("doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "rtf", "csv")

    val isZipArchive: Boolean
        get() = extension == "zip"

    val isAnyArchive: Boolean
        get() = extension in setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")

    val isApk: Boolean
        get() = extension == "apk"

    val isPrintable: Boolean
        get() = isImage || isPdf || extension in setOf("txt", "md", "html", "htm", "csv")

    val isGeminiFriendly: Boolean
        get() = isImage || isPdf || extension in setOf("txt", "md", "csv", "json", "xml", "doc", "docx")

    val kindLabel: String
        get() = when {
            isDir -> "Folder"
            isPdf -> "PDF Document"
            isImage -> "Image"
            isVideo -> "Video"
            isAudio -> "Audio"
            isApk -> "Android APK"
            isAnyArchive -> "Archive"
            isOfficeDoc -> "Office Document"
            extension.isNotBlank() -> "${extension.uppercase(Locale.ROOT)} File"
            else -> "File"
        }

    fun targetFolderLocation(): LocationRef {
        return LocationRef(source = source, path = path)
    }
}

data class PinnedItem(
    val id: String,
    val label: String,
    val source: StorageSource,
    val path: String,
    val isDir: Boolean
) {
    fun toLocationRef(): LocationRef = LocationRef(source = source, path = path)

    fun toFileNode(): FileNode = FileNode(
        id = id,
        source = source,
        path = path,
        name = label,
        isDir = isDir,
        rawDivPath = if (source == StorageSource.TELEGRAM_DIV) path else ""
    )
}

data class ClipboardState(
    val op: ClipboardOp,
    val items: List<FileNode>
)

data class PendingEdit(
    val remoteDivPath: String,
    val telegramMessageId: Long,
    val localFilePath: String,
    val baselineModifiedMs: Long,
    val baselineSize: Long,
    val remoteETag: String = "",
    val mimeType: String = "application/octet-stream"
) {
    val displayName: String
        get() = File(localFilePath).name.ifBlank {
            CloudTreeSyncManager.displayPath(remoteDivPath).substringAfterLast('/')
        }
}

data class TrashEntry(
    val trashId: String,
    val originalPath: String,
    val fileName: String,
    val isDir: Boolean,
    val sizeBytes: Long,
    val deletedAtMs: Long
)

data class IncomingShareItem(
    val displayName: String,
    val mimeType: String,
    val localFile: File
)

data class StorageCategoryStat(
    val category: LibraryCategory,
    val bytes: Long,
    val count: Int
)

data class DuplicateGroup(
    val hashShort: String,
    val sizeEach: Long,
    val files: List<FileNode>
)

data class StorageAnalysisReport(
    val totalBytes: Long,
    val freeBytes: Long,
    val usedBytes: Long,
    val categories: List<StorageCategoryStat>,
    val largestFiles: List<FileNode>,
    val duplicateGroups: List<DuplicateGroup>,
    val scannedCount: Int
)

data class InstalledAppInfo(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val apkPath: String,
    val apkSizeBytes: Long,
    val isSystem: Boolean,
    val icon: Bitmap? = null
)

data class PhotoItem(
    val id: String,
    val contentUri: Uri? = null,
    val localPath: String = "",
    val remoteUrl: String = "",
    val name: String,
    val bucketName: String,
    val dateTakenMs: Long,
    val dateCreatedSource: String = "",
    val sizeBytes: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val mimeType: String = "image/jpeg",
    val durationMs: Long = 0L,
    val isVideo: Boolean = false,
    val isRemote: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val cameraModel: String = "",
    val sourceNode: FileNode? = null
) {
    val hasGps: Boolean
        get() = latitude != null && longitude != null

    val favoriteKey: String
        get() = if (isRemote) "remote|$id|$name" else "local|$name|$sizeBytes"
}

data class PhotoAlbum(
    val name: String,
    val cover: PhotoItem,
    val count: Int,
    val items: List<PhotoItem>
)

data class PhotoGeoRecord(
    val lat: Double? = null,
    val lon: Double? = null,
    val camera: String = "",
    val dateCreatedMs: Long = 0L,
    val dateSource: String = ""
)

data class PhotoExifInfo(
    val fileName: String,
    val dimensions: String,
    val sizeText: String,
    val dateTaken: String,
    val camera: String,
    val lensSettings: String,
    val path: String,
    val latitude: Double?,
    val longitude: Double?
)
