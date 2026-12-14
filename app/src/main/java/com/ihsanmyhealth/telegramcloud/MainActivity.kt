package com.ihsanmyhealth.telegramcloud

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var secretStore: SecretStore

    private var config by mutableStateOf(HubConfig())
    private var tgConfig by mutableStateOf(TelegramVaultConfig())
    private val divEntries = mutableStateListOf<DivEntry>()

    private var activeTab by mutableStateOf(MobileTab.HOME)
    private var currentLocation by mutableStateOf(LocationRef(StorageSource.LOCAL, ""))
    private var rawItems by mutableStateOf<List<FileNode>>(emptyList())
    private var searchActive by mutableStateOf(false)
    private var searchQuery by mutableStateOf("")
    private var searchScope by mutableStateOf(SearchScope.FOLDER)
    private var isSearchingGlobal by mutableStateOf(false)
    private var globalSearchResults by mutableStateOf<List<FileNode>>(emptyList())
    private var searchJob: Job? = null
    private var photoSearchActive by mutableStateOf(false)
    private var photoSearchQuery by mutableStateOf("")
    private var inspectorNode by mutableStateOf<FileNode?>(null)
    private var typeFilter by mutableStateOf(FileTypeFilter.ALL)
    private var isBusy by mutableStateOf(false)
    private var statusText by mutableStateOf("")
    private var statusIsError by mutableStateOf(false)
    private var showStatusDetailDialog by mutableStateOf(false)
    private var storageTotalFree by mutableStateOf(0L to 0L)

    private val backStack = mutableStateListOf<LocationRef>()
    private val pinnedItems = mutableStateListOf<PinnedItem>()
    private val pendingEdits = mutableStateListOf<PendingEdit>()
    private val dirtyEdits = mutableStateListOf<PendingEdit>()
    private val trashEntries = mutableStateListOf<TrashEntry>()
    private var clipboard by mutableStateOf<ClipboardState?>(null)

    private var multiSelectActive by mutableStateOf(false)
    private val selectedIds = mutableStateListOf<String>()

    private var hasMediaPermission by mutableStateOf(false)
    private var hasMediaLocationPermission by mutableStateOf(false)
    private val devicePhotos = mutableStateListOf<PhotoItem>()
    private var isScanningGeo by mutableStateOf(false)
    private var geoScanProgress by mutableStateOf("")
    private var geoScanJob: Job? = null
    private var didAutoGeoScan by mutableStateOf(false)
    private val favoritePhotoKeys = mutableStateListOf<String>()
    private var isLoadingDevicePhotos by mutableStateOf(false)
    private var cloudPhotoPath by mutableStateOf("drihsan")
    private val cloudPhotoFolders = mutableStateListOf<FileNode>()
    private val cloudPhotos = mutableStateListOf<PhotoItem>()
    private var isLoadingCloudPhotos by mutableStateOf(false)

    private var actionSheetNode by mutableStateOf<FileNode?>(null)
    private var showCreateSheet by mutableStateOf(false)
    private var showSettingsDialog by mutableStateOf(false)
    private var showTelegramSetupDialog by mutableStateOf(false)
    private var showNewFolderDialog by mutableStateOf(false)
    private var renameTarget by mutableStateOf<FileNode?>(null)
    private var deleteTargets by mutableStateOf<List<FileNode>>(emptyList())
    private var conflictEdit by mutableStateOf<PendingEdit?>(null)
    private val incomingShareItems = mutableStateListOf<IncomingShareItem>()
    private var showRecycleBin by mutableStateOf(false)
    private var showAnalyzer by mutableStateOf(false)
    private var analyzerReport by mutableStateOf<StorageAnalysisReport?>(null)
    private var isAnalyzing by mutableStateOf(false)
    private var showAppsSheet by mutableStateOf(false)
    private val installedApps = mutableStateListOf<InstalledAppInfo>()
    private var isLoadingApps by mutableStateOf(false)
    private var batchRenameTargets by mutableStateOf<List<FileNode>>(emptyList())
    private var propertiesTarget by mutableStateOf<FileNode?>(null)

    private var triggerImportPicker: (() -> Unit)? = null
    private var triggerMediaPerm: (() -> Unit)? = null
    private var triggerMediaLocationPerm: (() -> Unit)? = null

    private val hubActions: HubActions = object : HubActions {
        override fun onTabChange(tab: MobileTab) = switchTab(tab)
        override fun onToggleLightDark() = toggleLightDarkTheme()
        override fun onOpenCategory(category: LibraryCategory) = openCategory(category)
        override fun onOpenTelegramRoot() = openTelegramRoot()
        override fun onNavigate(location: LocationRef) = navigateTo(location, pushHistory = true)
        override fun onGoBack() = goBack()
        override fun onRefresh() = refreshCurrent()
        override fun onSearchToggle(active: Boolean) { if (active) searchActive = true else closeFileSearch() }
        override fun onSearchChange(query: String) {
            searchQuery = query
            if (searchScope != SearchScope.FOLDER) triggerGlobalSearch(query)
        }
        override fun onSearchScopeChange(scope: SearchScope) = changeSearchScope(scope)
        override fun onQuickGlobalSearchFromHome() = startGlobalSearchFromHome()
        override fun onPhotoSearchToggle(active: Boolean) { photoSearchActive = active; if (!active) photoSearchQuery = "" }
        override fun onPhotoSearchChange(query: String) { photoSearchQuery = query }
        override fun onTypeFilterChange(filter: FileTypeFilter) { typeFilter = filter }
        override fun onToggleViewMode() {
            updateConfig(config.copy(viewMode = if (config.viewMode == MobileViewMode.LIST) MobileViewMode.GRID else MobileViewMode.LIST))
        }
        override fun onSortChange(field: SortField) {
            updateConfig(config.copy(sortField = field, sortAscending = if (config.sortField == field) !config.sortAscending else true))
        }
        override fun onItemTap(node: FileNode) {
            if (multiSelectActive) toggleSelection(node.id)
            else if (node.isDir) navigateTo(node.targetFolderLocation(), pushHistory = true)
            else openFileDirectly(node)
        }
        override fun onItemSelectInspector(node: FileNode?) { inspectorNode = node }
        override fun onItemMore(node: FileNode) { if (multiSelectActive) toggleSelection(node.id) else actionSheetNode = node }
        override fun onDismissActionSheet() { actionSheetNode = null }
        override fun onToggleMultiSelect(enable: Boolean) { multiSelectActive = enable; selectedIds.clear() }
        override fun onSelectAllToggle() {
            val visible = currentFilteredItems()
            if (selectedIds.size == visible.size) selectedIds.clear()
            else { selectedIds.clear(); selectedIds.addAll(visible.map { it.id }) }
        }
        override fun onBatchCopy() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds }
            if (nodes.isNotEmpty()) { clipboard = ClipboardState(ClipboardOp.COPY, nodes); setStatus("Copied ${nodes.size} item(s).") }
            exitMultiSelect()
        }
        override fun onBatchCut() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds }
            if (nodes.isNotEmpty()) { clipboard = ClipboardState(ClipboardOp.CUT, nodes); setStatus("Ready to move ${nodes.size} item(s).") }
            exitMultiSelect()
        }
        override fun onBatchDelete() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds }
            if (nodes.isNotEmpty()) deleteTargets = nodes
        }
        override fun onBatchShare() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds && !it.isDir }
            if (nodes.isNotEmpty()) shareMultipleNodes(nodes)
            exitMultiSelect()
        }
        override fun onBatchTransfer() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds && !it.isDir }
            if (nodes.isNotEmpty()) batchTransferShortcut(nodes)
        }
        override fun onBatchCompressZip() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds }
            if (nodes.isNotEmpty()) compressNodesToZip(nodes)
        }
        override fun onBatchRename() {
            val nodes = activeSearchOrFolderItems().filter { it.id in selectedIds && (it.source == StorageSource.LOCAL || it.source == StorageSource.CATEGORY) }
            if (nodes.isNotEmpty()) batchRenameTargets = nodes else setStatus("Batch rename applies to local files.")
        }
        override fun onOpenCreateSheet(open: Boolean) { showCreateSheet = open }
        override fun onTriggerImportFiles() { triggerImportPicker?.invoke() }
        override fun onRequestNewFolder(open: Boolean) { showNewFolderDialog = open }
        override fun onConfirmNewFolder(name: String) = createFolder(name)
        override fun onRequestRename(node: FileNode?) { renameTarget = node }
        override fun onConfirmRename(node: FileNode, newName: String) = renameNode(node, newName)
        override fun onRequestDelete(nodes: List<FileNode>) { deleteTargets = nodes }
        override fun onConfirmDelete(nodes: List<FileNode>) = deleteNodes(nodes)
        override fun onCopyNode(node: FileNode) { clipboard = ClipboardState(ClipboardOp.COPY, listOf(node)); setStatus("Copied \"${node.name}\"") }
        override fun onCutNode(node: FileNode) { clipboard = ClipboardState(ClipboardOp.CUT, listOf(node)); setStatus("Ready to move \"${node.name}\"") }
        override fun onPasteHere() = pasteClipboardHere()
        override fun onClearClipboard() { clipboard = null; clearStatus() }
        override fun onCompressNode(node: FileNode) = compressNodesToZip(listOf(node))
        override fun onExtractZipNode(node: FileNode) = extractZipNode(node)
        override fun onShowProperties(node: FileNode?) { propertiesTarget = node }
        override fun onPinNode(node: FileNode) = togglePinForNode(node)
        override fun onPinCurrentFolder() = pinCurrentLocation()
        override fun onOpenPinned(pin: PinnedItem) { if (pin.isDir) navigateTo(pin.toLocationRef(), pushHistory = true) else openFileDirectly(pin.toFileNode()) }
        override fun onUnpin(pin: PinnedItem) = unpin(pin)
        override fun onMovePin(pin: PinnedItem, delta: Int) = movePin(pin, delta)
        override fun onOpenWithMobi(node: FileNode) = openWithMobi(node)
        override fun onOpenWithChooser(node: FileNode) = openWithSystemChooser(node)
        override fun onOpenWithGeminiApp(node: FileNode) = openWithGemini(node, forceWeb = false)
        override fun onOpenWithGeminiWeb(node: FileNode) = openWithGemini(node, forceWeb = true)
        override fun onLaunchMobiApp() { if (!ActionRouter.launchMobiOfficeApp(this@MainActivity)) setStatus("MobiOffice is not installed.", isError = true) }
        override fun onLaunchGeminiApp() = ActionRouter.launchGeminiAppOrWeb(this@MainActivity)
        override fun onOpenWithPrintEmbedded(node: FileNode?) = openWithPrintTool(node, forceHosted = false)
        override fun onOpenWithPrintHosted(node: FileNode?) = openWithPrintTool(node, forceHosted = true)
        override fun onSendToStaging(node: FileNode) = sendToLocalStaging(node)
        override fun onUploadToTelegram(node: FileNode) = uploadNodeToTelegram(node)
        override fun onShareNode(node: FileNode) = shareNode(node)
        override fun onRequestSettings(open: Boolean) { showSettingsDialog = open }
        override fun onSaveConfig(updated: HubConfig) {
            val hiddenChanged = updated.showHiddenFiles != config.showHiddenFiles
            updateConfig(updated)
            if (hiddenChanged && currentLocation.source == StorageSource.LOCAL) loadLocation(currentLocation, pushHistory = false)
        }
        override fun onRequestTelegramSetup(open: Boolean) { showTelegramSetupDialog = open }
        override fun onSaveTelegramConfig(updated: TelegramVaultConfig) = saveTelegramVault(updated)
        override fun onDismissStatus() = clearStatus()
        override fun onShowStatusDetail(show: Boolean) { showStatusDetailDialog = show }
        override fun onSyncPendingEdit(edit: PendingEdit, force: Boolean) = pushPendingEdit(edit, force)
        override fun onDismissPendingEdit(edit: PendingEdit) = dismissPendingEdit(edit)
        override fun onResolveConflict(edit: PendingEdit, overwrite: Boolean) {
            conflictEdit = null
            if (overwrite) pushPendingEdit(edit, force = true) else dismissPendingEdit(edit)
        }
        override fun onSaveIncomingToTelegram(targetDivPath: String) = saveIncomingToTelegram(targetDivPath)
        override fun onSaveIncomingToLocal(subfolder: String) = saveIncomingToLocal(subfolder)
        override fun onOpenIncomingInPrint() = openIncomingInPrintTool()
        override fun onDismissIncoming() { incomingShareItems.clear() }
        override fun onOpenRecycleBin(open: Boolean) { showRecycleBin = open }
        override fun onRestoreTrash(entry: TrashEntry) = restoreTrashEntry(entry)
        override fun onDeleteTrashForever(entry: TrashEntry) = deleteTrashForever(entry)
        override fun onEmptyTrash() = emptyRecycleBin()
        override fun onOpenAnalyzer(open: Boolean) { showAnalyzer = open; if (open && analyzerReport == null) runStorageAnalyzer() }
        override fun onRescanAnalyzer() = runStorageAnalyzer()
        override fun onDeleteAnalyzerFile(node: FileNode) { deleteNodes(listOf(node)); analyzerReport = null; runStorageAnalyzer() }
        override fun onOpenAppsSheet(open: Boolean) { showAppsSheet = open; if (open && installedApps.isEmpty()) loadInstalledApps() }
        override fun onBackupAppApk(app: InstalledAppInfo) = backupApk(app)
        override fun onDismissBatchRename() { batchRenameTargets = emptyList() }
        override fun onConfirmBatchRename(prefix: String, suffix: String, findText: String, replaceText: String, addNumber: Boolean) = applyBatchRename(prefix, suffix, findText, replaceText, addNumber)
        override fun onRequestMediaPermission() { triggerMediaPerm?.invoke() }
        override fun onRequestMediaLocationPermission() { triggerMediaLocationPerm?.invoke() }
        override fun onRefreshDevicePhotos() = loadDevicePhotos(triggerGeoAfter = true)
        override fun onRescanGeo() = scanPhotoGeoMetadata(forceRescan = true)
        override fun onMapLayerChange(style: MapLayerStyle) = updateConfig(config.copy(mapLayerStyle = style))
        override fun onPhotoGridColumnsChange(cols: Int) = updateConfig(config.copy(photoGridColumns = cols))
        override fun onToggleFavoritePhoto(item: PhotoItem) = togglePhotoFavorite(item)
        override fun onOpenPhotoCloudFolder(node: FileNode) { cloudPhotoPath = node.path; refreshCloudPhotosView() }
        override fun onPhotoCloudFolderUp() {
            val parts = cloudPhotoPath.split("÷").filter { it.isNotBlank() }
            cloudPhotoPath = if (parts.size > 1) parts.dropLast(1).joinToString("÷") else tgConfig.rootPrefix
            refreshCloudPhotosView()
        }
        override fun onRefreshPhotoCloud() = syncTelegramAndReload()
        override fun onSharePhotos(items: List<PhotoItem>) = sharePhotos(items)
        override fun onUploadPhotosToCloud(items: List<PhotoItem>) = uploadPhotosToTelegram(items)
        override fun onZipPhotos(items: List<PhotoItem>) = zipPhotos(items)
        override fun onDeletePhotos(items: List<PhotoItem>) = deletePhotos(items)
        override fun onOpenPhotoInPrint(item: PhotoItem) = openPhotoInPrint(item)
        override fun onOpenPhotoInGemini(item: PhotoItem) = openPhotoInGemini(item)
        override fun onOpenPhotoExternal(item: PhotoItem) = openPhotoExternal(item)
        override fun onFavoritePhotoBatch(items: List<PhotoItem>) = batchFavoritePhotos(items)
    }

    private fun currentFilteredItems(): List<FileNode> {
        val isGlobalSearch = searchActive && searchScope != SearchScope.FOLDER
        return if (isGlobalSearch) applyFilterAndSort(globalSearchResults, "", typeFilter, config.sortField, config.sortAscending)
        else applyFilterAndSort(rawItems, searchQuery, typeFilter, config.sortField, config.sortAscending)
    }

    private fun buildHubUiState(): HubUiState = HubUiState(
        config = config, tgConfig = tgConfig, activeTab = activeTab, currentLocation = currentLocation,
        items = currentFilteredItems(), breadcrumbs = buildBreadcrumbs(currentLocation),
        searchQuery = searchQuery, searchActive = searchActive, searchScope = searchScope,
        isSearchingGlobal = isSearchingGlobal, photoSearchQuery = photoSearchQuery, photoSearchActive = photoSearchActive,
        typeFilter = typeFilter, isBusy = isBusy, statusText = statusText, statusIsError = statusIsError,
        canGoBack = backStack.isNotEmpty(), multiSelectActive = multiSelectActive, selectedIds = selectedIds.toSet(),
        inspectorNode = inspectorNode, pinnedItems = pinnedItems.toList(), clipboard = clipboard,
        dirtyEdits = dirtyEdits.toList(), trashEntries = trashEntries.toList(), storageTotalFree = storageTotalFree
    )

    private fun buildPhotoHubUiState(): PhotoHubUiState = PhotoHubUiState(
        devicePhotos = devicePhotos.toList(), cloudPhotos = cloudPhotos.toList(), cloudPhotoPath = cloudPhotoPath,
        cloudPhotoFolders = cloudPhotoFolders.toList(), favoritePhotoKeys = favoritePhotoKeys.toSet(),
        hasMediaPermission = hasMediaPermission, hasMediaLocationPermission = hasMediaLocationPermission,
        isLoadingDevicePhotos = isLoadingDevicePhotos, isLoadingCloudPhotos = isLoadingCloudPhotos,
        isScanningGeo = isScanningGeo, geoScanProgress = geoScanProgress
    )

    private fun buildHubDialogsState(): HubDialogsState = HubDialogsState(
        actionSheetNode = actionSheetNode, showCreateSheet = showCreateSheet, showSettingsDialog = showSettingsDialog,
        showTelegramSetupDialog = showTelegramSetupDialog, showNewFolderDialog = showNewFolderDialog,
        renameTarget = renameTarget, deleteTargets = deleteTargets, conflictEdit = conflictEdit,
        incomingShareItems = incomingShareItems.toList(), showStatusDetailDialog = showStatusDetailDialog,
        showRecycleBin = showRecycleBin, showAnalyzer = showAnalyzer, analyzerReport = analyzerReport,
        isAnalyzing = isAnalyzing, showAppsSheet = showAppsSheet, installedApps = installedApps.toList(),
        isLoadingApps = isLoadingApps, batchRenameTargets = batchRenameTargets, propertiesTarget = propertiesTarget
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        secretStore = SecretStore(this)
        LocalRepository.ensureDefaultFolders()
        ensureAllFilesAccess()
        hasMediaPermission = checkMediaPermission()
        hasMediaLocationPermission = checkMediaLocationPermission()
        storageTotalFree = LocalRepository.storageSpace()
        currentLocation = LocationRef(StorageSource.LOCAL, LocalRepository.stagingDir.absolutePath)

        handleShareIntentIfAny(intent)

        setContent {
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
                if (uris.isNotEmpty()) importPickedUris(uris)
            }
            val mediaPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                hasMediaPermission = checkMediaPermission()
                hasMediaLocationPermission = checkMediaLocationPermission()
                if (hasMediaPermission) loadDevicePhotos()
            }
            val mediaLocationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                hasMediaLocationPermission = checkMediaLocationPermission()
                if (hasMediaPermission && devicePhotos.isNotEmpty()) scanPhotoGeoMetadata(forceRescan = true)
            }

            SideEffect {
                triggerImportPicker = { importLauncher.launch(arrayOf("*/*")) }
                triggerMediaPerm = {
                    val perms = when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                            Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.ACCESS_MEDIA_LOCATION
                        )
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.ACCESS_MEDIA_LOCATION
                        )
                        else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                    mediaPermLauncher.launch(perms)
                }
                triggerMediaLocationPerm = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) mediaLocationPermLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
                    else { hasMediaLocationPermission = true; scanPhotoGeoMetadata(forceRescan = true) }
                }
            }

            FinderTheme(accentStyle = config.accentStyle, themeMode = config.themeMode) {
                LaunchedEffect(Unit) {
                    config = secretStore.loadConfig()
                    tgConfig = secretStore.loadTelegramConfig()
                    cloudPhotoPath = tgConfig.rootPrefix.ifBlank { "drihsan" }
                    divEntries.clear()
                    divEntries.addAll(secretStore.loadDivIndexCache())
                    pinnedItems.clear()
                    pinnedItems.addAll(secretStore.loadPinnedItems(LocalRepository.defaultPins()))
                    pendingEdits.clear()
                    pendingEdits.addAll(secretStore.loadPendingEdits())
                    trashEntries.clear()
                    trashEntries.addAll(secretStore.loadTrash())
                    favoritePhotoKeys.clear()
                    favoritePhotoKeys.addAll(secretStore.loadFavoritePhotos())
                    refreshDirtyEdits()
                    storageTotalFree = LocalRepository.storageSpace()

                    loadLocation(currentLocation, pushHistory = false)
                    refreshCloudPhotosView()
                    if (hasMediaPermission) loadDevicePhotos()
                    if (tgConfig.isConfigured) syncTelegramAndReload(silent = true)
                }

                BackHandler(
                    enabled = drawerState.isOpen ||
                        (activeTab == MobileTab.PHOTOS && photoSearchActive) ||
                        (activeTab == MobileTab.FILES && searchActive) ||
                        multiSelectActive ||
                        (activeTab == MobileTab.FILES && backStack.isNotEmpty())
                ) {
                    when {
                        drawerState.isOpen -> scope.launch { drawerState.close() }
                        activeTab == MobileTab.PHOTOS && photoSearchActive -> { photoSearchActive = false; photoSearchQuery = "" }
                        activeTab == MobileTab.FILES && searchActive -> closeFileSearch()
                        multiSelectActive -> exitMultiSelect()
                        backStack.isNotEmpty() -> goBack()
                    }
                }

                MobileHubScreen(drawerState = drawerState, state = buildHubUiState(), photoState = buildPhotoHubUiState(), dialogs = buildHubDialogsState(), actions = hubActions)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntentIfAny(intent)
    }

    override fun onResume() {
        super.onResume()
        refreshDirtyEdits()
        hasMediaPermission = checkMediaPermission()
        hasMediaLocationPermission = checkMediaLocationPermission()
        storageTotalFree = LocalRepository.storageSpace()
    }

    private fun checkMediaPermission(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
    } else ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED

    private fun checkMediaLocationPermission(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
    } else true

    private fun isCurrentlyDark(): Boolean = when (config.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    private fun toggleLightDarkTheme() = updateConfig(config.copy(themeMode = if (isCurrentlyDark()) ThemeMode.LIGHT else ThemeMode.DARK))

    private fun activeSearchOrFolderItems(): List<FileNode> =
        if (searchActive && searchScope != SearchScope.FOLDER) globalSearchResults else rawItems

    private fun closeFileSearch() {
        searchJob?.cancel(); searchActive = false; searchQuery = ""; searchScope = SearchScope.FOLDER
        isSearchingGlobal = false; globalSearchResults = emptyList()
    }

    private fun startGlobalSearchFromHome() {
        activeTab = MobileTab.FILES; searchActive = true; searchScope = SearchScope.DEVICE
        globalSearchResults = emptyList(); inspectorNode = null
    }

    private fun changeSearchScope(nextScope: SearchScope) {
        searchScope = nextScope
        if (nextScope == SearchScope.FOLDER) { searchJob?.cancel(); isSearchingGlobal = false; globalSearchResults = emptyList() }
        else triggerGlobalSearch(searchQuery)
    }

    private fun triggerGlobalSearch(query: String) {
        searchJob?.cancel()
        val q = query.trim()
        if (q.isEmpty()) { isSearchingGlobal = false; globalSearchResults = emptyList(); return }
        val activeScope = searchScope
        searchJob = lifecycleScope.launch {
            delay(250L)
            isSearchingGlobal = true
            clearStatus()
            runCatching {
                when (activeScope) {
                    SearchScope.DEVICE -> withContext(Dispatchers.IO) { LocalRepository.searchFiles(q, showHidden = config.showHiddenFiles) }
                    SearchScope.TELEGRAM -> TelegramDivRepository.searchEntries(q, divEntries.toList())
                    SearchScope.FOLDER -> rawItems
                }
            }.onSuccess { results ->
                globalSearchResults = results
                if (results.isEmpty()) setStatus("No matches for \"$q\" in ${activeScope.label}.")
            }.onFailure { err ->
                setStatus(err.message ?: "Search error.", isError = true)
                globalSearchResults = emptyList()
            }
            isSearchingGlobal = false
        }
    }

    private fun ensureAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply { data = Uri.parse("package:$packageName") }
            runCatching { startActivity(intent) }.onFailure { runCatching { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) } }
        }
    }

    private fun setStatus(msg: String, isError: Boolean = false) { statusText = msg; statusIsError = isError }
    private fun clearStatus() { statusText = ""; statusIsError = false; showStatusDetailDialog = false }
    private fun updateConfig(updated: HubConfig) { config = updated; lifecycleScope.launch { secretStore.saveConfig(updated) } }

    private fun saveTelegramVault(updated: TelegramVaultConfig) {
        tgConfig = updated
        if (cloudPhotoPath.isBlank()) cloudPhotoPath = updated.rootPrefix.ifBlank { "drihsan" }
        lifecycleScope.launch {
            secretStore.saveTelegramConfig(updated)
            if (updated.isConfigured) syncTelegramAndReload()
            else setStatus("Saved Telegram ÷ prefix \"${updated.rootPrefix}\".")
        }
    }

    private fun syncTelegramAndReload(silent: Boolean = false) {
        if (!tgConfig.isConfigured) {
            if (!silent) setStatus("Configure Bot Token and Channel ID first.", isError = true)
            refreshCloudPhotosView()
            return
        }
        lifecycleScope.launch {
            isBusy = true
            isLoadingCloudPhotos = true
            if (!silent) clearStatus()
            runCatching { TelegramDivRepository.syncChannelUpdates(tgConfig, divEntries.toList()) }
                .onSuccess { merged ->
                    divEntries.clear()
                    divEntries.addAll(merged)
                    secretStore.saveDivIndexCache(merged)
                    refreshCloudPhotosView()
                    if (currentLocation.source == StorageSource.TELEGRAM_DIV) {
                        loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false)
                    }
                    if (!silent) setStatus("Synced ${merged.size} Telegram ÷ item(s).")
                }
                .onFailure { err ->
                    refreshCloudPhotosView()
                    if (!silent) setStatus(err.message ?: "Telegram sync failed.", isError = true)
                }
            isLoadingCloudPhotos = false
            isBusy = false
        }
    }

    private fun refreshCloudPhotosView() {
        val root = tgConfig.rootPrefix.ifBlank { "drihsan" }
        val activeDivPath = if (cloudPhotoPath.isBlank()) root else cloudPhotoPath
        val nodes = TelegramDivRepository.listFolderNodes(activeDivPath, divEntries.toList(), root)
        cloudPhotoFolders.clear()
        cloudPhotoFolders.addAll(nodes.filter { it.isDir })
        val imgs = nodes.filter { !it.isDir && it.isImage }.map { n ->
            PhotoItem(
                id = n.id, name = n.name, bucketName = "Telegram ÷",
                dateTakenMs = n.lastModifiedMs, sizeBytes = n.sizeBytes,
                mimeType = n.mimeType.ifBlank { "image/jpeg" },
                isVideo = false, isRemote = true, sourceNode = n
            )
        }
        cloudPhotos.clear()
        cloudPhotos.addAll(imgs)
    }

    private fun switchTab(tab: MobileTab) {
        exitMultiSelect()
        if (tab != MobileTab.FILES && searchActive) closeFileSearch()
        if (tab != MobileTab.PHOTOS && photoSearchActive) { photoSearchActive = false; photoSearchQuery = "" }
        activeTab = tab
        if (tab == MobileTab.PHOTOS) {
            if (hasMediaPermission && devicePhotos.isEmpty()) loadDevicePhotos(triggerGeoAfter = true)
            else if (hasMediaPermission && !didAutoGeoScan && devicePhotos.isNotEmpty()) scanPhotoGeoMetadata(forceRescan = false)
            refreshCloudPhotosView()
        }
    }

    private fun openCategory(cat: LibraryCategory) {
        activeTab = MobileTab.FILES; closeFileSearch(); inspectorNode = null; typeFilter = FileTypeFilter.ALL
        loadLocation(LocationRef(StorageSource.CATEGORY, "", cat), pushHistory = true)
    }

    private fun openTelegramRoot() {
        val root = tgConfig.rootPrefix.ifBlank { "drihsan" }
        navigateTo(LocationRef(StorageSource.TELEGRAM_DIV, root), pushHistory = true)
    }

    private fun navigateTo(target: LocationRef, pushHistory: Boolean) {
        exitMultiSelect()
        if (pushHistory && target.key != currentLocation.key && activeTab == MobileTab.FILES) backStack.add(currentLocation)
        activeTab = MobileTab.FILES; closeFileSearch(); inspectorNode = null; typeFilter = FileTypeFilter.ALL
        loadLocation(target, pushHistory = false)
    }

    private fun refreshCurrent() {
        if (currentLocation.source == StorageSource.TELEGRAM_DIV && tgConfig.isConfigured) syncTelegramAndReload()
        else loadLocation(currentLocation, pushHistory = false)
    }

    private fun loadLocation(target: LocationRef, pushHistory: Boolean, clearStatusFirst: Boolean = true) {
        if (pushHistory && target.key != currentLocation.key) backStack.add(currentLocation)
        lifecycleScope.launch {
            isBusy = true
            if (clearStatusFirst) clearStatus()
            runCatching {
                when (target.source) {
                    StorageSource.LOCAL -> withContext(Dispatchers.IO) { LocalRepository.list(target.path, showHidden = config.showHiddenFiles) }
                    StorageSource.CATEGORY -> withContext(Dispatchers.IO) { LocalRepository.scanCategory(target.category ?: LibraryCategory.RECENT) }
                    StorageSource.TELEGRAM_DIV -> TelegramDivRepository.listFolderNodes(target.path, divEntries.toList(), tgConfig.rootPrefix)
                }
            }.onSuccess { list ->
                currentLocation = target; rawItems = list; inspectorNode = null
            }.onFailure { err ->
                setStatus(err.message ?: "Failed to load folder.", isError = true)
                if (target.source == StorageSource.LOCAL) { currentLocation = target; rawItems = emptyList() }
            }
            isBusy = false
        }
    }

    private fun goBack() {
        if (backStack.isEmpty()) return
        val prev = backStack.removeAt(backStack.lastIndex)
        activeTab = MobileTab.FILES
        loadLocation(prev, pushHistory = false)
    }

    private fun toggleSelection(id: String) { if (id in selectedIds) selectedIds.remove(id) else selectedIds.add(id) }
    private fun exitMultiSelect() { multiSelectActive = false; selectedIds.clear() }
    private fun refreshDirtyEdits() { dirtyEdits.clear(); pendingEdits.filter { ActionRouter.hasLocalChanges(it) }.forEach { dirtyEdits.add(it) } }

    private fun openFileDirectly(node: FileNode) {
        if (node.isOfficeDoc || node.isPdf) openWithMobi(node) else openWithSystemChooser(node)
    }

    private fun materializeLocalCopy(node: FileNode, dest: File, onReady: (File) -> Unit) {
        if (node.source == StorageSource.LOCAL || node.source == StorageSource.CATEGORY) {
            onReady(File(node.path)); return
        }
        if (dest.exists() && dest.length() > 0L) {
            onReady(dest); return
        }
        lifecycleScope.launch {
            isBusy = true
            setStatus("Downloading ${node.name}…")
            runCatching { TelegramDivRepository.downloadFile(tgConfig, node.telegramFileId, dest) }
                .onSuccess { clearStatus(); onReady(it) }
                .onFailure { setStatus(it.message ?: "Download failed.", isError = true) }
            isBusy = false
        }
    }

    private fun openWithMobi(node: FileNode) {
        if (node.source == StorageSource.LOCAL || node.source == StorageSource.CATEGORY) {
            ActionRouter.openInMobiOffice(this, File(node.path)); return
        }
        val cache = ActionRouter.editCacheFile(this, node.rawDivPath.ifBlank { node.path })
        materializeLocalCopy(node, cache) { file ->
            lifecycleScope.launch {
                val edit = PendingEdit(
                    remoteDivPath = node.rawDivPath.ifBlank { node.path },
                    telegramMessageId = node.telegramMessageId,
                    localFilePath = file.absolutePath,
                    baselineModifiedMs = file.lastModified(),
                    baselineSize = file.length(),
                    remoteETag = node.eTag,
                    mimeType = node.mimeType.ifBlank { ActionRouter.mimeTypeFor(file) }
                )
                pendingEdits.removeAll { it.localFilePath == edit.localFilePath }
                pendingEdits.add(edit)
                secretStore.savePendingEdits(pendingEdits)
                ActionRouter.openInMobiOffice(this@MainActivity, file)
            }
        }
    }

    private fun openWithSystemChooser(node: FileNode) {
        if (node.source == StorageSource.LOCAL || node.source == StorageSource.CATEGORY) { ActionRouter.openWithChooser(this, File(node.path)); return }
        materializeLocalCopy(node, ActionRouter.shareCacheFile(this, node.name)) { ActionRouter.openWithChooser(this, it) }
    }

    private fun openWithGemini(node: FileNode, forceWeb: Boolean) {
        val dest = if (forceWeb) File(LocalRepository.stagingDir, node.name) else ActionRouter.shareCacheFile(this, node.name)
        materializeLocalCopy(node, dest) { file ->
            if (!forceWeb && ActionRouter.sendToGeminiApp(this, file)) setStatus("Sent ${file.name} to Gemini.")
            else {
                if (file.parentFile?.absolutePath != LocalRepository.stagingDir.absolutePath) runCatching { LocalRepository.copyInto(file, LocalRepository.stagingDir) }
                setStatus("Staged in Staging/${file.name} — attach in Gemini Web.")
                ActionRouter.openInBrowser(this, ActionRouter.GEMINI_WEB_URL)
            }
        }
    }

    private fun openWithPrintTool(node: FileNode?, forceHosted: Boolean) {
        if (node == null || node.isDir) {
            if (forceHosted && config.printPortalUrl.isNotBlank()) ActionRouter.openInBrowser(this, config.printPortalUrl)
            else ActionRouter.openPrintToolEmbedded(this, null, config.printPortalUrl, isCurrentlyDark())
            return
        }
        val targetDir = if (LocalRepository.printQueueDir.exists() && LocalRepository.printQueueDir.canWrite()) LocalRepository.printQueueDir else File(cacheDir, "printing").apply { mkdirs() }
        materializeLocalCopy(node, File(targetDir, node.name)) { file ->
            if (forceHosted && config.printPortalUrl.isNotBlank()) {
                if (file.parentFile?.absolutePath != LocalRepository.printQueueDir.absolutePath) runCatching { LocalRepository.copyInto(file, LocalRepository.printQueueDir) }
                ActionRouter.openInBrowser(this, config.printPortalUrl)
            } else ActionRouter.openPrintToolEmbedded(this, file, config.printPortalUrl, isCurrentlyDark())
        }
    }

    private fun sendToLocalStaging(node: FileNode) {
        materializeLocalCopy(node, File(LocalRepository.stagingDir, node.name)) { setStatus("Saved to Staging/${node.name}") }
    }

    private fun uploadNodeToTelegram(node: FileNode) {
        if (!tgConfig.isConfigured) { setStatus("Configure Telegram Bot Token & Channel ID first.", isError = true); showTelegramSetupDialog = true; return }
        val targetFolder = if (currentLocation.source == StorageSource.TELEGRAM_DIV) currentLocation.path else config.defaultUploadFolderPath
        lifecycleScope.launch {
            isBusy = true
            setStatus("Uploading ${node.name} to $targetFolder…")
            runCatching {
                val uploaded = TelegramDivRepository.uploadFile(tgConfig, File(node.path), targetFolder, node.name)
                divEntries.removeAll { it.messageId == uploaded.messageId }
                divEntries.add(0, uploaded)
                secretStore.saveDivIndexCache(divEntries.toList())
                refreshCloudPhotosView()
            }.onSuccess { setStatus("Uploaded to Telegram ÷ ($targetFolder).") }
                .onFailure { setStatus(it.message ?: "Upload failed.", isError = true) }
            isBusy = false
        }
    }

    private fun batchTransferShortcut(nodes: List<FileNode>) {
        lifecycleScope.launch {
            isBusy = true
            var ok = 0
            val targetFolder = if (currentLocation.source == StorageSource.TELEGRAM_DIV) currentLocation.path else config.defaultUploadFolderPath
            for (n in nodes) {
                val res = runCatching {
                    if (n.source == StorageSource.TELEGRAM_DIV) TelegramDivRepository.downloadFile(tgConfig, n.telegramFileId, File(LocalRepository.stagingDir, n.name))
                    else {
                        val uploaded = TelegramDivRepository.uploadFile(tgConfig, File(n.path), targetFolder, n.name)
                        divEntries.removeAll { it.messageId == uploaded.messageId }
                        divEntries.add(0, uploaded)
                    }
                }
                if (res.isSuccess) ok++
            }
            secretStore.saveDivIndexCache(divEntries.toList())
            refreshCloudPhotosView()
            setStatus(if (nodes.first().source == StorageSource.TELEGRAM_DIV) "Saved $ok/${nodes.size} to Staging." else "Uploaded $ok/${nodes.size} to Telegram ÷.", isError = ok < nodes.size)
            exitMultiSelect()
            isBusy = false
        }
    }

    private fun compressNodesToZip(nodes: List<FileNode>) {
        val localFiles = nodes.filter { it.source != StorageSource.TELEGRAM_DIV }.map { File(it.path) }
        if (localFiles.isEmpty()) { setStatus("Download Telegram items to Staging before compressing."); return }
        val parentDir = localFiles.first().parentFile ?: LocalRepository.downloadsDir
        val zipName = if (localFiles.size == 1) "${localFiles.first().nameWithoutExtension}.zip" else "archive_${System.currentTimeMillis() / 1000}.zip"
        val destZip = File(parentDir, zipName)
        lifecycleScope.launch {
            isBusy = true
            setStatus("Compressing to $zipName…")
            runCatching { withContext(Dispatchers.IO) { LocalRepository.compressToZip(localFiles, destZip) } }
                .onSuccess { setStatus("Created $zipName"); exitMultiSelect(); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false) }
                .onFailure { setStatus("ZIP failed: ${it.message}", isError = true) }
            isBusy = false
        }
    }

    private fun extractZipNode(node: FileNode) {
        if (node.source == StorageSource.TELEGRAM_DIV) return
        val zipFile = File(node.path)
        val outDir = File(zipFile.parentFile, zipFile.nameWithoutExtension)
        lifecycleScope.launch {
            isBusy = true
            setStatus("Extracting ${node.name}…")
            runCatching { withContext(Dispatchers.IO) { LocalRepository.extractZip(zipFile, outDir) } }
                .onSuccess { count -> setStatus("Extracted $count files to ${outDir.name}/"); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false) }
                .onFailure { setStatus("Extract failed: ${it.message}", isError = true) }
            isBusy = false
        }
    }

    private fun applyBatchRename(prefix: String, suffix: String, findText: String, replaceText: String, addNumber: Boolean) {
        val targets = batchRenameTargets; batchRenameTargets = emptyList()
        lifecycleScope.launch {
            val count = withContext(Dispatchers.IO) { LocalRepository.batchRename(targets, prefix, suffix, findText, replaceText, addNumber) }
            setStatus("Renamed $count item(s)."); exitMultiSelect(); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false)
        }
    }

    private fun createFolder(name: String) {
        if (currentLocation.source == StorageSource.CATEGORY) return
        val clean = TelegramDivRepository.sanitizeSegment(name)
        if (clean.isBlank()) return
        if (currentLocation.source == StorageSource.TELEGRAM_DIV) {
            val nextDiv = "${TelegramDivRepository.normalizeDivPath(currentLocation.path, tgConfig.rootPrefix)}÷$clean"
            setStatus("Virtual ÷ folder ready: $nextDiv")
            navigateTo(LocationRef(StorageSource.TELEGRAM_DIV, nextDiv), pushHistory = true)
            return
        }
        lifecycleScope.launch {
            isBusy = true
            runCatching { withContext(Dispatchers.IO) { LocalRepository.createFolder(currentLocation.path, clean) } }
                .onSuccess { setStatus("Created \"$clean\""); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false) }
                .onFailure { setStatus(it.message ?: "Create folder failed.", isError = true) }
            isBusy = false
        }
    }

    private fun renameNode(node: FileNode, newName: String) {
        val clean = TelegramDivRepository.sanitizeSegment(newName)
        if (clean.isBlank() || clean == node.name) return
        if (node.source == StorageSource.TELEGRAM_DIV) {
            if (node.isDir) { setStatus("Rename files directly or move items to a new ÷ folder."); return }
            val parentDiv = node.rawDivPath.substringBeforeLast('÷', tgConfig.rootPrefix)
            val newCap = TelegramDivRepository.buildDivCaption(parentDiv, clean, tgConfig.rootPrefix)
            lifecycleScope.launch {
                isBusy = true
                runCatching {
                    TelegramDivRepository.editCaption(tgConfig, node.telegramMessageId, newCap)
                    val idx = divEntries.indexOfFirst { it.messageId == node.telegramMessageId }
                    if (idx >= 0) {
                        divEntries[idx] = divEntries[idx].copy(rawDivPath = newCap, fileName = clean)
                        secretStore.saveDivIndexCache(divEntries.toList())
                    }
                }.onSuccess { setStatus("Updated ÷ caption to \"$newCap\""); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false) }
                    .onFailure { setStatus(it.message ?: "Caption update failed.", isError = true) }
                isBusy = false
            }
            return
        }
        lifecycleScope.launch {
            isBusy = true
            runCatching { withContext(Dispatchers.IO) { LocalRepository.rename(node.path, clean) } }
                .onSuccess { setStatus("Renamed to \"$clean\""); loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false) }
                .onFailure { setStatus(it.message ?: "Rename failed.", isError = true) }
            isBusy = false
        }
    }

    private fun deleteNodes(nodes: List<FileNode>) {
        lifecycleScope.launch {
            isBusy = true
            var ok = 0; var lastErr = ""
            val newTrash = mutableListOf<TrashEntry>()
            for (node in nodes) {
                val res = runCatching {
                    when (node.source) {
                        StorageSource.LOCAL, StorageSource.CATEGORY -> withContext(Dispatchers.IO) {
                            if (config.useRecycleBin) newTrash.add(LocalRepository.moveToRecycleBin(node.path))
                            else LocalRepository.deleteRecursively(node.path)
                        }
                        StorageSource.TELEGRAM_DIV -> {
                            if (node.telegramMessageId > 0L) TelegramDivRepository.deleteMessage(tgConfig, node.telegramMessageId)
                            divEntries.removeAll { it.messageId == node.telegramMessageId || it.rawDivPath.startsWith(node.path + "÷") }
                        }
                    }
                }
                if (res.isSuccess) ok++ else lastErr = res.exceptionOrNull()?.message.orEmpty()
            }
            secretStore.saveDivIndexCache(divEntries.toList())
            if (newTrash.isNotEmpty()) { trashEntries.addAll(0, newTrash); secretStore.saveTrash(trashEntries) }
            val deletedIds = nodes.map { it.id }.toSet()
            if (inspectorNode?.id in deletedIds) inspectorNode = null
            if (searchActive && searchScope != SearchScope.FOLDER) globalSearchResults = globalSearchResults.filterNot { it.id in deletedIds }
            exitMultiSelect(); storageTotalFree = LocalRepository.storageSpace(); refreshCloudPhotosView()
            setStatus(if (ok == nodes.size) if (newTrash.isNotEmpty()) "Moved $ok item(s) to Recycle Bin." else "Deleted $ok item(s)." else "Processed $ok/${nodes.size}. $lastErr", isError = ok < nodes.size)
            loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false)
            isBusy = false
        }
    }

    private fun restoreTrashEntry(entry: TrashEntry) {
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { LocalRepository.restoreFromRecycleBin(entry) } }
                .onSuccess { restored ->
                    trashEntries.removeAll { it.trashId == entry.trashId }; secretStore.saveTrash(trashEntries)
                    ActionRouter.triggerMediaScan(this@MainActivity, listOf(restored.absolutePath))
                    setStatus("Restored ${restored.name}")
                    if (currentLocation.source == StorageSource.LOCAL) loadLocation(currentLocation, pushHistory = false)
                }.onFailure { setStatus("Restore failed: ${it.message}", isError = true) }
        }
    }

    private fun deleteTrashForever(entry: TrashEntry) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { LocalRepository.deleteTrashItem(entry) }
            trashEntries.removeAll { it.trashId == entry.trashId }; secretStore.saveTrash(trashEntries); storageTotalFree = LocalRepository.storageSpace()
        }
    }

    private fun emptyRecycleBin() {
        val copy = trashEntries.toList()
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { copy.forEach { LocalRepository.deleteTrashItem(it) } }
            trashEntries.clear(); secretStore.saveTrash(trashEntries); storageTotalFree = LocalRepository.storageSpace(); setStatus("Recycle Bin emptied.")
        }
    }

    private fun runStorageAnalyzer() {
        lifecycleScope.launch { isAnalyzing = true; analyzerReport = withContext(Dispatchers.IO) { LocalRepository.analyzeStorage() }; isAnalyzing = false }
    }

    private fun loadInstalledApps() {
        lifecycleScope.launch { isLoadingApps = true; val list = withContext(Dispatchers.IO) { LocalRepository.loadInstalledApps(this@MainActivity) }; installedApps.clear(); installedApps.addAll(list); isLoadingApps = false }
    }

    private fun backupApk(app: InstalledAppInfo) {
        lifecycleScope.launch {
            runCatching { withContext(Dispatchers.IO) { LocalRepository.backupAppApk(app) } }
                .onSuccess { setStatus("Backed up to Downloads/App-Backups/${it.name}") }
                .onFailure { setStatus("Backup failed: ${it.message}", isError = true) }
        }
    }

    private fun pasteClipboardHere() {
        val clip = clipboard ?: return
        if (currentLocation.source == StorageSource.CATEGORY) { setStatus("Open a local or Telegram ÷ folder first."); return }
        lifecycleScope.launch {
            isBusy = true
            var errors = 0; var lastErr = ""
            for (src in clip.items) {
                val res = runCatching { transferItem(src, currentLocation, isMove = clip.op == ClipboardOp.CUT) }
                if (res.isFailure) { errors++; lastErr = res.exceptionOrNull()?.message.orEmpty() }
            }
            if (clip.op == ClipboardOp.CUT && errors == 0) clipboard = null
            secretStore.saveDivIndexCache(divEntries.toList()); refreshCloudPhotosView()
            setStatus(if (errors == 0) "Transfer complete." else "Transfer issue: $lastErr", isError = errors > 0)
            loadLocation(currentLocation, pushHistory = false, clearStatusFirst = false)
            isBusy = false
        }
    }

    private suspend fun transferItem(src: FileNode, dstLoc: LocationRef, isMove: Boolean) {
        val srcLocal = src.source == StorageSource.LOCAL || src.source == StorageSource.CATEGORY
        val dstLocal = dstLoc.source == StorageSource.LOCAL
        when {
            srcLocal && dstLocal -> withContext(Dispatchers.IO) {
                val dst = LocalRepository.copyInto(File(src.path), File(dstLoc.path))
                if (isMove && dst.absolutePath != src.path) LocalRepository.deleteRecursively(src.path)
            }
            srcLocal && !dstLocal -> {
                val uploaded = TelegramDivRepository.uploadFile(tgConfig, File(src.path), dstLoc.path, src.name)
                divEntries.removeAll { it.messageId == uploaded.messageId }
                divEntries.add(0, uploaded)
                if (isMove) withContext(Dispatchers.IO) { LocalRepository.deleteRecursively(src.path) }
            }
            !srcLocal && dstLocal -> {
                TelegramDivRepository.downloadFile(tgConfig, src.telegramFileId, File(dstLoc.path, src.name))
                if (isMove && src.telegramMessageId > 0L) {
                    TelegramDivRepository.deleteMessage(tgConfig, src.telegramMessageId)
                    divEntries.removeAll { it.messageId == src.telegramMessageId }
                }
            }
            else -> {
                if (isMove && !src.isDir && src.telegramMessageId > 0L) {
                    val newCap = TelegramDivRepository.buildDivCaption(dstLoc.path, src.name, tgConfig.rootPrefix)
                    TelegramDivRepository.editCaption(tgConfig, src.telegramMessageId, newCap)
                    val idx = divEntries.indexOfFirst { it.messageId == src.telegramMessageId }
                    if (idx >= 0) divEntries[idx] = divEntries[idx].copy(rawDivPath = newCap, folderDivPath = TelegramDivRepository.normalizeDivPath(dstLoc.path, tgConfig.rootPrefix))
                } else {
                    val temp = ActionRouter.shareCacheFile(this, src.name)
                    TelegramDivRepository.downloadFile(tgConfig, src.telegramFileId, temp)
                    val uploaded = TelegramDivRepository.uploadFile(tgConfig, temp, dstLoc.path, src.name)
                    temp.delete()
                    divEntries.removeAll { it.messageId == uploaded.messageId }
                    divEntries.add(0, uploaded)
                }
            }
        }
    }

    private fun pushPendingEdit(edit: PendingEdit, force: Boolean) {
        lifecycleScope.launch {
            isBusy = true
            setStatus("Uploading updated ${edit.displayName}…")
            val folderDiv = edit.remoteDivPath.substringBeforeLast('÷', tgConfig.rootPrefix)
            runCatching {
                val uploaded = TelegramDivRepository.uploadFile(tgConfig, File(edit.localFilePath), folderDiv, edit.displayName)
                divEntries.removeAll { it.messageId == uploaded.messageId }
                divEntries.add(0, uploaded)
                secretStore.saveDivIndexCache(divEntries.toList())
            }.onSuccess { dismissPendingEdit(edit); setStatus("Synced ${edit.displayName} to Telegram ÷.") }
                .onFailure { setStatus(it.message ?: "Sync failed.", isError = true) }
            isBusy = false
        }
    }

    private fun dismissPendingEdit(edit: PendingEdit) {
        dirtyEdits.removeAll { it.localFilePath == edit.localFilePath }
        pendingEdits.removeAll { it.localFilePath == edit.localFilePath }
        runCatching { File(edit.localFilePath).delete() }
        lifecycleScope.launch { secretStore.savePendingEdits(pendingEdits) }
    }

    private fun shareNode(node: FileNode) {
        materializeLocalCopy(node, ActionRouter.shareCacheFile(this, node.name)) { ActionRouter.shareFile(this, it) }
    }

    private fun shareMultipleNodes(nodes: List<FileNode>) {
        lifecycleScope.launch {
            isBusy = true
            val list = mutableListOf<File>()
            nodes.forEach { n ->
                if (n.source == StorageSource.LOCAL || n.source == StorageSource.CATEGORY) list.add(File(n.path))
                else runCatching { TelegramDivRepository.downloadFile(tgConfig, n.telegramFileId, ActionRouter.shareCacheFile(this@MainActivity, n.name)) }.onSuccess { list.add(it) }
            }
            isBusy = false
            if (list.isNotEmpty()) ActionRouter.shareMultipleFiles(this@MainActivity, list)
        }
    }

    private fun importPickedUris(uris: List<Uri>) {
        if (currentLocation.source == StorageSource.CATEGORY) { setStatus("Open a local or Telegram ÷ folder first."); return }
        val target = currentLocation
        lifecycleScope.launch {
            isBusy = true
            var ok = 0
            for (uri in uris) {
                val res = runCatching {
                    val temp = withContext(Dispatchers.IO) {
                        val dir = if (target.source == StorageSource.LOCAL) File(target.path) else ActionRouter.incomingCacheDir(this@MainActivity)
                        LocalRepository.copyUriToFile(contentResolver, uri, dir)
                    }
                    if (target.source == StorageSource.TELEGRAM_DIV) {
                        val uploaded = TelegramDivRepository.uploadFile(tgConfig, temp, target.path, temp.name)
                        divEntries.removeAll { it.messageId == uploaded.messageId }
                        divEntries.add(0, uploaded)
                        temp.delete()
                    }
                }
                if (res.isSuccess) ok++
            }
            secretStore.saveDivIndexCache(divEntries.toList()); refreshCloudPhotosView()
            setStatus("Added $ok/${uris.size} file(s).", isError = ok < uris.size)
            loadLocation(target, pushHistory = false, clearStatusFirst = false)
            isBusy = false
        }
    }

    private fun handleShareIntentIfAny(intent: Intent?) {
        val act = intent?.action ?: return
        if (act != Intent.ACTION_SEND && act != Intent.ACTION_SEND_MULTIPLE) return
        val uris = mutableListOf<Uri>()
        if (act == Intent.ACTION_SEND) {
            val single: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
            if (single != null) uris.add(single)
        } else {
            val multi: ArrayList<Uri>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
            if (multi != null) uris.addAll(multi)
        }
        if (uris.isEmpty()) return
        lifecycleScope.launch {
            val dir = ActionRouter.incomingCacheDir(this@MainActivity)
            val collected = withContext(Dispatchers.IO) {
                uris.mapNotNull { u ->
                    runCatching {
                        val name = LocalRepository.resolveDisplayName(contentResolver, u)
                        val f = LocalRepository.copyUriToFile(contentResolver, u, dir, name)
                        IncomingShareItem(f.name, contentResolver.getType(u) ?: ActionRouter.mimeTypeFor(f), f)
                    }.getOrNull()
                }
            }
            if (collected.isNotEmpty()) { incomingShareItems.clear(); incomingShareItems.addAll(collected) }
        }
    }

    private fun saveIncomingToTelegram(targetDivPath: String) {
        val itemsToSave = incomingShareItems.toList(); incomingShareItems.clear()
        if (!tgConfig.isConfigured) { setStatus("Configure Telegram Bot Token & Channel ID first.", isError = true); showTelegramSetupDialog = true; return }
        lifecycleScope.launch {
            isBusy = true
            var ok = 0
            itemsToSave.forEach { shareItem ->
                runCatching {
                    val uploaded = TelegramDivRepository.uploadFile(tgConfig, shareItem.localFile, targetDivPath, shareItem.displayName)
                    divEntries.removeAll { it.messageId == uploaded.messageId }
                    divEntries.add(0, uploaded)
                    ok++
                }
                runCatching { shareItem.localFile.delete() }
            }
            secretStore.saveDivIndexCache(divEntries.toList()); refreshCloudPhotosView()
            setStatus("Uploaded $ok/${itemsToSave.size} to Telegram ÷.", isError = ok < itemsToSave.size)
            isBusy = false
        }
    }

    private fun saveIncomingToLocal(subfolder: String) {
        val dir = if (subfolder == "Print-Queue") LocalRepository.printQueueDir else LocalRepository.stagingDir
        val itemsToSave = incomingShareItems.toList(); incomingShareItems.clear()
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                itemsToSave.forEach { runCatching { LocalRepository.copyInto(it.localFile, dir, it.displayName) }; runCatching { it.localFile.delete() } }
            }
            setStatus("Saved ${itemsToSave.size} file(s) to Downloads/$subfolder.")
            navigateTo(LocationRef(StorageSource.LOCAL, dir.absolutePath), pushHistory = false)
        }
    }

    private fun openIncomingInPrintTool() {
        val first = incomingShareItems.firstOrNull() ?: return
        val dest = runCatching { LocalRepository.copyInto(first.localFile, LocalRepository.printQueueDir, first.displayName) }.getOrDefault(first.localFile)
        incomingShareItems.clear()
        ActionRouter.openPrintToolEmbedded(this, dest, config.printPortalUrl, isCurrentlyDark())
    }

    private fun loadDevicePhotos(triggerGeoAfter: Boolean = true) {
        lifecycleScope.launch {
            isLoadingDevicePhotos = true
            val media = withContext(Dispatchers.IO) { MediaStoreRepository.loadDeviceMedia(this@MainActivity) }
            devicePhotos.clear(); devicePhotos.addAll(media); isLoadingDevicePhotos = false
            if (triggerGeoAfter && media.isNotEmpty() && !didAutoGeoScan) scanPhotoGeoMetadata(forceRescan = false)
        }
    }

    private fun scanPhotoGeoMetadata(forceRescan: Boolean) {
        if (!hasMediaPermission) return
        val snapshot = devicePhotos.toList()
        if (snapshot.isEmpty()) return
        didAutoGeoScan = true; geoScanJob?.cancel()
        geoScanJob = lifecycleScope.launch {
            isScanningGeo = true; geoScanProgress = if (forceRescan) "Rescanning EXIF GPS & dates…" else "Reading photo GPS & dates…"
            val enriched = withContext(Dispatchers.IO) {
                MediaStoreRepository.scanPhotoMetadata(this@MainActivity, snapshot, forceRescan) { scanned, total, withGps ->
                    runOnUiThread { geoScanProgress = "Scanning $scanned/$total · $withGps geotagged" }
                }
            }
            devicePhotos.clear(); devicePhotos.addAll(enriched); isScanningGeo = false; geoScanProgress = ""
        }
    }

    private fun togglePhotoFavorite(item: PhotoItem) {
        val k = item.favoriteKey
        if (k in favoritePhotoKeys) favoritePhotoKeys.remove(k) else favoritePhotoKeys.add(k)
        lifecycleScope.launch { secretStore.saveFavoritePhotos(favoritePhotoKeys.toSet()) }
    }

    private fun batchFavoritePhotos(items: List<PhotoItem>) {
        items.forEach { if (it.favoriteKey !in favoritePhotoKeys) favoritePhotoKeys.add(it.favoriteKey) }
        lifecycleScope.launch { secretStore.saveFavoritePhotos(favoritePhotoKeys.toSet()) }
        setStatus("Starred ${items.size} photo(s).")
    }

    private fun materializePhotoFile(item: PhotoItem, dest: File, onReady: (File) -> Unit) {
        if (!item.isRemote && item.localPath.isNotBlank() && File(item.localPath).exists()) { onReady(File(item.localPath)); return }
        if (!item.isRemote && item.contentUri != null) {
            lifecycleScope.launch {
                val f = withContext(Dispatchers.IO) {
                    runCatching { LocalRepository.copyUriToFile(contentResolver, item.contentUri, dest.parentFile ?: cacheDir, item.name) }
                        .getOrElse { LocalRepository.copyUriToFile(contentResolver, item.contentUri, ActionRouter.cloudPhotoCacheDir(this@MainActivity), item.name) }
                }
                onReady(f)
            }
            return
        }
        val n = item.sourceNode ?: return
        materializeLocalCopy(n, dest, onReady)
    }

    private fun sharePhotos(items: List<PhotoItem>) {
        lifecycleScope.launch {
            isBusy = true
            val files = mutableListOf<File>()
            items.forEach { p ->
                when {
                    !p.isRemote && p.localPath.isNotBlank() && File(p.localPath).exists() -> files.add(File(p.localPath))
                    !p.isRemote && p.contentUri != null -> runCatching {
                        withContext(Dispatchers.IO) { LocalRepository.copyUriToFile(contentResolver, p.contentUri, ActionRouter.shareCacheFile(this@MainActivity, p.name).parentFile!!, p.name) }
                    }.onSuccess { files.add(it) }
                    p.sourceNode != null -> runCatching { TelegramDivRepository.downloadFile(tgConfig, p.sourceNode.telegramFileId, ActionRouter.shareCacheFile(this@MainActivity, p.name)) }.onSuccess { files.add(it) }
                }
            }
            isBusy = false
            if (files.isNotEmpty()) ActionRouter.shareMultipleFiles(this@MainActivity, files, "Share photos")
        }
    }

    private fun uploadPhotosToTelegram(items: List<PhotoItem>) {
        if (!tgConfig.isConfigured) { setStatus("Configure Telegram Bot Token & Channel ID first.", isError = true); showTelegramSetupDialog = true; return }
        lifecycleScope.launch {
            isBusy = true; var ok = 0
            items.forEach { p ->
                val f = when {
                    p.localPath.isNotBlank() && File(p.localPath).exists() -> File(p.localPath)
                    p.contentUri != null -> runCatching { withContext(Dispatchers.IO) { LocalRepository.copyUriToFile(contentResolver, p.contentUri, ActionRouter.cloudPhotoCacheDir(this@MainActivity), p.name) } }.getOrNull()
                    else -> null
                }
                if (f != null && runCatching {
                        val up = TelegramDivRepository.uploadFile(tgConfig, f, config.defaultUploadFolderPath, p.name)
                        divEntries.removeAll { it.messageId == up.messageId }
                        divEntries.add(0, up)
                    }.isSuccess) ok++
            }
            secretStore.saveDivIndexCache(divEntries.toList()); refreshCloudPhotosView()
            setStatus("Backed up $ok/${items.size} photo(s) to Telegram ÷.", isError = ok < items.size)
            isBusy = false
        }
    }

    private fun zipPhotos(items: List<PhotoItem>) {
        val localFiles = items.filter { !it.isRemote && it.localPath.isNotBlank() }.map { File(it.localPath) }
        if (localFiles.isEmpty()) return
        val destZip = File(LocalRepository.downloadsDir, "photos_${System.currentTimeMillis() / 1000}.zip")
        lifecycleScope.launch {
            isBusy = true
            runCatching { withContext(Dispatchers.IO) { LocalRepository.compressToZip(localFiles, destZip) } }
                .onSuccess { setStatus("Saved ${destZip.name} in Downloads.") }
                .onFailure { setStatus("ZIP failed: ${it.message}", isError = true) }
            isBusy = false
        }
    }

    private fun deletePhotos(items: List<PhotoItem>) {
        lifecycleScope.launch {
            isBusy = true; var ok = 0; var lastErr = ""
            val newTrash = mutableListOf<TrashEntry>(); val removedLocalPaths = mutableListOf<String>()
            items.forEach { p ->
                val res = runCatching {
                    if (p.isRemote && p.sourceNode != null) {
                        if (p.sourceNode.telegramMessageId > 0L) TelegramDivRepository.deleteMessage(tgConfig, p.sourceNode.telegramMessageId)
                        divEntries.removeAll { it.messageId == p.sourceNode.telegramMessageId }
                    } else if (p.localPath.isNotBlank()) {
                        withContext(Dispatchers.IO) { if (config.useRecycleBin) newTrash.add(LocalRepository.moveToRecycleBin(p.localPath)) else LocalRepository.deleteRecursively(p.localPath) }
                        removedLocalPaths.add(p.localPath)
                    } else if (p.contentUri != null) contentResolver.delete(p.contentUri, null, null)
                }
                if (res.isSuccess) ok++ else lastErr = res.exceptionOrNull()?.message.orEmpty()
            }
            secretStore.saveDivIndexCache(divEntries.toList())
            if (newTrash.isNotEmpty()) { trashEntries.addAll(0, newTrash); secretStore.saveTrash(trashEntries) }
            if (removedLocalPaths.isNotEmpty()) ActionRouter.triggerMediaScan(this@MainActivity, removedLocalPaths)
            setStatus(if (ok == items.size || lastErr.isBlank()) "Removed $ok/${items.size} photo(s)." else lastErr, isError = ok < items.size)
            loadDevicePhotos(); refreshCloudPhotosView(); isBusy = false
        }
    }

    private fun openPhotoInPrint(item: PhotoItem) {
        val targetDir = if (LocalRepository.printQueueDir.exists() && LocalRepository.printQueueDir.canWrite()) LocalRepository.printQueueDir else File(cacheDir, "printing").apply { mkdirs() }
        materializePhotoFile(item, File(targetDir, item.name)) { ActionRouter.openPrintToolEmbedded(this, it, config.printPortalUrl, isCurrentlyDark()) }
    }

    private fun openPhotoInGemini(item: PhotoItem) {
        materializePhotoFile(item, ActionRouter.shareCacheFile(this, item.name)) { file ->
            if (!ActionRouter.sendToGeminiApp(this, file)) {
                runCatching { LocalRepository.copyInto(file, LocalRepository.stagingDir) }
                ActionRouter.openInBrowser(this, ActionRouter.GEMINI_WEB_URL)
            }
        }
    }

    private fun openPhotoExternal(item: PhotoItem) {
        if (!item.isRemote && item.contentUri != null) { ActionRouter.openContentUriWithChooser(this, item.contentUri, item.mimeType); return }
        materializePhotoFile(item, ActionRouter.shareCacheFile(this, item.name)) { ActionRouter.openWithChooser(this, it) }
    }

    private fun togglePinForNode(node: FileNode) {
        val existing = pinnedItems.firstOrNull { it.source == node.source && it.path.trim('÷', '/') == node.path.trim('÷', '/') }
        if (existing != null) { unpin(existing); return }
        pinnedItems.add(PinnedItem(id = "${node.source.name}|${node.path}", label = node.name, source = if (node.source == StorageSource.CATEGORY) StorageSource.LOCAL else node.source, path = node.path, isDir = node.isDir))
        lifecycleScope.launch { secretStore.savePinnedItems(pinnedItems) }
        setStatus("Pinned \"${node.name}\"")
    }

    private fun pinCurrentLocation() {
        if (currentLocation.source == StorageSource.CATEGORY) return
        val existing = pinnedItems.firstOrNull { it.source == currentLocation.source && it.path.trim('÷', '/') == currentLocation.path.trim('÷', '/') }
        if (existing != null) { unpin(existing); return }
        val label = currentLocation.displayTitle(LocalRepository.downloadsDir.absolutePath, tgConfig.rootPrefix)
        pinnedItems.add(PinnedItem(id = currentLocation.key, label = label, source = currentLocation.source, path = currentLocation.path, isDir = true))
        lifecycleScope.launch { secretStore.savePinnedItems(pinnedItems) }
        setStatus("Pinned \"$label\"")
    }

    private fun unpin(pin: PinnedItem) { pinnedItems.removeAll { it.id == pin.id }; lifecycleScope.launch { secretStore.savePinnedItems(pinnedItems) }; setStatus("Unpinned \"${pin.label}\"") }
    private fun movePin(pin: PinnedItem, delta: Int) {
        val idx = pinnedItems.indexOfFirst { it.id == pin.id }; val target = idx + delta
        if (idx < 0 || target !in pinnedItems.indices) return
        val item = pinnedItems.removeAt(idx); pinnedItems.add(target, item)
        lifecycleScope.launch { secretStore.savePinnedItems(pinnedItems) }
    }

    private fun buildBreadcrumbs(loc: LocationRef): List<BreadcrumbSegment> {
        val list = mutableListOf<BreadcrumbSegment>()
        when (loc.source) {
            StorageSource.CATEGORY -> list += BreadcrumbSegment(loc.category?.label ?: "Library", loc)
            StorageSource.LOCAL -> {
                val root = LocalRepository.internalRoot.absolutePath.trimEnd('/')
                val current = loc.path.trimEnd('/')
                list += BreadcrumbSegment("Internal", LocationRef(StorageSource.LOCAL, root))
                if (current.startsWith(root) && current != root) {
                    var running = root
                    current.removePrefix(root).split('/').filter { it.isNotBlank() }.forEach { part ->
                        running = "$running/$part"
                        list += BreadcrumbSegment(part, LocationRef(StorageSource.LOCAL, running))
                    }
                }
            }
            StorageSource.TELEGRAM_DIV -> {
                val parts = loc.path.split("÷").map { it.trim() }.filter { it.isNotBlank() }
                if (parts.isEmpty()) {
                    list += BreadcrumbSegment(tgConfig.rootPrefix.ifBlank { "drihsan" }, LocationRef(StorageSource.TELEGRAM_DIV, tgConfig.rootPrefix.ifBlank { "drihsan" }))
                } else {
                    var running = ""
                    parts.forEach { part ->
                        running = if (running.isBlank()) part else "$running÷$part"
                        list += BreadcrumbSegment(part, LocationRef(StorageSource.TELEGRAM_DIV, running))
                    }
                }
            }
        }
        return list
    }

    private fun applyFilterAndSort(list: List<FileNode>, query: String, filter: FileTypeFilter, field: SortField, asc: Boolean): List<FileNode> {
        val byType = when (filter) {
            FileTypeFilter.ALL -> list
            FileTypeFilter.DOCS -> list.filter { it.isDir || it.isOfficeDoc || it.isPdf || it.extension in setOf("txt", "md", "rtf") }
            FileTypeFilter.PDF -> list.filter { it.isDir || it.isPdf }
            FileTypeFilter.IMAGES -> list.filter { it.isDir || it.isImage }
            FileTypeFilter.VIDEOS -> list.filter { it.isDir || it.isVideo }
            FileTypeFilter.AUDIO -> list.filter { it.isDir || it.isAudio }
            FileTypeFilter.ARCHIVES -> list.filter { it.isDir || it.isAnyArchive }
            FileTypeFilter.FOLDERS -> list.filter { it.isDir }
        }
        val filtered = if (query.isBlank()) byType else {
            val q = query.trim().lowercase(Locale.ROOT)
            byType.filter { it.name.lowercase(Locale.ROOT).contains(q) || it.rawDivPath.lowercase(Locale.ROOT).contains(q) }
        }
        val baseComp: Comparator<FileNode> = when (field) {
            SortField.NAME -> compareBy { it.name.lowercase(Locale.ROOT) }
            SortField.DATE -> compareBy { it.lastModifiedMs }
            SortField.SIZE -> compareBy { it.sizeBytes }
            SortField.KIND -> compareBy<FileNode> { it.kindLabel }.thenBy { it.name.lowercase(Locale.ROOT) }
        }
        val directed = if (asc) baseComp else baseComp.reversed()
        return filtered.sortedWith(compareByDescending<FileNode> { it.isDir }.then(directed))
    }
}
