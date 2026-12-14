package com.ihsanmyhealth.telegramcloud

import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileHubScreen(
    drawerState: DrawerState,
    state: HubUiState,
    photoState: PhotoHubUiState,
    dialogs: HubDialogsState,
    actions: HubActions
) {
    val palette = LocalFinderPalette.current
    val scope = rememberCoroutineScope()
    val isBrowsingFiles = state.activeTab == MobileTab.FILES
    val isWriteable = isBrowsingFiles && !state.searchActive && state.currentLocation.source != StorageSource.CATEGORY

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val isExpandedTablet = maxWidth >= 840.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                HubDrawerContent(
                    tgConfig = state.tgConfig,
                    pinnedItems = state.pinnedItems,
                    currentLocation = state.currentLocation,
                    config = state.config,
                    onSelectLocation = { scope.launch { drawerState.close() }; actions.onNavigate(it) },
                    onOpenTelegramRoot = { scope.launch { drawerState.close() }; actions.onOpenTelegramRoot() },
                    onOpenTelegramSetup = { scope.launch { drawerState.close() }; actions.onRequestTelegramSetup(true) },
                    onSelectPin = { scope.launch { drawerState.close() }; actions.onOpenPinned(it) },
                    onOpenRecycleBin = { scope.launch { drawerState.close() }; actions.onOpenRecycleBin(true) },
                    onOpenAnalyzer = { scope.launch { drawerState.close() }; actions.onOpenAnalyzer(true) },
                    onOpenApps = { scope.launch { drawerState.close() }; actions.onOpenAppsSheet(true) },
                    onOpenPrintEmbedded = { scope.launch { drawerState.close() }; actions.onOpenWithPrintEmbedded(null) },
                    onOpenPrintHosted = { scope.launch { drawerState.close() }; actions.onOpenWithPrintHosted(null) },
                    onToggleTheme = actions::onToggleLightDark,
                    onOpenSettings = { scope.launch { drawerState.close() }; actions.onRequestSettings(true) }
                )
            }
        ) {
            Row(modifier = Modifier.fillMaxSize().background(palette.canvasBg)) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = palette.sidebarBg,
                        header = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, "Menu", tint = palette.textPrimary)
                            }
                        }
                    ) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = palette.accentBlue,
                            selectedTextColor = palette.accentBlue,
                            indicatorColor = palette.selectionSoftBg,
                            unselectedIconColor = palette.textSecondary,
                            unselectedTextColor = palette.textSecondary
                        )
                        listOf(
                            Triple(MobileTab.HOME, "Home", Icons.Rounded.Home),
                            Triple(MobileTab.FILES, "Files", Icons.Rounded.Folder),
                            Triple(MobileTab.PHOTOS, "Photos", Icons.Rounded.PhotoLibrary),
                            Triple(MobileTab.PINNED, "Pinned", Icons.Rounded.PushPin),
                            Triple(MobileTab.TOOLS, "Tools", Icons.Rounded.Widgets)
                        ).forEach { (tab, lbl, icon) ->
                            NavigationRailItem(
                                selected = state.activeTab == tab,
                                onClick = { actions.onTabChange(tab) },
                                icon = { Icon(icon, lbl) },
                                label = { Text(lbl, fontSize = 10.5.sp, maxLines = 1) },
                                colors = railColors
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = actions::onToggleLightDark) {
                            Icon(if (palette.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", tint = palette.textPrimary)
                        }
                        IconButton(onClick = { actions.onRequestSettings(true) }) {
                            Icon(Icons.Rounded.Settings, "Settings", tint = palette.textPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    VerticalDivider(color = palette.divider, thickness = 1.dp)
                }

                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    containerColor = palette.canvasBg,
                    topBar = {
                        HubTopBar(
                            activeTab = state.activeTab,
                            currentLocation = state.currentLocation,
                            rootPrefix = state.tgConfig.rootPrefix,
                            useNavRail = useNavRail,
                            isDark = palette.isDark,
                            fileSearchActive = state.searchActive,
                            fileSearchQuery = state.searchQuery,
                            photoSearchActive = state.photoSearchActive,
                            photoSearchQuery = state.photoSearchQuery,
                            canGoBack = state.canGoBack,
                            multiSelectActive = state.multiSelectActive,
                            selectedCount = state.selectedIds.size,
                            sortField = state.config.sortField,
                            sortAscending = state.config.sortAscending,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onBackClick = actions::onGoBack,
                            onToggleTheme = actions::onToggleLightDark,
                            onFileSearchToggle = actions::onSearchToggle,
                            onFileSearchChange = actions::onSearchChange,
                            onHomeSearchClick = actions::onQuickGlobalSearchFromHome,
                            onPhotoSearchToggle = actions::onPhotoSearchToggle,
                            onPhotoSearchChange = actions::onPhotoSearchChange,
                            onToggleMultiSelect = { actions.onToggleMultiSelect(!state.multiSelectActive) },
                            onSelectAll = actions::onSelectAllToggle,
                            onSortChange = actions::onSortChange,
                            onRefresh = actions::onRefresh,
                            onPinCurrent = actions::onPinCurrentFolder,
                            onOpenTelegramSetup = { actions.onRequestTelegramSetup(true) },
                            onOpenSettings = { actions.onRequestSettings(true) }
                        )
                    },
                    floatingActionButton = {
                        if (isBrowsingFiles && !state.multiSelectActive) {
                            FloatingActionButton(
                                onClick = { actions.onOpenCreateSheet(true) },
                                containerColor = palette.accentBlue,
                                contentColor = Color.White
                            ) { Icon(Icons.Rounded.Add, "Add or Upload") }
                        }
                    },
                    bottomBar = {
                        if (state.multiSelectActive && isBrowsingFiles) {
                            BatchFileActionBar(
                                source = state.currentLocation.source,
                                selectedCount = state.selectedIds.size,
                                onCopy = actions::onBatchCopy,
                                onCut = actions::onBatchCut,
                                onZip = actions::onBatchCompressZip,
                                onRename = actions::onBatchRename,
                                onTransfer = actions::onBatchTransfer,
                                onShare = actions::onBatchShare,
                                onDelete = actions::onBatchDelete
                            )
                        } else if (!useNavRail) {
                            NavigationBar(containerColor = palette.toolbarBg) {
                                val navColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.accentBlue,
                                    selectedTextColor = palette.accentBlue,
                                    indicatorColor = palette.selectionSoftBg,
                                    unselectedIconColor = palette.textSecondary,
                                    unselectedTextColor = palette.textSecondary
                                )
                                NavigationBarItem(selected = state.activeTab == MobileTab.HOME, onClick = { actions.onTabChange(MobileTab.HOME) }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home", fontSize = 11.sp, maxLines = 1) }, colors = navColors)
                                NavigationBarItem(selected = state.activeTab == MobileTab.FILES, onClick = { actions.onTabChange(MobileTab.FILES) }, icon = { Icon(Icons.Rounded.Folder, null) }, label = { Text("Files", fontSize = 11.sp, maxLines = 1) }, colors = navColors)
                                NavigationBarItem(selected = state.activeTab == MobileTab.PHOTOS, onClick = { actions.onTabChange(MobileTab.PHOTOS) }, icon = { Icon(Icons.Rounded.PhotoLibrary, null) }, label = { Text("Photos", fontSize = 11.sp, maxLines = 1) }, colors = navColors)
                                NavigationBarItem(selected = state.activeTab == MobileTab.PINNED, onClick = { actions.onTabChange(MobileTab.PINNED) }, icon = { Icon(Icons.Rounded.PushPin, null) }, label = { Text("Pinned", fontSize = 11.sp, maxLines = 1) }, colors = navColors)
                                NavigationBarItem(selected = state.activeTab == MobileTab.TOOLS, onClick = { actions.onTabChange(MobileTab.TOOLS) }, icon = { Icon(Icons.Rounded.Widgets, null) }, label = { Text("Tools", fontSize = 11.sp, maxLines = 1) }, colors = navColors)
                            }
                        }
                    }
                ) { innerPadding ->
                    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        if (state.isBusy || state.isSearchingGlobal) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.5.dp), color = palette.accentBlue, trackColor = Color.Transparent)
                        }

                        if (state.statusText.isNotBlank()) {
                            val bannerBg = if (state.statusIsError) palette.dangerRed.copy(alpha = 0.14f) else palette.sidebarBg
                            val bannerFg = if (state.statusIsError) palette.dangerRed else palette.textPrimary
                            Surface(color = bannerBg, modifier = Modifier.fillMaxWidth().clickable { actions.onShowStatusDetail(true) }) {
                                Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (state.statusIsError) {
                                        Icon(Icons.Rounded.Warning, null, tint = palette.dangerRed, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(state.statusText, fontSize = 11.5.sp, color = bannerFg, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    IconButton(onClick = actions::onDismissStatus, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Rounded.Close, "Dismiss", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = if (state.statusIsError) palette.dangerRed.copy(alpha = 0.35f) else palette.divider, thickness = 0.5.dp)
                        }

                        if (state.dirtyEdits.isNotEmpty() && state.activeTab != MobileTab.TOOLS && state.activeTab != MobileTab.PHOTOS) {
                            val edit = state.dirtyEdits.first()
                            Surface(color = palette.selectionSoftBg, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudDone, null, tint = palette.accentBlue, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(if (state.dirtyEdits.size == 1) "Edited: ${edit.displayName}" else "${state.dirtyEdits.size} files edited", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Push back to Telegram ÷", fontSize = 10.5.sp, color = palette.textSecondary)
                                    }
                                    Button(onClick = { if (state.dirtyEdits.size == 1) actions.onSyncPendingEdit(edit, false) else actions.onTabChange(MobileTab.TOOLS) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                                        Text(if (state.dirtyEdits.size == 1) "Push" else "Review", fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { actions.onDismissPendingEdit(edit) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Rounded.Close, "Dismiss", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        if (state.clipboard != null && state.clipboard.items.isNotEmpty() && isBrowsingFiles) {
                            Surface(color = palette.toolbarBg, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (state.clipboard.op == ClipboardOp.COPY) Icons.Rounded.ContentCopy else Icons.Rounded.ContentCut, null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("${if (state.clipboard.op == ClipboardOp.COPY) "Copied" else "Move"} ${state.clipboard.items.size} item(s)", fontSize = 12.sp, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                    if (isWriteable) {
                                        Button(onClick = actions::onPasteHere, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                                            Text(if (state.clipboard.op == ClipboardOp.COPY) "Paste" else "Move Here", fontSize = 11.sp)
                                        }
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    TextButton(onClick = actions::onClearClipboard, modifier = Modifier.height(30.dp)) {
                                        Text("Cancel", fontSize = 11.sp, color = palette.textSecondary)
                                    }
                                }
                            }
                            HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
                        }

                        when (state.activeTab) {
                            MobileTab.HOME -> {
                                HomeHubView(
                                    isWideTablet = isExpandedTablet,
                                    storageTotalFree = state.storageTotalFree,
                                    tgConfig = state.tgConfig,
                                    trashCount = state.trashEntries.size,
                                    onOpenLocal = { path -> actions.onNavigate(LocationRef(StorageSource.LOCAL, path)) },
                                    onOpenCategory = actions::onOpenCategory,
                                    onOpenPhotos = { actions.onTabChange(MobileTab.PHOTOS) },
                                    onOpenTelegram = actions::onOpenTelegramRoot,
                                    onConfigureTelegram = { actions.onRequestTelegramSetup(true) },
                                    onOpenRecycleBin = { actions.onOpenRecycleBin(true) },
                                    onOpenAnalyzer = { actions.onOpenAnalyzer(true) },
                                    onOpenApps = { actions.onOpenAppsSheet(true) },
                                    onOpenPrintTool = { actions.onOpenWithPrintEmbedded(null) }
                                )
                            }

                            MobileTab.FILES -> {
                                if (state.searchActive) {
                                    Surface(color = palette.toolbarBg, modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text("Scope:", fontSize = 11.sp, color = palette.textSecondary)
                                            SearchScope.values().forEach { sc ->
                                                FilterChip(
                                                    selected = state.searchScope == sc, onClick = { actions.onSearchScopeChange(sc) },
                                                    label = { Text(sc.label, fontSize = 11.sp) },
                                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.selectionSoftBg, selectedLabelColor = palette.accentBlue),
                                                    modifier = Modifier.height(30.dp)
                                                )
                                            }
                                            if (state.isSearchingGlobal) Text("Searching…", fontSize = 11.sp, color = palette.accentBlue)
                                        }
                                    }
                                    HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
                                }

                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        if (!state.searchActive || state.searchScope == SearchScope.FOLDER) {
                                            FilesBrowserStrip(
                                                currentLocation = state.currentLocation,
                                                tgConfig = state.tgConfig,
                                                breadcrumbs = state.breadcrumbs,
                                                typeFilter = state.typeFilter,
                                                viewMode = state.config.viewMode,
                                                itemCount = state.items.size,
                                                onNavigate = actions::onNavigate,
                                                onOpenTelegram = actions::onOpenTelegramRoot,
                                                onConfigureTelegram = { actions.onRequestTelegramSetup(true) },
                                                onTypeFilterChange = actions::onTypeFilterChange,
                                                onToggleViewMode = actions::onToggleViewMode
                                            )
                                        }

                                        if (state.items.isEmpty()) {
                                            EmptyStateBlock(
                                                icon = Icons.Rounded.FolderOpen,
                                                title = if (state.searchQuery.isNotBlank() || state.typeFilter != FileTypeFilter.ALL) "No matching items" else "Empty folder",
                                                subtitle = if (isWriteable) "Tap + below to import/upload files or create a ÷ folder." else "Use the location chips above or refresh.",
                                                actionLabel = if (isWriteable && state.searchQuery.isBlank() && state.typeFilter == FileTypeFilter.ALL) "Import Files" else null,
                                                onAction = actions::onTriggerImportFiles
                                            )
                                        } else if (state.config.viewMode == MobileViewMode.LIST) {
                                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp)) {
                                                items(state.items, key = { it.id }) { node ->
                                                    val isInspected = isExpandedTablet && state.inspectorNode?.id == node.id
                                                    FileListRow(
                                                        node = node, multiSelect = state.multiSelectActive,
                                                        selected = (node.id in state.selectedIds) || isInspected,
                                                        showParentHint = state.searchActive && state.searchScope != SearchScope.FOLDER,
                                                        onTap = {
                                                            if (isExpandedTablet && !state.multiSelectActive) {
                                                                if (state.inspectorNode?.id == node.id) actions.onItemTap(node)
                                                                else actions.onItemSelectInspector(node)
                                                            } else actions.onItemTap(node)
                                                        },
                                                        onDoubleTap = { actions.onItemTap(node) },
                                                        onLongPress = { actions.onItemMore(node) },
                                                        onMore = { actions.onItemMore(node) }
                                                    )
                                                    HorizontalDivider(color = palette.divider.copy(alpha = 0.6f), thickness = 0.5.dp, modifier = Modifier.padding(start = 66.dp))
                                                }
                                            }
                                        } else {
                                            LazyVerticalGrid(
                                                columns = GridCells.Adaptive(minSize = 148.dp),
                                                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 88.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                items(state.items, key = { it.id }) { node ->
                                                    val isInspected = isExpandedTablet && state.inspectorNode?.id == node.id
                                                    FileGridCard(
                                                        node = node, multiSelect = state.multiSelectActive,
                                                        selected = (node.id in state.selectedIds) || isInspected,
                                                        onTap = {
                                                            if (isExpandedTablet && !state.multiSelectActive) {
                                                                if (state.inspectorNode?.id == node.id) actions.onItemTap(node)
                                                                else actions.onItemSelectInspector(node)
                                                            } else actions.onItemTap(node)
                                                        },
                                                        onDoubleTap = { actions.onItemTap(node) },
                                                        onLongPress = { actions.onItemMore(node) },
                                                        onMore = { actions.onItemMore(node) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (isExpandedTablet) {
                                        VerticalDivider(color = palette.divider, thickness = 1.dp)
                                        TabletInspectorPane(
                                            node = state.inspectorNode,
                                            canModify = state.inspectorNode != null && state.inspectorNode.source != StorageSource.CATEGORY,
                                            hasHostedPrint = state.config.printPortalUrl.isNotBlank(),
                                            useRecycleBin = state.config.useRecycleBin,
                                            onOpen = { state.inspectorNode?.let(actions::onItemTap) },
                                            onOpenMobi = { state.inspectorNode?.let(actions::onOpenWithMobi) },
                                            onOpenWithChooser = { state.inspectorNode?.let(actions::onOpenWithChooser) },
                                            onOpenGeminiApp = { state.inspectorNode?.let(actions::onOpenWithGeminiApp) },
                                            onPrintEmbedded = { state.inspectorNode?.let(actions::onOpenWithPrintEmbedded) },
                                            onShare = { state.inspectorNode?.let(actions::onShareNode) },
                                            onProperties = { state.inspectorNode?.let(actions::onShowProperties) },
                                            onPin = { state.inspectorNode?.let(actions::onPinNode) },
                                            onRename = { state.inspectorNode?.let(actions::onRequestRename) },
                                            onDelete = { state.inspectorNode?.let { actions.onRequestDelete(listOf(it)) } }
                                        )
                                    }
                                }
                            }

                            MobileTab.PHOTOS -> {
                                PhotoHubScreen(
                                    devicePhotos = photoState.devicePhotos,
                                    cloudPhotos = photoState.cloudPhotos,
                                    tgConfigured = state.tgConfig.isConfigured,
                                    cloudPhotoPath = photoState.cloudPhotoPath,
                                    cloudPhotoFolders = photoState.cloudPhotoFolders,
                                    favoritePhotoKeys = photoState.favoritePhotoKeys,
                                    gridColumns = state.config.photoGridColumns,
                                    searchQuery = state.photoSearchQuery,
                                    hasMediaPermission = photoState.hasMediaPermission,
                                    hasMediaLocationPermission = photoState.hasMediaLocationPermission,
                                    isLoadingDevice = photoState.isLoadingDevicePhotos,
                                    isLoadingCloud = photoState.isLoadingCloudPhotos,
                                    isScanningGeo = photoState.isScanningGeo,
                                    geoScanProgress = photoState.geoScanProgress,
                                    mapLayerStyle = state.config.mapLayerStyle,
                                    onRequestMediaPermission = actions::onRequestMediaPermission,
                                    onRequestMediaLocationPermission = actions::onRequestMediaLocationPermission,
                                    onRefreshDevice = actions::onRefreshDevicePhotos,
                                    onRescanGeo = actions::onRescanGeo,
                                    onMapLayerChange = actions::onMapLayerChange,
                                    onGridColumnsChange = actions::onPhotoGridColumnsChange,
                                    onToggleFavorite = actions::onToggleFavoritePhoto,
                                    onOpenCloudFolder = actions::onOpenPhotoCloudFolder,
                                    onCloudFolderUp = actions::onPhotoCloudFolderUp,
                                    onRefreshCloud = actions::onRefreshPhotoCloud,
                                    onSharePhotos = actions::onSharePhotos,
                                    onUploadPhotosToCloud = actions::onUploadPhotosToCloud,
                                    onZipPhotos = actions::onZipPhotos,
                                    onDeletePhotos = actions::onDeletePhotos,
                                    onOpenInPrintTool = actions::onOpenPhotoInPrint,
                                    onOpenInGemini = actions::onOpenPhotoInGemini,
                                    onOpenWithExternal = actions::onOpenPhotoExternal,
                                    onFavoriteBatch = actions::onFavoritePhotoBatch,
                                    onOpenTelegramSetup = { actions.onRequestTelegramSetup(true) }
                                )
                            }

                            MobileTab.PINNED -> {
                                PinnedListView(
                                    pinnedItems = state.pinnedItems,
                                    onOpenPinned = actions::onOpenPinned,
                                    onMovePin = actions::onMovePin,
                                    onUnpin = actions::onUnpin
                                )
                            }

                            MobileTab.TOOLS -> {
                                ToolsDashboardView(
                                    config = state.config,
                                    tgConfig = state.tgConfig,
                                    dirtyEdits = state.dirtyEdits,
                                    trashCount = state.trashEntries.size,
                                    onOpenPrintEmbedded = { actions.onOpenWithPrintEmbedded(null) },
                                    onOpenPrintHosted = { actions.onOpenWithPrintHosted(null) },
                                    onLaunchMobi = actions::onLaunchMobiApp,
                                    onLaunchGemini = actions::onLaunchGeminiApp,
                                    onOpenStaging = { actions.onNavigate(LocationRef(StorageSource.LOCAL, LocalRepository.stagingDir.absolutePath)) },
                                    onOpenPrintQueue = { actions.onNavigate(LocationRef(StorageSource.LOCAL, LocalRepository.printQueueDir.absolutePath)) },
                                    onOpenRecycleBin = { actions.onOpenRecycleBin(true) },
                                    onOpenAnalyzer = { actions.onOpenAnalyzer(true) },
                                    onOpenApps = { actions.onOpenAppsSheet(true) },
                                    onConfigureTelegram = { actions.onRequestTelegramSetup(true) },
                                    onToggleTheme = actions::onToggleLightDark,
                                    onOpenSettings = { actions.onRequestSettings(true) },
                                    onSyncPendingEdit = { actions.onSyncPendingEdit(it, false) },
                                    onDismissPendingEdit = actions::onDismissPendingEdit
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    MobileHubDialogs(state = state, dialogs = dialogs, actions = actions, isWriteable = isWriteable)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MobileHubDialogs(state: HubUiState, dialogs: HubDialogsState, actions: HubActions, isWriteable: Boolean) {
    val palette = LocalFinderPalette.current

    if (dialogs.actionSheetNode != null) {
        val node = dialogs.actionSheetNode
        val isPinned = state.pinnedItems.any { it.source == node.source && it.path.trim('÷', '/') == node.path.trim('÷', '/') }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = actions::onDismissActionSheet, sheetState = sheetState, containerColor = palette.canvasBg) {
            NodeActionSheetContent(
                node = node, isPinned = isPinned,
                canModify = node.source != StorageSource.CATEGORY,
                hasHostedPrint = state.config.printPortalUrl.isNotBlank(),
                useRecycleBin = state.config.useRecycleBin,
                onClose = actions::onDismissActionSheet,
                onOpen = { actions.onDismissActionSheet(); actions.onItemTap(node) },
                onOpenMobi = { actions.onDismissActionSheet(); actions.onOpenWithMobi(node) },
                onOpenWithChooser = { actions.onDismissActionSheet(); actions.onOpenWithChooser(node) },
                onOpenGeminiApp = { actions.onDismissActionSheet(); actions.onOpenWithGeminiApp(node) },
                onOpenGeminiWeb = { actions.onDismissActionSheet(); actions.onOpenWithGeminiWeb(node) },
                onPrintEmbedded = { actions.onDismissActionSheet(); actions.onOpenWithPrintEmbedded(node) },
                onPrintHosted = { actions.onDismissActionSheet(); actions.onOpenWithPrintHosted(node) },
                onSendToStaging = { actions.onDismissActionSheet(); actions.onSendToStaging(node) },
                onUploadToTelegram = { actions.onDismissActionSheet(); actions.onUploadToTelegram(node) },
                onShare = { actions.onDismissActionSheet(); actions.onShareNode(node) },
                onCompress = { actions.onDismissActionSheet(); actions.onCompressNode(node) },
                onExtract = { actions.onDismissActionSheet(); actions.onExtractZipNode(node) },
                onProperties = { actions.onDismissActionSheet(); actions.onShowProperties(node) },
                onPin = { actions.onDismissActionSheet(); actions.onPinNode(node) },
                onCopy = { actions.onDismissActionSheet(); actions.onCopyNode(node) },
                onCut = { actions.onDismissActionSheet(); actions.onCutNode(node) },
                onRename = { actions.onDismissActionSheet(); actions.onRequestRename(node) },
                onMultiSelect = { actions.onDismissActionSheet(); actions.onToggleMultiSelect(true) },
                onDelete = { actions.onDismissActionSheet(); actions.onRequestDelete(listOf(node)) }
            )
        }
    }

    if (dialogs.showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { actions.onOpenCreateSheet(false) }, sheetState = sheetState, containerColor = palette.canvasBg) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (isWriteable) "Add to ${state.currentLocation.displayTitle(LocalRepository.downloadsDir.absolutePath, state.tgConfig.rootPrefix)}" else "Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
                if (isWriteable) {
                    SheetRow(Icons.Rounded.CloudUpload, if (state.currentLocation.source == StorageSource.TELEGRAM_DIV) "Upload File to Telegram ÷" else "Import Files", palette.accentBlue) {
                        actions.onOpenCreateSheet(false); actions.onTriggerImportFiles()
                    }
                    SheetRow(Icons.Rounded.CreateNewFolder, if (state.currentLocation.source == StorageSource.TELEGRAM_DIV) "New ÷ Subfolder" else "New Folder", palette.folderBlue) {
                        actions.onOpenCreateSheet(false); actions.onRequestNewFolder(true)
                    }
                }
                SheetRow(Icons.Rounded.Print, "Open Print Tool (In-App)", palette.accentBlue) { actions.onOpenCreateSheet(false); actions.onOpenWithPrintEmbedded(null) }
                if (state.config.printPortalUrl.isNotBlank()) {
                    SheetRow(Icons.Rounded.OpenInBrowser, "Open Hosted Print URL", palette.accentBlue) { actions.onOpenCreateSheet(false); actions.onOpenWithPrintHosted(null) }
                }
            }
        }
    }

    if (dialogs.incomingShareItems.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = actions::onDismissIncoming, sheetState = sheetState, containerColor = palette.canvasBg) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (dialogs.incomingShareItems.size == 1) "Save \"${dialogs.incomingShareItems.first().displayName}\"" else "Save ${dialogs.incomingShareItems.size} shared files", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                SheetRow(Icons.Rounded.CloudUpload, "Upload to Telegram ÷ (${state.config.defaultUploadFolderPath})", palette.accentBlue) {
                    actions.onSaveIncomingToTelegram(state.config.defaultUploadFolderPath)
                }
                HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 4.dp))
                SheetRow(Icons.Rounded.Folder, "Save to Downloads / Staging", palette.folderBlue) { actions.onSaveIncomingToLocal("Staging") }
                SheetRow(Icons.Rounded.Print, "Save to Print-Queue", palette.accentBlue) { actions.onSaveIncomingToLocal("Print-Queue") }
                if (dialogs.incomingShareItems.size == 1) {
                    SheetRow(Icons.Rounded.Launch, "Open in Print Tool (In-App)", palette.accentBlue, actions::onOpenIncomingInPrint)
                }
            }
        }
    }

    if (dialogs.showTelegramSetupDialog) {
        TelegramVaultSetupDialog(
            initial = state.tgConfig,
            onDismiss = { actions.onRequestTelegramSetup(false) },
            onSave = { actions.onSaveTelegramConfig(it); actions.onRequestTelegramSetup(false) }
        )
    }

    if (dialogs.showStatusDetailDialog && state.statusText.isNotBlank()) {
        StatusDetailDialog(
            message = state.statusText,
            isError = state.statusIsError,
            onDismiss = { actions.onShowStatusDetail(false) },
            onOpenTelegramSetup = { actions.onRequestTelegramSetup(true) }
        )
    }

    if (dialogs.showRecycleBin) {
        RecycleBinSheet(entries = state.trashEntries, onDismiss = { actions.onOpenRecycleBin(false) }, onRestore = actions::onRestoreTrash, onDeleteForever = actions::onDeleteTrashForever, onEmptyAll = actions::onEmptyTrash)
    }

    if (dialogs.showAnalyzer) {
        StorageAnalyzerSheet(report = dialogs.analyzerReport, isScanning = dialogs.isAnalyzing, onRescan = actions::onRescanAnalyzer, onDeleteFile = actions::onDeleteAnalyzerFile, onDismiss = { actions.onOpenAnalyzer(false) })
    }

    if (dialogs.showAppsSheet) {
        InstalledAppsSheet(apps = dialogs.installedApps, isLoading = dialogs.isLoadingApps, onDismiss = { actions.onOpenAppsSheet(false) }, onBackupApk = actions::onBackupAppApk)
    }

    if (dialogs.batchRenameTargets.isNotEmpty()) {
        BatchRenameDialog(items = dialogs.batchRenameTargets, onDismiss = actions::onDismissBatchRename, onApply = actions::onConfirmBatchRename)
    }

    if (dialogs.propertiesTarget != null) {
        FilePropertiesDialog(node = dialogs.propertiesTarget, onDismiss = { actions.onShowProperties(null) })
    }

    if (dialogs.showSettingsDialog) {
        MobileSettingsDialog(
            config = state.config,
            tgConfig = state.tgConfig,
            onDismiss = { actions.onRequestSettings(false) },
            onSave = { actions.onSaveConfig(it); actions.onRequestSettings(false) },
            onOpenTelegramSetup = { actions.onRequestSettings(false); actions.onRequestTelegramSetup(true) }
        )
    }

    if (dialogs.showNewFolderDialog) {
        NameInputDialog("New Folder", "Folder", "Create", { actions.onRequestNewFolder(false) }) {
            actions.onConfirmNewFolder(it); actions.onRequestNewFolder(false)
        }
    }

    if (dialogs.renameTarget != null) {
        NameInputDialog("Rename \"${dialogs.renameTarget.name}\"", dialogs.renameTarget.name, "Rename", { actions.onRequestRename(null) }) {
            actions.onConfirmRename(dialogs.renameTarget, it); actions.onRequestRename(null)
        }
    }

    if (dialogs.deleteTargets.isNotEmpty()) {
        val label = if (dialogs.deleteTargets.size == 1) "\"${dialogs.deleteTargets.first().name}\"" else "${dialogs.deleteTargets.size} items"
        val hasLocal = dialogs.deleteTargets.any { it.source == StorageSource.LOCAL || it.source == StorageSource.CATEGORY }
        val hasTg = dialogs.deleteTargets.any { it.source == StorageSource.TELEGRAM_DIV }
        val msg = when {
            hasTg && hasLocal -> "Local items go to ${if (state.config.useRecycleBin) "Recycle Bin" else "permanent delete"}. Telegram ÷ messages will be deleted."
            hasTg -> "Selected Telegram ÷ message(s) will be deleted from the channel."
            state.config.useRecycleBin -> "Local item(s) will be moved to Recycle Bin (restorable)."
            else -> "Local item(s) will be permanently deleted."
        }
        AlertDialog(
            onDismissRequest = { actions.onRequestDelete(emptyList()) },
            icon = { Icon(Icons.Rounded.Delete, null, tint = palette.dangerRed) },
            title = { Text("Delete $label?") },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { actions.onConfirmDelete(dialogs.deleteTargets); actions.onRequestDelete(emptyList()) }, colors = ButtonDefaults.buttonColors(containerColor = palette.dangerRed)) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = { TextButton(onClick = { actions.onRequestDelete(emptyList()) }) { Text("Cancel") } }
        )
    }

    if (dialogs.conflictEdit != null) {
        AlertDialog(
            onDismissRequest = { actions.onResolveConflict(dialogs.conflictEdit, false) },
            icon = { Icon(Icons.Rounded.Warning, null, tint = palette.warningAmber) },
            title = { Text("File changed") },
            text = { Text("\"${dialogs.conflictEdit.displayName}\" changed after you opened it. Overwrite?") },
            confirmButton = {
                Button(onClick = { actions.onResolveConflict(dialogs.conflictEdit, true) }, colors = ButtonDefaults.buttonColors(containerColor = palette.dangerRed)) {
                    Text("Overwrite", color = Color.White)
                }
            },
            dismissButton = { TextButton(onClick = { actions.onResolveConflict(dialogs.conflictEdit, false) }) { Text("Keep Remote") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HubTopBar(
    activeTab: MobileTab, currentLocation: LocationRef, rootPrefix: String, useNavRail: Boolean, isDark: Boolean,
    fileSearchActive: Boolean, fileSearchQuery: String, photoSearchActive: Boolean, photoSearchQuery: String,
    canGoBack: Boolean, multiSelectActive: Boolean, selectedCount: Int, sortField: SortField, sortAscending: Boolean,
    onMenuClick: () -> Unit, onBackClick: () -> Unit, onToggleTheme: () -> Unit,
    onFileSearchToggle: (Boolean) -> Unit, onFileSearchChange: (String) -> Unit, onHomeSearchClick: () -> Unit,
    onPhotoSearchToggle: (Boolean) -> Unit, onPhotoSearchChange: (String) -> Unit,
    onToggleMultiSelect: () -> Unit, onSelectAll: () -> Unit, onSortChange: (SortField) -> Unit,
    onRefresh: () -> Unit, onPinCurrent: () -> Unit, onOpenTelegramSetup: () -> Unit, onOpenSettings: () -> Unit
) {
    val palette = LocalFinderPalette.current
    var menuOpen by remember { mutableStateOf(false) }
    val isSearching = (activeTab == MobileTab.FILES && fileSearchActive) || (activeTab == MobileTab.PHOTOS && photoSearchActive)

    val title = when {
        multiSelectActive -> "$selectedCount selected"
        activeTab == MobileTab.HOME -> "Telegram ÷ Cloud"
        activeTab == MobileTab.PHOTOS -> "Photo Hub"
        activeTab == MobileTab.PINNED -> "Pinned Favorites"
        activeTab == MobileTab.TOOLS -> "Tools & Sync"
        else -> currentLocation.displayTitle(LocalRepository.downloadsDir.absolutePath, rootPrefix)
    }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.toolbarBg, titleContentColor = palette.textPrimary),
        navigationIcon = {
            if (multiSelectActive) IconButton(onClick = onToggleMultiSelect) { Icon(Icons.Rounded.Close, "Cancel", tint = palette.textPrimary) }
            else if (isSearching) IconButton(onClick = { if (activeTab == MobileTab.FILES) onFileSearchToggle(false) else onPhotoSearchToggle(false) }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Close", tint = palette.textPrimary) }
            else if (canGoBack && activeTab == MobileTab.FILES) IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = palette.textPrimary) }
            else if (!useNavRail) IconButton(onClick = onMenuClick) { Icon(Icons.Rounded.Menu, "Menu", tint = palette.textPrimary) }
        },
        title = {
            if (isSearching && !multiSelectActive) {
                val activeQuery = if (activeTab == MobileTab.FILES) fileSearchQuery else photoSearchQuery
                val placeholder = if (activeTab == MobileTab.FILES) "Search files or ÷ path…" else "Search photos…"
                val onChanged = if (activeTab == MobileTab.FILES) onFileSearchChange else onPhotoSearchChange
                Box(modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(10.dp)).background(palette.searchBg).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                    if (activeQuery.isEmpty()) Text(placeholder, fontSize = 13.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    BasicTextField(value = activeQuery, onValueChange = onChanged, singleLine = true, textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.5.sp), cursorBrush = SolidColor(palette.accentBlue), modifier = Modifier.fillMaxWidth())
                }
            } else {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        actions = {
            if (multiSelectActive) {
                IconButton(onClick = onSelectAll) { Icon(Icons.Rounded.SelectAll, "Select all", tint = palette.accentBlue) }
            } else when (activeTab) {
                MobileTab.FILES -> {
                    if (fileSearchActive && fileSearchQuery.isNotEmpty()) IconButton(onClick = { onFileSearchChange("") }) { Icon(Icons.Rounded.Close, "Clear", tint = palette.textSecondary) }
                    else if (!fileSearchActive) IconButton(onClick = { onFileSearchToggle(true) }) { Icon(Icons.Rounded.Search, "Search", tint = palette.textPrimary) }
                    IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, "Refresh", tint = palette.textPrimary) }
                    if (!useNavRail) IconButton(onClick = onToggleTheme) { Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", tint = palette.textPrimary) }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Rounded.MoreVert, "More", tint = palette.textPrimary) }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("Select Multiple") }, leadingIcon = { Icon(Icons.Rounded.CheckBox, null, Modifier.size(18.dp)) }, onClick = { menuOpen = false; onToggleMultiSelect() })
                            DropdownMenuItem(text = { Text("Pin This Folder") }, leadingIcon = { Icon(Icons.Rounded.PushPin, null, Modifier.size(18.dp)) }, onClick = { menuOpen = false; onPinCurrent() })
                            DropdownMenuItem(text = { Text("Telegram ÷ Setup") }, leadingIcon = { Icon(Icons.Rounded.CloudDone, null, Modifier.size(18.dp)) }, onClick = { menuOpen = false; onOpenTelegramSetup() })
                            HorizontalDivider()
                            SortField.values().forEach { field ->
                                val arrow = if (sortField == field) (if (sortAscending) " ↑" else " ↓") else ""
                                val lbl = field.name.lowercase().replaceFirstChar { it.uppercase() }
                                DropdownMenuItem(text = { Text("Sort: $lbl$arrow") }, leadingIcon = { Icon(Icons.Rounded.Sort, null, Modifier.size(18.dp)) }, onClick = { menuOpen = false; onSortChange(field) })
                            }
                            HorizontalDivider()
                            DropdownMenuItem(text = { Text("Settings") }, leadingIcon = { Icon(Icons.Rounded.Settings, null, Modifier.size(18.dp)) }, onClick = { menuOpen = false; onOpenSettings() })
                        }
                    }
                }
                MobileTab.PHOTOS -> {
                    if (photoSearchActive && photoSearchQuery.isNotEmpty()) IconButton(onClick = { onPhotoSearchChange("") }) { Icon(Icons.Rounded.Close, "Clear", tint = palette.textSecondary) }
                    else if (!photoSearchActive) IconButton(onClick = { onPhotoSearchToggle(true) }) { Icon(Icons.Rounded.Search, "Search Photos", tint = palette.textPrimary) }
                    if (!useNavRail) {
                        IconButton(onClick = onToggleTheme) { Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", tint = palette.textPrimary) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, "Settings", tint = palette.textPrimary) }
                    }
                }
                MobileTab.HOME -> {
                    IconButton(onClick = onHomeSearchClick) { Icon(Icons.Rounded.Search, "Search All Files", tint = palette.textPrimary) }
                    if (!useNavRail) {
                        IconButton(onClick = onToggleTheme) { Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", tint = palette.textPrimary) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, "Settings", tint = palette.textPrimary) }
                    }
                }
                else -> {
                    if (!useNavRail) {
                        IconButton(onClick = onToggleTheme) { Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Theme", tint = palette.textPrimary) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, "Settings", tint = palette.textPrimary) }
                    }
                }
            }
        }
    )
}

@Composable
private fun HomeHubView(
    isWideTablet: Boolean, storageTotalFree: Pair<Long, Long>, tgConfig: TelegramVaultConfig, trashCount: Int,
    onOpenLocal: (String) -> Unit, onOpenCategory: (LibraryCategory) -> Unit, onOpenPhotos: () -> Unit,
    onOpenTelegram: () -> Unit, onConfigureTelegram: () -> Unit,
    onOpenRecycleBin: () -> Unit, onOpenAnalyzer: () -> Unit, onOpenApps: () -> Unit, onOpenPrintTool: () -> Unit
) {
    val palette = LocalFinderPalette.current
    val (total, free) = storageTotalFree
    val used = (total - free).coerceAtLeast(0L)
    val usedFrac = if (total > 0L) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    val storageCard: @Composable () -> Unit = {
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.canvasBg), shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, palette.divider, RoundedCornerShape(14.dp)).clickable { onOpenLocal(LocalRepository.internalRoot.absolutePath) }
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(palette.selectionSoftBg), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Computer, null, tint = palette.accentBlue, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Internal Storage", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        Text("${Formatters.bytes(used)} / ${Formatters.bytes(total)} · ${Formatters.bytes(free)} free", fontSize = 11.5.sp, color = palette.textSecondary)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = palette.textSecondary)
                }
                LinearProgressIndicator(progress = { usedFrac }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)), color = palette.accentBlue, trackColor = palette.sidebarBg)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("Staging") { onOpenLocal(LocalRepository.stagingDir.absolutePath) }
                    QuickChip("Print-Queue") { onOpenLocal(LocalRepository.printQueueDir.absolutePath) }
                    QuickChip("Downloads") { onOpenLocal(LocalRepository.downloadsDir.absolutePath) }
                }
            }
        }
    }

    val librarySection: @Composable () -> Unit = {
        Column {
            Text("Library", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary)
            Spacer(Modifier.height(6.dp))
            val cats = listOf(
                Triple("Photos", Icons.Rounded.PhotoLibrary, Color(0xFF8E24AA)) to { onOpenPhotos() },
                Triple("Videos", Icons.Rounded.VideoFile, Color(0xFF0284C7)) to { onOpenCategory(LibraryCategory.VIDEOS) },
                Triple("Audio", Icons.Rounded.AudioFile, Color(0xFFEC4899)) to { onOpenCategory(LibraryCategory.AUDIO) },
                Triple("Documents", Icons.Rounded.Description, Color(0xFF2B6CB0)) to { onOpenCategory(LibraryCategory.DOCUMENTS) },
                Triple("Archives", Icons.Rounded.FolderZip, Color(0xFF5D4037)) to { onOpenCategory(LibraryCategory.ARCHIVES) },
                Triple("APKs", Icons.Rounded.Android, Color(0xFF16A34A)) to { onOpenCategory(LibraryCategory.APKS) },
                Triple("Apps", Icons.Rounded.Widgets, Color(0xFF0A66FF)) to { onOpenApps() },
                Triple("Recent", Icons.Rounded.History, Color(0xFF6E6E73)) to { onOpenCategory(LibraryCategory.RECENT) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cats.chunked(4).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { (meta, action) ->
                            Column(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(palette.toolbarBg)
                                    .border(0.8.dp, palette.divider, RoundedCornerShape(12.dp)).clickable(onClick = action)
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(meta.second, null, tint = meta.third, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.height(5.dp))
                                Text(meta.first, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    val telegramSection: @Composable () -> Unit = {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Telegram ÷ Channel", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary, modifier = Modifier.weight(1f))
                TextButton(onClick = onConfigureTelegram, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("Setup", fontSize = 12.sp)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.canvasBg), shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.divider, RoundedCornerShape(12.dp)).clickable {
                    if (tgConfig.isConfigured) onOpenTelegram() else onConfigureTelegram()
                }
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(palette.accentBlue.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                        Icon(if (tgConfig.isConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue, null, tint = palette.accentBlue, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (tgConfig.isConfigured) "Root: ${tgConfig.rootPrefix} (÷ paths)" else "Configure Private Telegram Channel", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        Text(if (tgConfig.isConfigured) "Channel ${tgConfig.channelId}" else "Tap to add Bot Token & Channel ID", fontSize = 11.sp, color = palette.textSecondary)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = palette.textSecondary)
                }
            }
        }
    }

    val utilitiesSection: @Composable () -> Unit = {
        Column {
            Text("Utilities", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UtilTile("Analyzer", Icons.Rounded.Analytics, palette.accentBlue, Modifier.weight(1f), onOpenAnalyzer)
                UtilTile("Bin ($trashCount)", Icons.Rounded.DeleteOutline, palette.dangerRed, Modifier.weight(1f), onOpenRecycleBin)
                UtilTile("Print Tool", Icons.Rounded.Print, Color(0xFF00897B), Modifier.weight(1f), onOpenPrintTool)
            }
        }
    }

    if (isWideTablet) {
        Row(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) { storageCard(); telegramSection() }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) { librarySection(); utilitiesSection() }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { storageCard() }
            item { librarySection() }
            item { telegramSection() }
            item { utilitiesSection() }
        }
    }
}

@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    val palette = LocalFinderPalette.current
    Box(modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(palette.sidebarBg).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 5.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
    }
}

@Composable
private fun UtilTile(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalFinderPalette.current
    Column(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(palette.toolbarBg).border(0.8.dp, palette.divider, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
    }
}

@Composable
private fun FilesBrowserStrip(
    currentLocation: LocationRef, tgConfig: TelegramVaultConfig, breadcrumbs: List<BreadcrumbSegment>,
    typeFilter: FileTypeFilter, viewMode: MobileViewMode, itemCount: Int,
    onNavigate: (LocationRef) -> Unit, onOpenTelegram: () -> Unit, onConfigureTelegram: () -> Unit,
    onTypeFilterChange: (FileTypeFilter) -> Unit, onToggleViewMode: () -> Unit
) {
    val palette = LocalFinderPalette.current
    Column(modifier = Modifier.fillMaxWidth().background(palette.toolbarBg)) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(
                "Staging" to LocalRepository.stagingDir.absolutePath,
                "Print-Q" to LocalRepository.printQueueDir.absolutePath,
                "Downloads" to LocalRepository.downloadsDir.absolutePath,
                "Internal" to LocalRepository.internalRoot.absolutePath
            ).forEach { (lbl, path) ->
                val sel = currentLocation.source == StorageSource.LOCAL && currentLocation.path.trimEnd('/') == path.trimEnd('/')
                FilterChip(selected = sel, onClick = { onNavigate(LocationRef(StorageSource.LOCAL, path)) }, label = { Text(lbl, fontSize = 11.5.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.selectionSoftBg, selectedLabelColor = palette.accentBlue), modifier = Modifier.height(30.dp))
            }
            val tgSel = currentLocation.source == StorageSource.TELEGRAM_DIV
            FilterChip(
                selected = tgSel,
                onClick = { if (tgConfig.isConfigured) onOpenTelegram() else onConfigureTelegram() },
                label = { Text("Telegram ÷", fontSize = 11.5.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.selectionSoftBg, selectedLabelColor = palette.accentBlue),
                modifier = Modifier.height(30.dp)
            )
            FilterChip(selected = false, onClick = onConfigureTelegram, label = { Text("÷ Setup", fontSize = 11.5.sp) }, modifier = Modifier.height(30.dp))
        }

        Row(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                val sep = if (currentLocation.source == StorageSource.TELEGRAM_DIV) " ÷ " else " › "
                breadcrumbs.forEachIndexed { idx, seg ->
                    if (idx > 0) Text(sep, fontSize = 11.5.sp, color = palette.textSecondary)
                    Text(
                        seg.label, fontSize = 11.5.sp,
                        fontWeight = if (idx == breadcrumbs.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (idx == breadcrumbs.lastIndex) palette.accentBlue else palette.textSecondary,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { onNavigate(seg.location) }.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Text("$itemCount", fontSize = 11.sp, color = palette.textSecondary, modifier = Modifier.padding(horizontal = 4.dp))
            IconButton(onClick = onToggleViewMode, modifier = Modifier.size(32.dp)) {
                Icon(if (viewMode == MobileViewMode.LIST) Icons.Rounded.GridView else Icons.Rounded.ViewList, "Toggle view", tint = palette.textPrimary, modifier = Modifier.size(19.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                FileTypeFilter.ALL to "All", FileTypeFilter.DOCS to "Docs", FileTypeFilter.PDF to "PDF",
                FileTypeFilter.IMAGES to "Images", FileTypeFilter.VIDEOS to "Videos", FileTypeFilter.AUDIO to "Audio",
                FileTypeFilter.ARCHIVES to "ZIP", FileTypeFilter.FOLDERS to "Folders"
            ).forEach { (flt, lbl) ->
                val active = flt == typeFilter
                Box(modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (active) palette.accentBlue else palette.sidebarBg).clickable { onTypeFilterChange(flt) }.padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text(lbl, fontSize = 11.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, color = if (active) Color.White else palette.textSecondary)
                }
            }
        }
        HorizontalDivider(color = palette.divider, thickness = 0.8.dp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRow(node: FileNode, multiSelect: Boolean, selected: Boolean, showParentHint: Boolean, onTap: () -> Unit, onDoubleTap: () -> Unit, onLongPress: () -> Unit, onMore: () -> Unit) {
    val palette = LocalFinderPalette.current
    val accent = fileAccentColor(node, palette.folderBlue)
    Row(
        modifier = Modifier.fillMaxWidth().background(if (selected) palette.selectionSoftBg else palette.canvasBg)
            .combinedClickable(onClick = onTap, onDoubleClick = onDoubleTap, onLongClick = onLongPress)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (multiSelect) {
            Icon(if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.CheckBoxOutlineBlank, null, tint = if (selected) palette.accentBlue else palette.textSecondary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
        }
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(nodeIcon(node), null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(node.name, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val meta = if (showParentHint) {
                if (node.source == StorageSource.TELEGRAM_DIV) node.rawDivPath.ifBlank { node.path } else node.path.removePrefix(LocalRepository.internalRoot.absolutePath)
            } else if (node.isDir) {
                val d = Formatters.date(node.lastModifiedMs)
                if (d == "—") "Folder" else "Folder · $d"
            } else "${node.kindLabel} · ${Formatters.bytes(node.sizeBytes)} · ${Formatters.date(node.lastModifiedMs)}"
            Text(meta, fontSize = 11.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (!multiSelect) {
            IconButton(onClick = onMore, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.MoreVert, "Actions", tint = palette.textSecondary, modifier = Modifier.size(19.dp))
            }
        } else Spacer(Modifier.width(12.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridCard(node: FileNode, multiSelect: Boolean, selected: Boolean, onTap: () -> Unit, onDoubleTap: () -> Unit, onLongPress: () -> Unit, onMore: () -> Unit) {
    val palette = LocalFinderPalette.current
    val accent = fileAccentColor(node, palette.folderBlue)
    var thumb by remember(node.id) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(node.id) {
        if ((node.source == StorageSource.LOCAL || node.source == StorageSource.CATEGORY) && node.isImage) {
            thumb = withContext(Dispatchers.IO) {
                runCatching {
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeFile(node.path, opts)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (selected) palette.selectionSoftBg else palette.canvasBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().border(if (selected) 1.5.dp else 1.dp, if (selected) palette.accentBlue else palette.divider, RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onTap, onDoubleClick = onDoubleTap, onLongClick = onLongPress)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(98.dp).background(accent.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                val bmp = thumb
                if (bmp != null) Image(bitmap = bmp, contentDescription = node.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                else Icon(nodeIcon(node), null, tint = accent, modifier = Modifier.size(40.dp))
                if (multiSelect) {
                    Icon(if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.CheckBoxOutlineBlank, null, tint = if (selected) palette.accentBlue else Color.White, modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(21.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.25f)))
                } else {
                    IconButton(onClick = onMore, modifier = Modifier.align(Alignment.TopEnd).size(28.dp)) {
                        Icon(Icons.Rounded.MoreVert, "More", tint = if (bmp != null) Color.White else palette.textSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }
            Column(Modifier.padding(horizontal = 9.dp, vertical = 7.dp)) {
                Text(node.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(if (node.isDir) "Folder" else Formatters.bytes(node.sizeBytes), fontSize = 10.sp, color = palette.textSecondary)
            }
        }
    }
}

@Composable
private fun TabletInspectorPane(
    node: FileNode?, canModify: Boolean, hasHostedPrint: Boolean, useRecycleBin: Boolean,
    onOpen: () -> Unit, onOpenMobi: () -> Unit, onOpenWithChooser: () -> Unit, onOpenGeminiApp: () -> Unit,
    onPrintEmbedded: () -> Unit, onShare: () -> Unit, onProperties: () -> Unit, onPin: () -> Unit,
    onRename: () -> Unit, onDelete: () -> Unit
) {
    val palette = LocalFinderPalette.current
    Column(modifier = Modifier.width(292.dp).fillMaxHeight().background(palette.inspectorBg).verticalScroll(rememberScrollState()).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (node == null) {
            Spacer(Modifier.height(48.dp))
            Icon(Icons.Rounded.FolderOpen, null, tint = palette.textSecondary.copy(alpha = 0.45f), modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(10.dp))
            Text("Select an item to preview", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            return@Column
        }
        val accent = fileAccentColor(node, palette.folderBlue)
        Box(modifier = Modifier.size(86.dp).clip(RoundedCornerShape(18.dp)).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(nodeIcon(node), null, tint = accent, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(node.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text("${node.kindLabel} · ${if (node.isDir) "Folder" else Formatters.bytes(node.sizeBytes)}", fontSize = 11.sp, color = palette.textSecondary)
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(8.dp))
        InspectorInfoRow("Location", if (node.source == StorageSource.TELEGRAM_DIV) "Telegram ÷" else "Local")
        InspectorInfoRow("Modified", Formatters.date(node.lastModifiedMs))
        InspectorInfoRow("Path", node.path)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpen, modifier = Modifier.fillMaxWidth().height(36.dp)) { Text(if (node.isDir) "Open Folder" else "Open", fontSize = 12.5.sp) }
        Spacer(Modifier.height(6.dp))
        if (!node.isDir) {
            if (node.isOfficeDoc || node.isPdf) InspectorBtn("MobiOffice", Icons.Rounded.Edit, onOpenMobi)
            InspectorBtn("Open with…", Icons.Rounded.OpenInNew, onOpenWithChooser)
            if (node.isGeminiFriendly) InspectorBtn("Open with Gemini", Icons.Rounded.AutoAwesome, onOpenGeminiApp)
            if (node.isPrintable) InspectorBtn(if (hasHostedPrint) "Print Tool" else "Print Tool (In-App)", Icons.Rounded.Print, onPrintEmbedded)
            InspectorBtn("Share", Icons.Rounded.Share, onShare)
        }
        InspectorBtn("Properties", Icons.Rounded.Info, onProperties)
        InspectorBtn("Pin / Unpin", Icons.Rounded.PushPin, onPin)
        if (canModify) {
            InspectorBtn("Rename", Icons.Rounded.DriveFileRenameOutline, onRename)
            Spacer(Modifier.height(4.dp))
            Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(containerColor = palette.dangerRed.copy(alpha = 0.14f)), modifier = Modifier.fillMaxWidth().height(34.dp), contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.Rounded.Delete, null, tint = palette.dangerRed, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                Text(if (node.source == StorageSource.TELEGRAM_DIV || !useRecycleBin) "Delete" else "Recycle Bin", color = palette.dangerRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InspectorInfoRow(label: String, value: String) {
    val palette = LocalFinderPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textSecondary, modifier = Modifier.width(62.dp))
        Text(value, fontSize = 11.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun InspectorBtn(label: String, icon: ImageVector, onClick: () -> Unit) {
    val palette = LocalFinderPalette.current
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(33.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = palette.textPrimary, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 11.5.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    Spacer(Modifier.height(5.dp))
}

@Composable
private fun BatchFileActionBar(source: StorageSource, selectedCount: Int, onCopy: () -> Unit, onCut: () -> Unit, onZip: () -> Unit, onRename: () -> Unit, onTransfer: () -> Unit, onShare: () -> Unit, onDelete: () -> Unit) {
    val palette = LocalFinderPalette.current
    val en = selectedCount > 0
    Surface(color = palette.toolbarBg, shadowElevation = 6.dp) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            BatchIconBtn(Icons.Rounded.ContentCopy, "Copy", en, palette.textPrimary, onCopy)
            BatchIconBtn(Icons.Rounded.ContentCut, "Move", en, palette.textPrimary, onCut)
            if (source == StorageSource.LOCAL || source == StorageSource.CATEGORY) {
                BatchIconBtn(Icons.Rounded.FolderZip, "ZIP", en, palette.textPrimary, onZip)
                BatchIconBtn(Icons.Rounded.DriveFileRenameOutline, "Rename", en, palette.textPrimary, onRename)
            }
            BatchIconBtn(if (source == StorageSource.TELEGRAM_DIV) Icons.Rounded.Download else Icons.Rounded.Upload, if (source == StorageSource.TELEGRAM_DIV) "Stage" else "Tg ÷", en, palette.accentBlue, onTransfer)
            BatchIconBtn(Icons.Rounded.Share, "Share", en, palette.textPrimary, onShare)
            BatchIconBtn(Icons.Rounded.Delete, "Delete", en, palette.dangerRed, onDelete)
        }
    }
}

@Composable
private fun BatchIconBtn(icon: ImageVector, label: String, enabled: Boolean, tint: Color, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else 0.35f
    Column(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 10.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, label, tint = tint.copy(alpha = alpha), modifier = Modifier.size(20.dp))
        Text(label, fontSize = 10.sp, color = tint.copy(alpha = alpha), maxLines = 1)
    }
}

@Composable
private fun NodeActionSheetContent(
    node: FileNode, isPinned: Boolean, canModify: Boolean, hasHostedPrint: Boolean, useRecycleBin: Boolean,
    onClose: () -> Unit, onOpen: () -> Unit, onOpenMobi: () -> Unit, onOpenWithChooser: () -> Unit,
    onOpenGeminiApp: () -> Unit, onOpenGeminiWeb: () -> Unit, onPrintEmbedded: () -> Unit, onPrintHosted: () -> Unit,
    onSendToStaging: () -> Unit, onUploadToTelegram: () -> Unit, onShare: () -> Unit, onCompress: () -> Unit,
    onExtract: () -> Unit, onProperties: () -> Unit, onPin: () -> Unit, onCopy: () -> Unit, onCut: () -> Unit,
    onRename: () -> Unit, onMultiSelect: () -> Unit, onDelete: () -> Unit
) {
    val palette = LocalFinderPalette.current
    val accent = fileAccentColor(node, palette.folderBlue)

    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 28.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(nodeIcon(node), null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(node.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val loc = if (node.source == StorageSource.TELEGRAM_DIV) "Telegram ÷" else "Local"
                Text("$loc · ${node.kindLabel} · ${if (node.isDir) "Folder" else Formatters.bytes(node.sizeBytes)}", fontSize = 11.sp, color = palette.textSecondary)
            }
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close", tint = palette.textSecondary) }
        }
        HorizontalDivider(color = palette.divider)
        SheetRow(Icons.Rounded.FolderOpen, if (node.isDir) "Open Folder" else "Open", palette.accentBlue, onOpen)
        if (!node.isDir) {
            if (node.isOfficeDoc || node.isPdf || node.extension in setOf("txt", "md", "rtf", "csv")) SheetRow(Icons.Rounded.Edit, "Open with MobiOffice", palette.textPrimary, onOpenMobi)
            SheetRow(Icons.Rounded.OpenInNew, "Open with… (Choose App)", palette.textPrimary, onOpenWithChooser)
            if (node.isGeminiFriendly) {
                SheetRow(Icons.Rounded.AutoAwesome, "Open with Gemini", palette.accentBlue, onOpenGeminiApp)
                SheetRow(Icons.Rounded.OpenInBrowser, "Stage & Open Gemini Web", palette.textSecondary, onOpenGeminiWeb)
            }
            if (node.isPrintable) {
                SheetRow(Icons.Rounded.Print, "Print Tool (In-App)", palette.accentBlue, onPrintEmbedded)
                if (hasHostedPrint) SheetRow(Icons.Rounded.Launch, "Stage & Open Hosted Print URL", palette.accentBlue, onPrintHosted)
            }
            if (node.isZipArchive && node.source != StorageSource.TELEGRAM_DIV) SheetRow(Icons.Rounded.Unarchive, "Extract ZIP Here", Color(0xFF5D4037), onExtract)
            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 4.dp))
            if (node.source == StorageSource.TELEGRAM_DIV) {
                SheetRow(Icons.Rounded.Download, "Save to Staging", palette.accentBlue, onSendToStaging)
            } else {
                SheetRow(Icons.Rounded.Upload, "Upload to Telegram ÷", palette.accentBlue, onUploadToTelegram)
                SheetRow(Icons.Rounded.FolderZip, "Compress to ZIP", Color(0xFF5D4037), onCompress)
            }
            SheetRow(Icons.Rounded.Share, "Share…", palette.textPrimary, onShare)
        } else if (node.source != StorageSource.TELEGRAM_DIV) {
            SheetRow(Icons.Rounded.FolderZip, "Compress Folder to ZIP", Color(0xFF5D4037), onCompress)
        }
        HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 4.dp))
        SheetRow(Icons.Rounded.Info, "Properties", palette.textPrimary, onProperties)
        SheetRow(Icons.Rounded.PushPin, if (isPinned) "Unpin from Favorites" else "Pin to Favorites", if (isPinned) palette.accentBlue else palette.textPrimary, onPin)
        SheetRow(Icons.Rounded.CheckBox, "Select Multiple Items", palette.textPrimary, onMultiSelect)
        if (canModify) {
            SheetRow(Icons.Rounded.ContentCopy, "Copy", palette.textPrimary, onCopy)
            SheetRow(Icons.Rounded.ContentCut, "Move (Cut)", palette.textPrimary, onCut)
            SheetRow(Icons.Rounded.DriveFileRenameOutline, "Rename", palette.textPrimary, onRename)
            HorizontalDivider(color = palette.divider, modifier = Modifier.padding(vertical = 4.dp))
            val delLabel = if (node.source == StorageSource.TELEGRAM_DIV || !useRecycleBin) "Delete Permanently" else "Move to Recycle Bin"
            SheetRow(Icons.Rounded.Delete, delLabel, palette.dangerRed, onDelete)
        }
    }
}

@Composable
private fun SheetRow(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(14.dp))
        Text(label, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = if (tint == LocalFinderPalette.current.dangerRed) tint else LocalFinderPalette.current.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PinnedListView(pinnedItems: List<PinnedItem>, onOpenPinned: (PinnedItem) -> Unit, onMovePin: (PinnedItem, Int) -> Unit, onUnpin: (PinnedItem) -> Unit) {
    val palette = LocalFinderPalette.current
    if (pinnedItems.isEmpty()) {
        EmptyStateBlock(Icons.Rounded.PushPin, "No pinned favorites yet", "Long-press any folder or file to pin it here.", null) {}
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(pinnedItems, key = { it.id }) { pin ->
            val idx = pinnedItems.indexOf(pin)
            Card(colors = CardDefaults.cardColors(containerColor = palette.canvasBg), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().border(1.dp, palette.divider, RoundedCornerShape(12.dp)).clickable { onOpenPinned(pin) }) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (pin.isDir) Icons.Rounded.Folder else Icons.Rounded.Description, null, tint = palette.folderBlue, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pin.label, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${if (pin.source == StorageSource.TELEGRAM_DIV) "Telegram ÷" else "Local"} · ${pin.path}", fontSize = 11.sp, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (idx > 0) IconButton(onClick = { onMovePin(pin, -1) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Rounded.ArrowUpward, "Up", tint = palette.textSecondary, modifier = Modifier.size(17.dp)) }
                    if (idx < pinnedItems.lastIndex) IconButton(onClick = { onMovePin(pin, 1) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Rounded.ArrowDownward, "Down", tint = palette.textSecondary, modifier = Modifier.size(17.dp)) }
                    IconButton(onClick = { onUnpin(pin) }, modifier = Modifier.size(30.dp)) { Icon(Icons.Rounded.DeleteOutline, "Unpin", tint = palette.dangerRed, modifier = Modifier.size(17.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ToolsDashboardView(
    config: HubConfig, tgConfig: TelegramVaultConfig, dirtyEdits: List<PendingEdit>, trashCount: Int,
    onOpenPrintEmbedded: () -> Unit, onOpenPrintHosted: () -> Unit, onLaunchMobi: () -> Unit, onLaunchGemini: () -> Unit,
    onOpenStaging: () -> Unit, onOpenPrintQueue: () -> Unit, onOpenRecycleBin: () -> Unit, onOpenAnalyzer: () -> Unit,
    onOpenApps: () -> Unit, onConfigureTelegram: () -> Unit, onToggleTheme: () -> Unit, onOpenSettings: () -> Unit,
    onSyncPendingEdit: (PendingEdit) -> Unit, onDismissPendingEdit: (PendingEdit) -> Unit
) {
    val palette = LocalFinderPalette.current
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (dirtyEdits.isNotEmpty()) {
            item { Text("Pending Telegram ÷ Sync (${dirtyEdits.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.accentBlue) }
            items(dirtyEdits, key = { it.localFilePath }) { edit ->
                Card(colors = CardDefaults.cardColors(containerColor = palette.selectionSoftBg), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(edit.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text("Target: ${edit.remoteDivPath}", fontSize = 11.sp, color = palette.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onSyncPendingEdit(edit) }, modifier = Modifier.height(32.dp)) { Text("Push Changes", fontSize = 11.5.sp) }
                            OutlinedButton(onClick = { onDismissPendingEdit(edit) }, modifier = Modifier.height(32.dp)) { Text("Discard", fontSize = 11.5.sp) }
                        }
                    }
                }
            }
        }
        item { ToolRowCard("Telegram ÷ Channel Setup", if (tgConfig.isConfigured) "Root: ${tgConfig.rootPrefix} · Channel: ${tgConfig.channelId}" else "Not configured", Icons.Rounded.CloudDone, palette.accentBlue, onConfigureTelegram) }
        item { ToolRowCard(if (palette.isDark) "Switch to Light Theme" else "Switch to Dark Theme", "Current mode: ${config.themeMode.label}", if (palette.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, palette.accentBlue, onToggleTheme) }
        item { ToolRowCard("Print Preprocessor (In-App)", "Preview & print documents/images", Icons.Rounded.Print, palette.accentBlue, onOpenPrintEmbedded) }
        if (config.printPortalUrl.isNotBlank()) item { ToolRowCard("Hosted Print URL", config.printPortalUrl, Icons.Rounded.OpenInBrowser, palette.accentBlue, onOpenPrintHosted) }
        item { ToolRowCard("MobiOffice", "Launch local Android Office suite", Icons.Rounded.Edit, Color(0xFF2B6CB0), onLaunchMobi) }
        item { ToolRowCard("Gemini", "Launch Gemini app or web interface", Icons.Rounded.AutoAwesome, palette.accentBlue, onLaunchGemini) }
        item { ToolRowCard("Storage Analyzer & Duplicates", "Category sizes, top 50 largest & SHA-256 duplicates", Icons.Rounded.Analytics, Color(0xFF00897B), onOpenAnalyzer) }
        item { ToolRowCard("Recycle Bin ($trashCount)", "Restore or permanently delete local files", Icons.Rounded.DeleteOutline, palette.dangerRed, onOpenRecycleBin) }
        item { ToolRowCard("Installed Apps Manager", "Backup APKs to Downloads/App-Backups/, inspect or uninstall", Icons.Rounded.Android, palette.successGreen, onOpenApps) }
        item { ToolRowCard("Downloads / Staging", "Offline edits & Gemini attachments tray", Icons.Rounded.Folder, palette.folderBlue, onOpenStaging) }
        item { ToolRowCard("Downloads / Print-Queue", "Exported print-ready files", Icons.Rounded.PictureAsPdf, Color(0xFFE53935), onOpenPrintQueue) }
        item { ToolRowCard("Settings", "Theme, Colour scheme, Recycle Bin, Hidden files", Icons.Rounded.Settings, palette.textSecondary, onOpenSettings) }
    }
}

@Composable
private fun ToolRowCard(title: String, subtitle: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    val palette = LocalFinderPalette.current
    Card(colors = CardDefaults.cardColors(containerColor = palette.canvasBg), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().border(1.dp, palette.divider, RoundedCornerShape(12.dp)).clickable(onClick = onClick)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text(subtitle, fontSize = 11.sp, color = palette.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = palette.textSecondary)
        }
    }
}

@Composable
private fun HubDrawerContent(
    tgConfig: TelegramVaultConfig, pinnedItems: List<PinnedItem>, currentLocation: LocationRef, config: HubConfig,
    onSelectLocation: (LocationRef) -> Unit, onOpenTelegramRoot: () -> Unit, onOpenTelegramSetup: () -> Unit,
    onSelectPin: (PinnedItem) -> Unit, onOpenRecycleBin: () -> Unit, onOpenAnalyzer: () -> Unit,
    onOpenApps: () -> Unit, onOpenPrintEmbedded: () -> Unit, onOpenPrintHosted: () -> Unit,
    onToggleTheme: () -> Unit, onOpenSettings: () -> Unit
) {
    val palette = LocalFinderPalette.current
    ModalDrawerSheet(drawerContainerColor = palette.sidebarBg, modifier = Modifier.width(288.dp)) {
        Column(modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(palette.accentBlue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Folder, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Telegram ÷ Cloud", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(if (tgConfig.isConfigured) tgConfig.rootPrefix else "Setup required", fontSize = 11.sp, color = palette.textSecondary)
                }
                IconButton(onClick = onToggleTheme, modifier = Modifier.size(34.dp)) {
                    Icon(if (palette.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Toggle Theme", tint = palette.textPrimary)
                }
            }
            Spacer(Modifier.height(8.dp))
            DrawerHeader("FAVORITES")
            pinnedItems.forEach { pin -> DrawerItem(pin.label, Icons.Rounded.PushPin, palette.accentBlue, false) { onSelectPin(pin) } }
            Spacer(Modifier.height(10.dp))
            DrawerHeader("TELEGRAM ÷")
            DrawerItem("Browse ${tgConfig.rootPrefix} (÷)", Icons.Rounded.CloudDone, palette.accentBlue, currentLocation.source == StorageSource.TELEGRAM_DIV, onOpenTelegramRoot)
            DrawerItem("Bot & Channel Setup", Icons.Rounded.Edit, palette.textSecondary, false, onOpenTelegramSetup)
            Spacer(Modifier.height(10.dp))
            DrawerHeader("LOCATIONS")
            listOf(
                Triple("Downloads", Icons.Rounded.Download, LocalRepository.downloadsDir.absolutePath),
                Triple("Documents", Icons.Rounded.Description, LocalRepository.documentsDir.absolutePath),
                Triple("Pictures", Icons.Rounded.PhotoLibrary, LocalRepository.picturesDir.absolutePath),
                Triple("Internal Storage", Icons.Rounded.Computer, LocalRepository.internalRoot.absolutePath)
            ).forEach { (lbl, icon, path) ->
                val sel = currentLocation.source == StorageSource.LOCAL && currentLocation.path.trimEnd('/') == path.trimEnd('/')
                DrawerItem(lbl, icon, palette.folderBlue, sel) { onSelectLocation(LocationRef(StorageSource.LOCAL, path)) }
            }
            Spacer(Modifier.height(10.dp))
            DrawerHeader("TOOLS")
            DrawerItem("Storage Analyzer", Icons.Rounded.Analytics, Color(0xFF00897B), false, onOpenAnalyzer)
            DrawerItem("Recycle Bin", Icons.Rounded.DeleteOutline, palette.dangerRed, false, onOpenRecycleBin)
            DrawerItem("Installed Apps", Icons.Rounded.Android, palette.successGreen, false, onOpenApps)
            DrawerItem("Print Tool (In-App)", Icons.Rounded.Print, palette.accentBlue, false, onOpenPrintEmbedded)
            if (config.printPortalUrl.isNotBlank()) DrawerItem("Hosted Print URL", Icons.Rounded.OpenInBrowser, palette.accentBlue, false, onOpenPrintHosted)
            DrawerItem("Settings", Icons.Rounded.Settings, palette.textSecondary, false, onOpenSettings)
        }
    }
}

@Composable
private fun DrawerHeader(text: String) {
    Text(text, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = LocalFinderPalette.current.textSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
private fun DrawerItem(label: String, icon: ImageVector, tint: Color, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalFinderPalette.current
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(if (selected) palette.selectionSoftBg else Color.Transparent).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (selected) palette.accentBlue else tint, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) palette.accentBlue else palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun EmptyStateBlock(icon: ImageVector, title: String, subtitle: String, actionLabel: String?, onAction: () -> Unit) {
    val palette = LocalFinderPalette.current
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = palette.textSecondary.copy(alpha = 0.45f), modifier = Modifier.size(54.dp)); Spacer(Modifier.height(10.dp))
        Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, textAlign = TextAlign.Center); Spacer(Modifier.height(5.dp))
        Text(subtitle, fontSize = 12.5.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null) { Spacer(Modifier.height(14.dp)); Button(onClick = onAction) { Text(actionLabel) } }
    }
}

@Composable
private fun NameInputDialog(title: String, initialValue: String, confirmLabel: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        modifier = Modifier.imePadding(), onDismissRequest = onDismiss, title = { Text(title) },
        text = { OutlinedTextField(text, { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { Button(onClick = { onConfirm(text.trim()) }, enabled = text.isNotBlank()) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun nodeIcon(node: FileNode): ImageVector {
    return when {
        node.isDir -> Icons.Rounded.Folder
        node.isPdf -> Icons.Rounded.PictureAsPdf
        node.extension in setOf("xls", "xlsx", "csv", "ods") -> Icons.Rounded.TableChart
        node.extension in setOf("ppt", "pptx", "odp") -> Icons.Rounded.Slideshow
        node.extension in setOf("doc", "docx", "rtf", "odt", "txt", "md") -> Icons.Rounded.Description
        node.isImage -> Icons.Rounded.Image
        node.isVideo -> Icons.Rounded.VideoFile
        node.isAudio -> Icons.Rounded.AudioFile
        node.isAnyArchive -> Icons.Rounded.FolderZip
        node.isApk -> Icons.Rounded.Android
        else -> Icons.Rounded.InsertDriveFile
    }
}
