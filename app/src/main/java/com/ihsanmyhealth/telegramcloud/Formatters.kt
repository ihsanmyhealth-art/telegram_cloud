package com.ihsanmyhealth.telegramcloud

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object Formatters {
    fun bytes(size: Long): String {
        if (size <= 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(size.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
        val value = size / 1024.0.pow(digitGroups.toDouble())
        return if (digitGroups == 0) "$size B" else String.format(Locale.US, "%.1f %s", value, units[digitGroups])
    }

    fun date(ms: Long): String {
        if (ms <= 0L) return "—"
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(ms))
    }

    fun fullDate(ms: Long): String {
        if (ms <= 0L) return "—"
        return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(ms))
    }

    fun photoDayGroup(ms: Long): String {
        if (ms <= 0L) return "Unknown Date"
        return SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(ms))
    }

    fun monthLabel(ms: Long): String {
        if (ms <= 0L) return "Unknown"
        return SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(ms))
    }

    fun duration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun serializeGeoCache(cache: Map<String, PhotoGeoRecord>): String {
        val root = JSONObject()
        cache.forEach { (k, v) ->
            root.put(k, JSONObject().apply {
                if (v.lat != null) put("lat", v.lat)
                if (v.lon != null) put("lon", v.lon)
                put("camera", v.camera)
                put("dateCreatedMs", v.dateCreatedMs)
                put("dateSource", v.dateSource)
            })
        }
        return root.toString()
    }

    fun deserializeGeoCache(raw: String): MutableMap<String, PhotoGeoRecord> {
        val out = mutableMapOf<String, PhotoGeoRecord>()
        if (raw.isBlank()) return out
        runCatching {
            val root = JSONObject(raw)
            root.keys().forEach { k ->
                val obj = root.optJSONObject(k) ?: return@forEach
                out[k] = PhotoGeoRecord(
                    lat = if (obj.has("lat") && !obj.isNull("lat")) obj.optDouble("lat") else null,
                    lon = if (obj.has("lon") && !obj.isNull("lon")) obj.optDouble("lon") else null,
                    camera = obj.optString("camera", ""),
                    dateCreatedMs = obj.optLong("dateCreatedMs", 0L),
                    dateSource = obj.optString("dateSource", "")
                )
            }
        }
        return out
    }

    fun serializeDivEntries(entries: List<DivEntry>): String {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(JSONObject().apply {
                put("messageId", e.messageId)
                put("telegramFileId", e.telegramFileId)
                put("rawDivPath", e.rawDivPath)
                put("folderDivPath", e.folderDivPath)
                put("fileName", e.fileName)
                put("sizeBytes", e.sizeBytes)
                put("lastModifiedMs", e.lastModifiedMs)
                put("mimeType", e.mimeType)
                put("eTag", e.eTag)
            })
        }
        return arr.toString()
    }

    fun deserializeDivEntries(raw: String): List<DivEntry> {
        if (raw.isBlank()) return emptyList()
        val out = mutableListOf<DivEntry>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                out += DivEntry(
                    messageId = obj.optLong("messageId", 0L),
                    telegramFileId = obj.optString("telegramFileId", ""),
                    rawDivPath = obj.optString("rawDivPath", ""),
                    folderDivPath = obj.optString("folderDivPath", ""),
                    fileName = obj.optString("fileName", ""),
                    sizeBytes = obj.optLong("sizeBytes", 0L),
                    lastModifiedMs = obj.optLong("lastModifiedMs", 0L),
                    mimeType = obj.optString("mimeType", ""),
                    eTag = obj.optString("eTag", "")
                )
            }
        }
        return out
    }
}
