package com.ihsanmyhealth.telegramcloud

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class SecretStore(context: Context) {
    private val prefs = context.getSharedPreferences("telegram_div_cloud_prefs", Context.MODE_PRIVATE)

    suspend fun loadConfig(): HubConfig {
        val modeName = prefs.getString("printMode", PrintMode.EMBEDDED.name) ?: PrintMode.EMBEDDED.name
        val accentName = prefs.getString("accentStyle", AccentStyle.FINDER_BLUE.name) ?: AccentStyle.FINDER_BLUE.name
        val themeName = prefs.getString("themeMode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val sortName = prefs.getString("sortField", SortField.NAME.name) ?: SortField.NAME.name
        val viewName = prefs.getString("viewMode", MobileViewMode.LIST.name) ?: MobileViewMode.LIST.name
        val mapName = prefs.getString("mapLayerStyle", MapLayerStyle.STREET.name) ?: MapLayerStyle.STREET.name
        return HubConfig(
            printPortalUrl = prefs.getString("printPortalUrl", "").orEmpty(),
            printMode = runCatching { PrintMode.valueOf(modeName) }.getOrDefault(PrintMode.EMBEDDED),
            accentStyle = runCatching { AccentStyle.valueOf(accentName) }.getOrDefault(AccentStyle.FINDER_BLUE),
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            useRecycleBin = prefs.getBoolean("useRecycleBin", true),
            showHiddenFiles = prefs.getBoolean("showHiddenFiles", false),
            sortField = runCatching { SortField.valueOf(sortName) }.getOrDefault(SortField.NAME),
            sortAscending = prefs.getBoolean("sortAscending", true),
            viewMode = runCatching { MobileViewMode.valueOf(viewName) }.getOrDefault(MobileViewMode.LIST),
            photoGridColumns = prefs.getInt("photoGridColumns", 3),
            mapLayerStyle = runCatching { MapLayerStyle.valueOf(mapName) }.getOrDefault(MapLayerStyle.STREET),
            defaultUploadFolderPath = prefs.getString("defaultUploadFolderPath", "drihsan÷Personal") ?: "drihsan÷Personal"
        )
    }

    suspend fun saveConfig(cfg: HubConfig) {
        prefs.edit()
            .putString("printPortalUrl", cfg.printPortalUrl)
            .putString("printMode", cfg.printMode.name)
            .putString("accentStyle", cfg.accentStyle.name)
            .putString("themeMode", cfg.themeMode.name)
            .putBoolean("useRecycleBin", cfg.useRecycleBin)
            .putBoolean("showHiddenFiles", cfg.showHiddenFiles)
            .putString("sortField", cfg.sortField.name)
            .putBoolean("sortAscending", cfg.sortAscending)
            .putString("viewMode", cfg.viewMode.name)
            .putInt("photoGridColumns", cfg.photoGridColumns)
            .putString("mapLayerStyle", cfg.mapLayerStyle.name)
            .putString("defaultUploadFolderPath", cfg.defaultUploadFolderPath)
            .apply()
    }

    suspend fun loadTelegramConfig(): TelegramVaultConfig {
        return TelegramVaultConfig(
            botToken = prefs.getString("tgBotToken", "").orEmpty(),
            channelId = prefs.getString("tgChannelId", "").orEmpty(),
            rootPrefix = prefs.getString("tgRootPrefix", "drihsan").orEmpty().ifBlank { "drihsan" },
            apiId = prefs.getInt("tgApiId", BuildConfig.DEFAULT_TG_API_ID),
            apiHash = prefs.getString("tgApiHash", BuildConfig.DEFAULT_TG_HASH).orEmpty()
        )
    }

    suspend fun saveTelegramConfig(tg: TelegramVaultConfig) {
        prefs.edit()
            .putString("tgBotToken", tg.botToken)
            .putString("tgChannelId", tg.channelId)
            .putString("tgRootPrefix", tg.rootPrefix.ifBlank { "drihsan" })
            .putInt("tgApiId", tg.apiId)
            .putString("tgApiHash", tg.apiHash)
            .apply()
    }

    suspend fun loadDivIndexCache(): List<DivEntry> {
        return Formatters.deserializeDivEntries(prefs.getString("divIndexCache", "").orEmpty())
    }

    suspend fun saveDivIndexCache(entries: List<DivEntry>) {
        prefs.edit().putString("divIndexCache", Formatters.serializeDivEntries(entries)).apply()
    }

    suspend fun loadPinnedItems(defaults: List<PinnedItem>): List<PinnedItem> {
        val raw = prefs.getString("pinnedItems", null) ?: return defaults
        val out = mutableListOf<PinnedItem>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val srcName = o.optString("source", StorageSource.LOCAL.name)
                out += PinnedItem(
                    id = o.optString("id", "pin_$i"),
                    label = o.optString("label", "Pin"),
                    source = runCatching { StorageSource.valueOf(srcName) }.getOrDefault(StorageSource.LOCAL),
                    path = o.optString("path", ""),
                    isDir = o.optBoolean("isDir", true)
                )
            }
        }
        return if (out.isEmpty()) defaults else out
    }

    suspend fun savePinnedItems(items: List<PinnedItem>) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("label", p.label)
                put("source", p.source.name)
                put("path", p.path)
                put("isDir", p.isDir)
            })
        }
        prefs.edit().putString("pinnedItems", arr.toString()).apply()
    }

    suspend fun loadPendingEdits(): List<PendingEdit> {
        val raw = prefs.getString("pendingEdits", "") ?: ""
        if (raw.isBlank()) return emptyList()
        val out = mutableListOf<PendingEdit>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out += PendingEdit(
                    remoteDivPath = o.optString("remoteDivPath", ""),
                    telegramMessageId = o.optLong("telegramMessageId", 0L),
                    localFilePath = o.optString("localFilePath", ""),
                    baselineModifiedMs = o.optLong("baselineModifiedMs", 0L),
                    baselineSize = o.optLong("baselineSize", 0L),
                    remoteETag = o.optString("remoteETag", ""),
                    mimeType = o.optString("mimeType", "application/octet-stream")
                )
            }
        }
        return out
    }

    suspend fun savePendingEdits(edits: List<PendingEdit>) {
        val arr = JSONArray()
        edits.forEach { e ->
            arr.put(JSONObject().apply {
                put("remoteDivPath", e.remoteDivPath)
                put("telegramMessageId", e.telegramMessageId)
                put("localFilePath", e.localFilePath)
                put("baselineModifiedMs", e.baselineModifiedMs)
                put("baselineSize", e.baselineSize)
                put("remoteETag", e.remoteETag)
                put("mimeType", e.mimeType)
            })
        }
        prefs.edit().putString("pendingEdits", arr.toString()).apply()
    }

    suspend fun loadTrash(): List<TrashEntry> {
        val raw = prefs.getString("trashEntries", "") ?: ""
        if (raw.isBlank()) return emptyList()
        val out = mutableListOf<TrashEntry>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out += TrashEntry(
                    trashId = o.optString("trashId", ""),
                    originalPath = o.optString("originalPath", ""),
                    fileName = o.optString("fileName", ""),
                    isDir = o.optBoolean("isDir", false),
                    sizeBytes = o.optLong("sizeBytes", 0L),
                    deletedAtMs = o.optLong("deletedAtMs", 0L)
                )
            }
        }
        return out
    }

    suspend fun saveTrash(entries: List<TrashEntry>) {
        val arr = JSONArray()
        entries.forEach { t ->
            arr.put(JSONObject().apply {
                put("trashId", t.trashId)
                put("originalPath", t.originalPath)
                put("fileName", t.fileName)
                put("isDir", t.isDir)
                put("sizeBytes", t.sizeBytes)
                put("deletedAtMs", t.deletedAtMs)
            })
        }
        prefs.edit().putString("trashEntries", arr.toString()).apply()
    }

    suspend fun loadFavoritePhotos(): Set<String> {
        return prefs.getStringSet("favoritePhotos", emptySet()).orEmpty().toSet()
    }

    suspend fun saveFavoritePhotos(keys: Set<String>) {
        prefs.edit().putStringSet("favoritePhotos", keys).apply()
    }
}
