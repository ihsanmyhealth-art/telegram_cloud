package com.ihsanmyhealth.telegramcloud

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.BasicFileAttributes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object MediaStoreRepository {
    private const val GEO_CACHE_FILE = "photo_geo_cache.json"
    private const val MIN_VALID_EPOCH_MS = 788_918_400_000L

    private val exifDateFormats = listOf(
        "yyyy:MM:dd HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy:MM:dd HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss"
    )

    private val fullTimestampRegex = Regex("(19|20)\\d{2}[-_.]?(0[1-9]|1[0-2])[-_.]?(0[1-9]|[12]\\d|3[01])[-_.\\sT]?([01]\\d|2[0-3])[-_.]?([0-5]\\d)[-_.]?([0-5]\\d)")
    private val dateOnlyRegex = Regex("(?<!\\d)((?:19|20)\\d{2})[-_.]?(0[1-9]|1[0-2])[-_.]?(0[1-9]|[12]\\d|3[01])(?!\\d)")

    fun loadGeoCache(context: Context): MutableMap<String, PhotoGeoRecord> {
        val f = File(context.filesDir, GEO_CACHE_FILE)
        if (!f.exists()) return mutableMapOf()
        val raw = runCatching { f.readText(Charsets.UTF_8) }.getOrDefault("")
        return Formatters.deserializeGeoCache(raw)
    }

    fun saveGeoCache(context: Context, cache: Map<String, PhotoGeoRecord>) {
        runCatching {
            val f = File(context.filesDir, GEO_CACHE_FILE)
            f.writeText(Formatters.serializeGeoCache(cache), Charsets.UTF_8)
        }
    }

    fun cacheKeyFor(item: PhotoItem): String = "${item.id}|${item.sizeBytes}"

    private fun isValidDate(ms: Long): Boolean {
        val maxFuture = System.currentTimeMillis() + 86_400_000L * 2
        return ms in MIN_VALID_EPOCH_MS..maxFuture
    }

    private fun parseExifDateMs(raw: String?): Long {
        val s = raw?.trim().orEmpty()
        if (s.isBlank() || s.startsWith("0000")) return 0L
        for (pat in exifDateFormats) {
            val ms = runCatching {
                SimpleDateFormat(pat, Locale.US).apply { isLenient = false }.parse(s)?.time
            }.getOrNull()
            if (ms != null && isValidDate(ms)) return ms
        }
        return 0L
    }

    fun parseDateFromFilename(name: String): Long {
        val mFull = fullTimestampRegex.find(name)
        if (mFull != null) {
            val digits = mFull.value.filter { it.isDigit() }
            if (digits.length >= 14) {
                val yr = digits.substring(0, 4).toIntOrNull() ?: 0
                val mo = digits.substring(4, 6).toIntOrNull() ?: 0
                val dy = digits.substring(6, 8).toIntOrNull() ?: 0
                val hr = digits.substring(8, 10).toIntOrNull() ?: 0
                val mn = digits.substring(10, 12).toIntOrNull() ?: 0
                val sc = digits.substring(12, 14).toIntOrNull() ?: 0
                val ms = runCatching {
                    Calendar.getInstance().apply {
                        isLenient = false
                        set(yr, mo - 1, dy, hr, mn, sc)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }.getOrNull()
                if (ms != null && isValidDate(ms)) return ms
            }
        }
        val mDate = dateOnlyRegex.find(name)
        if (mDate != null) {
            val yr = mDate.groupValues[1].toIntOrNull() ?: 0
            val mo = mDate.groupValues[2].toIntOrNull() ?: 0
            val dy = mDate.groupValues[3].toIntOrNull() ?: 0
            val ms = runCatching {
                Calendar.getInstance().apply {
                    isLenient = false
                    set(yr, mo - 1, dy, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            }.getOrNull()
            if (ms != null && isValidDate(ms)) return ms
        }
        return 0L
    }

    private fun readFileCreationMs(path: String, modifiedMs: Long): Long {
        if (path.isBlank()) return 0L
        return runCatching {
            val f = File(path)
            if (!f.exists()) return 0L
            val attrs = Files.readAttributes(f.toPath(), BasicFileAttributes::class.java)
            val created = attrs.creationTime().toMillis()
            if (isValidDate(created) && (modifiedMs <= 0L || created <= modifiedMs + 1000L)) created else 0L
        }.getOrDefault(0L)
    }

    fun loadDeviceMedia(context: Context): List<PhotoItem> {
        val resolver = context.contentResolver
        val geoCache = loadGeoCache(context)
        val items = mutableListOf<PhotoItem>()
        val imgProj = arrayOf(
            MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED, MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.SIZE, MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT, MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.DATA
        )
        runCatching {
            resolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imgProj, null, null,
                "${MediaStore.Images.Media.DATE_TAKEN} DESC, ${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { c ->
                val colId = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val colName = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val colBucket = c.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val colTaken = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                val colAdded = c.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                val colMod = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
                val colSize = c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val colW = c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val colH = c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val colMime = c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val colData = c.getColumnIndex(MediaStore.Images.Media.DATA)
                while (c.moveToNext()) {
                    val id = c.getLong(colId)
                    val size = c.getLong(colSize)
                    val path = if (colData >= 0) c.getString(colData).orEmpty() else ""
                    val taken = c.getLong(colTaken)
                    val addedMs = if (colAdded >= 0) c.getLong(colAdded) * 1000L else 0L
                    val modMs = c.getLong(colMod) * 1000L
                    val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                    val name = c.getString(colName).orEmpty().ifBlank { "photo_$id.jpg" }
                    val itemId = "img_$id"
                    val cached = geoCache["$itemId|$size"]
                    val (resolvedMs, sourceLabel) = resolveDateCreated(cached?.dateCreatedMs ?: 0L, taken, name, path, addedMs, modMs)
                    items += PhotoItem(
                        id = itemId, contentUri = uri, localPath = path, name = name,
                        bucketName = c.getString(colBucket).orEmpty().ifBlank { "Photos" },
                        dateTakenMs = resolvedMs, dateCreatedSource = sourceLabel, sizeBytes = size,
                        width = c.getInt(colW), height = c.getInt(colH),
                        mimeType = c.getString(colMime).orEmpty().ifBlank { "image/jpeg" },
                        isVideo = false, isRemote = false, latitude = cached?.lat, longitude = cached?.lon,
                        cameraModel = cached?.camera.orEmpty()
                    )
                }
            }
        }
        return items.sortedByDescending { it.dateTakenMs }
    }

    private fun resolveDateCreated(cachedExifMs: Long, mediaStoreTakenMs: Long, fileName: String, path: String, addedMs: Long, modifiedMs: Long): Pair<Long, String> {
        if (isValidDate(cachedExifMs)) return cachedExifMs to "EXIF"
        if (isValidDate(mediaStoreTakenMs)) return mediaStoreTakenMs to "Date Taken"
        val fromName = parseDateFromFilename(fileName)
        if (isValidDate(fromName)) return fromName to "Filename"
        val attrCreated = readFileCreationMs(path, modifiedMs)
        if (isValidDate(attrCreated)) return attrCreated to "Created"
        if (isValidDate(addedMs)) return addedMs to "Date Added"
        return modifiedMs to "Date Modified"
    }

    private fun openUnredactedExif(context: Context, item: PhotoItem): ExifInterface? {
        if (item.localPath.isNotBlank()) {
            val f = File(item.localPath)
            if (f.exists() && f.canRead()) {
                val ex = runCatching { ExifInterface(f) }.getOrNull()
                if (ex != null) return ex
            }
        }
        val uri: Uri = item.contentUri ?: return null
        val hasMediaLoc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
        } else true
        val targetUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && hasMediaLoc) {
            runCatching { MediaStore.setRequireOriginal(uri) }.getOrDefault(uri)
        } else uri
        return runCatching { context.contentResolver.openInputStream(targetUri)?.use { ExifInterface(it) } }.getOrNull()
    }

    fun scanPhotoMetadata(context: Context, photos: List<PhotoItem>, forceRescan: Boolean = false, onProgress: (Int, Int, Int) -> Unit): List<PhotoItem> {
        val cache = if (forceRescan) mutableMapOf() else loadGeoCache(context)
        val imageItems = photos.filter { !it.isVideo && !it.isRemote }
        val total = imageItems.size
        var scanned = 0
        var withGps = 0
        var modified = false
        val updatedMap = mutableMapOf<String, PhotoItem>()
        imageItems.forEach { item ->
            scanned++
            val key = cacheKeyFor(item)
            val rec = cache[key] ?: run {
                val exif = openUnredactedExif(context, item)
                val latLong = runCatching { exif?.latLong }.getOrNull()
                val lat = if (latLong != null && latLong.size == 2 && !(latLong[0] == 0.0 && latLong[1] == 0.0)) latLong[0] else null
                val lon = if (latLong != null && latLong.size == 2 && !(latLong[0] == 0.0 && latLong[1] == 0.0)) latLong[1] else null
                val make = exif?.getAttribute(ExifInterface.TAG_MAKE).orEmpty().trim()
                val model = exif?.getAttribute(ExifInterface.TAG_MODEL).orEmpty().trim()
                val cam = listOf(make, model).filter { it.isNotBlank() }.joinToString(" ")
                val origDate = parseExifDateMs(exif?.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL))
                    .let { if (it > 0L) it else parseExifDateMs(exif?.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)) }
                PhotoGeoRecord(lat = lat, lon = lon, camera = cam, dateCreatedMs = origDate, dateSource = if (origDate > 0L) "EXIF" else "").also {
                    cache[key] = it
                    modified = true
                }
            }
            if (rec.lat != null && rec.lon != null) withGps++
            val finalDateMs = if (rec.dateCreatedMs > 0L) rec.dateCreatedMs else item.dateTakenMs
            val finalDateSrc = if (rec.dateCreatedMs > 0L) "EXIF" else item.dateCreatedSource
            updatedMap[item.id] = item.copy(latitude = rec.lat, longitude = rec.lon, cameraModel = rec.camera.ifBlank { item.cameraModel }, dateTakenMs = finalDateMs, dateCreatedSource = finalDateSrc)
            if (scanned % 25 == 0 || scanned == total) onProgress(scanned, total, withGps)
        }
        if (modified) saveGeoCache(context, cache)
        return photos.map { updatedMap[it.id] ?: it }.sortedByDescending { it.dateTakenMs }
    }

    fun groupAlbums(items: List<PhotoItem>): List<PhotoAlbum> {
        return items.groupBy { it.bucketName }.map { (bucket, list) ->
            val sorted = list.sortedByDescending { it.dateTakenMs }
            PhotoAlbum(name = bucket, cover = sorted.first(), count = sorted.size, items = sorted)
        }.sortedByDescending { it.count }
    }

    fun readExif(context: Context, item: PhotoItem): PhotoExifInfo {
        var make = ""; var model = ""; var fNumber = ""; var exposure = ""; var iso = ""; var focal = ""; var exifDate = ""
        var lat: Double? = item.latitude; var lon: Double? = item.longitude
        if (!item.isVideo && !item.isRemote) {
            runCatching {
                val exif = openUnredactedExif(context, item)
                if (exif != null) {
                    make = exif.getAttribute(ExifInterface.TAG_MAKE).orEmpty().trim()
                    model = exif.getAttribute(ExifInterface.TAG_MODEL).orEmpty().trim()
                    fNumber = exif.getAttribute(ExifInterface.TAG_F_NUMBER).orEmpty()
                    exposure = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME).orEmpty()
                    iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY).orEmpty()
                    focal = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH).orEmpty()
                    exifDate = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL).orEmpty().ifBlank { exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED).orEmpty() }
                    val latLong = exif.latLong
                    if (latLong != null && latLong.size == 2 && !(latLong[0] == 0.0 && latLong[1] == 0.0)) { lat = latLong[0]; lon = latLong[1] }
                }
            }
        }
        val cameraStr = listOf(make, model).filter { it.isNotBlank() }.joinToString(" ").ifBlank { item.cameraModel.ifBlank { "—" } }
        val formattedShutter = exposure.toDoubleOrNull()?.let { sec -> if (sec > 0 && sec < 1.0) "1/${(1.0 / sec).toInt()}s" else "${sec}s" }.orEmpty()
        val formattedFocal = if (focal.contains("/")) { val p = focal.split("/"); val n = p.getOrNull(0)?.toDoubleOrNull(); val d = p.getOrNull(1)?.toDoubleOrNull(); if (n != null && d != null && d > 0) "${(n / d).toInt()}mm" else "" } else if (focal.isNotBlank()) "${focal}mm" else ""
        val settings = listOfNotNull(if (fNumber.isNotBlank()) "f/$fNumber" else null, formattedShutter.ifBlank { null }, if (iso.isNotBlank()) "ISO $iso" else null, formattedFocal.ifBlank { null })
        val srcSuffix = if (item.dateCreatedSource.isNotBlank()) " (${item.dateCreatedSource})" else ""
        return PhotoExifInfo(fileName = item.name, dimensions = if (item.width > 0 && item.height > 0) "${item.width} x ${item.height}" else "—", sizeText = Formatters.bytes(item.sizeBytes), dateTaken = exifDate.ifBlank { Formatters.fullDate(item.dateTakenMs) } + srcSuffix, camera = cameraStr, lensSettings = settings.joinToString(" · ").ifBlank { "—" }, path = if (item.isRemote) (item.sourceNode?.path ?: item.remoteUrl) else item.localPath.ifBlank { item.contentUri?.toString().orEmpty() }, latitude = lat, longitude = lon)
    }
}