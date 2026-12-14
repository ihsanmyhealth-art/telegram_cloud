package com.ihsanmyhealth.telegramcloud

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private fun photoMatchesQuery(item: PhotoItem, query: String, favoriteKeys: Set<String>): Boolean {
    val q = query.trim().lowercase(Locale.ROOT)
    if (q.isEmpty()) return true
    if (item.name.lowercase(Locale.ROOT).contains(q)) return true
    if (item.bucketName.lowercase(Locale.ROOT).contains(q)) return true
    if (item.cameraModel.lowercase(Locale.ROOT).contains(q)) return true
    val dayStr = Formatters.photoDayGroup(item.dateTakenMs).lowercase(Locale.ROOT)
    val monthStr = Formatters.monthLabel(item.dateTakenMs).lowercase(Locale.ROOT)
    val fullDateStr = Formatters.fullDate(item.dateTakenMs).lowercase(Locale.ROOT)
    if (dayStr.contains(q) || monthStr.contains(q) || fullDateStr.contains(q)) return true
    if (q == "video" && item.isVideo) return true
    if ((q == "photo" || q == "image") && !item.isVideo) return true
    if ((q == "favorite" || q == "fav" || q == "starred") && item.favoriteKey in favoriteKeys) return true
    if ((q == "gps" || q == "map" || q == "location") && item.hasGps) return true
    return false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoHubScreen(
    devicePhotos: List<PhotoItem>,
    cloudPhotos: List<PhotoItem>,
    tgConfigured: Boolean,
    cloudPhotoPath: String,
    cloudPhotoFolders: List<FileNode>,
    favoritePhotoKeys: Set<String>,
    gridColumns: Int,
    searchQuery: String,
    hasMediaPermission: Boolean,
    hasMediaLocationPermission: Boolean,
    isLoadingDevice: Boolean,
    isLoadingCloud: Boolean,
    isScanningGeo: Boolean,
    geoScanProgress: String,
    mapLayerStyle: MapLayerStyle,
    onRequestMediaPermission: () -> Unit,
    onRequestMediaLocationPermission: () -> Unit,
    onRefreshDevice: () -> Unit,
    onRescanGeo: () -> Unit,
    onMapLayerChange: (MapLayerStyle) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onToggleFavorite: (PhotoItem) -> Unit,
    onOpenCloudFolder: (FileNode) -> Unit,
    onCloudFolderUp: () -> Unit,
    onRefreshCloud: () -> Unit,
    onSharePhotos: (List<PhotoItem>) -> Unit,
    onUploadPhotosToCloud: (List<PhotoItem>) -> Unit,
    onZipPhotos: (List<PhotoItem>) -> Unit,
    onDeletePhotos: (List<PhotoItem>) -> Unit,
    onOpenInPrintTool: (PhotoItem) -> Unit,
    onOpenInGemini: (PhotoItem) -> Unit,
    onOpenWithExternal: (PhotoItem) -> Unit,
    onFavoriteBatch: (List<PhotoItem>) -> Unit,
    onOpenTelegramSetup: () -> Unit
) {
    val palette = LocalFinderPalette.current
    var subTab by remember { mutableStateOf(PhotoSubTab.TIMELINE) }
    var filter by remember { mutableStateOf(PhotoFilter.ALL) }
    var activeAlbumName by remember { mutableStateOf<String?>(null) }

    var multiSelect by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var viewerItems by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var viewerStartIndex by remember { mutableIntStateOf(0) }
    var showViewer by remember { mutableStateOf(false) }

    val filteredDevice = remember(devicePhotos, filter, searchQuery, favoritePhotoKeys) {
        val byFilter = when (filter) {
            PhotoFilter.ALL -> devicePhotos
            PhotoFilter.PHOTOS -> devicePhotos.filter { !it.isVideo }
            PhotoFilter.VIDEOS -> devicePhotos.filter { it.isVideo }
            PhotoFilter.CAMERA -> devicePhotos.filter {
                it.bucketName.contains("camera", ignoreCase = true) ||
                    it.localPath.contains("/DCIM/Camera", ignoreCase = true)
            }
            PhotoFilter.SCREENSHOTS -> devicePhotos.filter {
                it.bucketName.contains("screenshot", ignoreCase = true) ||
                    it.name.contains("screenshot", ignoreCase = true)
            }
        }
        val bySearch = if (searchQuery.isBlank()) byFilter else byFilter.filter { photoMatchesQuery(it, searchQuery, favoritePhotoKeys) }
        bySearch.sortedByDescending { it.dateTakenMs }
    }

    val filteredCloud = remember(cloudPhotos, searchQuery, favoritePhotoKeys) {
        val base = if (searchQuery.isBlank()) cloudPhotos else cloudPhotos.filter { photoMatchesQuery(it, searchQuery, favoritePhotoKeys) }
        base.sortedByDescending { it.dateTakenMs }
    }

    val albums = remember(devicePhotos, searchQuery, favoritePhotoKeys) {
        val source = if (searchQuery.isBlank()) devicePhotos else devicePhotos.filter { photoMatchesQuery(it, searchQuery, favoritePhotoKeys) }
        MediaStoreRepository.groupAlbums(source)
    }

    val favorites = remember(devicePhotos, cloudPhotos, favoritePhotoKeys, searchQuery) {
        (devicePhotos + cloudPhotos)
            .filter { it.favoriteKey in favoritePhotoKeys }
            .filter { photoMatchesQuery(it, searchQuery, favoritePhotoKeys) }
            .sortedByDescending { it.dateTakenMs }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvasBg)
    ) {
        val isTabletWidth = maxWidth >= 600.dp
        val effectiveCols = remember(gridColumns, isTabletWidth, maxWidth) {
            if (isTabletWidth) (maxWidth.value / 130f).toInt().coerceIn(4, 8)
            else gridColumns.coerceIn(3, 5)
        }

        Column(Modifier.fillMaxSize()) {
            val tabs = listOf(
                PhotoSubTab.TIMELINE to "Timeline",
                PhotoSubTab.ALBUMS to "Albums",
                PhotoSubTab.MAP to "Map",
                PhotoSubTab.FAVORITES to "Favorites",
                PhotoSubTab.CLOUD to "Telegram ÷"
            )
            val selIdx = tabs.indexOfFirst { it.first == subTab }.coerceAtLeast(0)
            if (isTabletWidth) {
                PrimaryTabRow(selectedTabIndex = selIdx, containerColor = palette.toolbarBg, contentColor = palette.accentBlue) {
                    tabs.forEach { (tab, title) ->
                        Tab(
                            selected = subTab == tab,
                            onClick = {
                                subTab = tab; activeAlbumName = null; multiSelect = false; selectedIds = emptySet()
                            },
                            text = { Text(title, fontSize = 12.5.sp, fontWeight = if (subTab == tab) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1) }
                        )
                    }
                }
            } else {
                PrimaryScrollableTabRow(selectedTabIndex = selIdx, containerColor = palette.toolbarBg, contentColor = palette.accentBlue, edgePadding = 8.dp) {
                    tabs.forEach { (tab, title) ->
                        Tab(
                            selected = subTab == tab,
                            onClick = {
                                subTab = tab; activeAlbumName = null; multiSelect = false; selectedIds = emptySet()
                            },
                            text = { Text(title, fontSize = 12.5.sp, fontWeight = if (subTab == tab) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1) }
                        )
                    }
                }
            }

            if (isLoadingDevice || isLoadingCloud) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp), color = palette.accentBlue, trackColor = Color.Transparent)
            }

            if (multiSelect) {
                val activeSource = when (subTab) {
                    PhotoSubTab.TIMELINE -> filteredDevice
                    PhotoSubTab.ALBUMS -> albums.firstOrNull { it.name == activeAlbumName }?.items.orEmpty()
                    PhotoSubTab.MAP -> filteredDevice.filter { it.hasGps }
                    PhotoSubTab.FAVORITES -> favorites
                    PhotoSubTab.CLOUD -> filteredCloud
                }
                val selectedItems = activeSource.filter { it.id in selectedIds }
                Surface(color = palette.selectionSoftBg, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { multiSelect = false; selectedIds = emptySet() }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, "Cancel", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                        }
                        Text("${selectedItems.size}", fontWeight = FontWeight.SemiBold, color = palette.accentBlue, modifier = Modifier.padding(end = 6.dp))
                        Spacer(Modifier.weight(1f))
                        IconButton(enabled = selectedItems.isNotEmpty(), onClick = {
                            onFavoriteBatch(selectedItems); multiSelect = false; selectedIds = emptySet()
                        }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Favorite, "Favorite", tint = Color(0xFFE11D48), modifier = Modifier.size(19.dp))
                        }
                        IconButton(enabled = selectedItems.isNotEmpty(), onClick = {
                            onSharePhotos(selectedItems); multiSelect = false; selectedIds = emptySet()
                        }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Share, "Share", tint = palette.textPrimary, modifier = Modifier.size(19.dp))
                        }
                        if (subTab != PhotoSubTab.CLOUD) {
                            IconButton(enabled = selectedItems.isNotEmpty(), onClick = {
                                onUploadPhotosToCloud(selectedItems); multiSelect = false; selectedIds = emptySet()
                            }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.CloudUpload, "Backup", tint = palette.accentBlue, modifier = Modifier.size(19.dp))
                            }
                            IconButton(enabled = selectedItems.isNotEmpty(), onClick = {
                                onZipPhotos(selectedItems); multiSelect = false; selectedIds = emptySet()
                            }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.FolderZip, "ZIP", tint = palette.textPrimary, modifier = Modifier.size(19.dp))
                            }
                        }
                        IconButton(enabled = selectedItems.isNotEmpty(), onClick = {
                            onDeletePhotos(selectedItems); multiSelect = false; selectedIds = emptySet()
                        }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = palette.dangerRed, modifier = Modifier.size(19.dp))
                        }
                    }
                }
                HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
            }

            if (subTab != PhotoSubTab.CLOUD && !hasMediaPermission) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.accentBlue.copy(alpha = 0.6f), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Allow Photo & Video Access", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("Grant media permission to browse your device timeline, albums, map locations, and EXIF info.", fontSize = 13.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRequestMediaPermission) { Text("Grant Access") }
                }
            } else {
                when (subTab) {
                    PhotoSubTab.TIMELINE -> {
                        TimelineGridView(
                            items = filteredDevice,
                            filter = filter,
                            gridColumns = effectiveCols,
                            isTabletWidth = isTabletWidth,
                            favoriteKeys = favoritePhotoKeys,
                            multiSelect = multiSelect,
                            selectedIds = selectedIds,
                            searchQuery = searchQuery,
                            onFilterChange = { filter = it },
                            onCycleColumns = { onGridColumnsChange(if (gridColumns == 3) 4 else if (gridColumns == 4) 5 else 3) },
                            onRefresh = onRefreshDevice,
                            onItemTap = { item, list ->
                                if (multiSelect) selectedIds = if (item.id in selectedIds) selectedIds - item.id else selectedIds + item.id
                                else { viewerItems = list; viewerStartIndex = list.indexOfFirst { it.id == item.id }.coerceAtLeast(0); showViewer = true }
                            },
                            onItemLongPress = { item -> multiSelect = true; selectedIds = selectedIds + item.id }
                        )
                    }
                    PhotoSubTab.ALBUMS -> {
                        val album = albums.firstOrNull { it.name == activeAlbumName }
                        if (album == null) {
                            AlbumsGridView(albums = albums, onSelectAlbum = { activeAlbumName = it.name })
                        } else {
                            Column(Modifier.fillMaxSize()) {
                                Row(modifier = Modifier.fillMaxWidth().background(palette.toolbarBg).padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { activeAlbumName = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Albums", tint = palette.textPrimary) }
                                    Text("${album.name} (${album.count})", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = palette.textPrimary)
                                }
                                SimplePhotoGrid(
                                    items = album.items, gridColumns = effectiveCols, favoriteKeys = favoritePhotoKeys,
                                    multiSelect = multiSelect, selectedIds = selectedIds, emptyTitle = "No items in album",
                                    onItemTap = { item ->
                                        if (multiSelect) selectedIds = if (item.id in selectedIds) selectedIds - item.id else selectedIds + item.id
                                        else { viewerItems = album.items; viewerStartIndex = album.items.indexOfFirst { it.id == item.id }.coerceAtLeast(0); showViewer = true }
                                    },
                                    onItemLongPress = { item -> multiSelect = true; selectedIds = selectedIds + item.id }
                                )
                            }
                        }
                    }
                    PhotoSubTab.MAP -> {
                        PhotoMapView(
                            allPhotos = filteredDevice, mapLayerStyle = mapLayerStyle, isScanningGeo = isScanningGeo,
                            geoScanProgress = geoScanProgress, hasMediaLocationPermission = hasMediaLocationPermission,
                            onMapLayerChange = onMapLayerChange, onRequestMediaLocation = onRequestMediaLocationPermission,
                            onRescanGeo = onRescanGeo,
                            onOpenViewer = { list, idx -> viewerItems = list; viewerStartIndex = idx.coerceIn(0, (list.size - 1).coerceAtLeast(0)); showViewer = true },
                            onSharePhoto = { onSharePhotos(listOf(it)) }, onPrintPhoto = onOpenInPrintTool
                        )
                    }
                    PhotoSubTab.FAVORITES -> {
                        SimplePhotoGrid(
                            items = favorites, gridColumns = effectiveCols, favoriteKeys = favoritePhotoKeys,
                            multiSelect = multiSelect, selectedIds = selectedIds,
                            emptyTitle = if (searchQuery.isNotBlank()) "No favorites matching \"$searchQuery\"." else "No favorite photos yet.",
                            onItemTap = { item ->
                                if (multiSelect) selectedIds = if (item.id in selectedIds) selectedIds - item.id else selectedIds + item.id
                                else { viewerItems = favorites; viewerStartIndex = favorites.indexOfFirst { it.id == item.id }.coerceAtLeast(0); showViewer = true }
                            },
                            onItemLongPress = { item -> multiSelect = true; selectedIds = selectedIds + item.id }
                        )
                    }
                    PhotoSubTab.CLOUD -> {
                        TelegramPhotosView(
                            tgConfigured = tgConfigured, currentPath = cloudPhotoPath, folders = cloudPhotoFolders,
                            photos = filteredCloud, gridColumns = effectiveCols, favoriteKeys = favoritePhotoKeys,
                            multiSelect = multiSelect, selectedIds = selectedIds,
                            onOpenFolder = onOpenCloudFolder, onFolderUp = onCloudFolderUp, onRefresh = onRefreshCloud,
                            onOpenTelegramSetup = onOpenTelegramSetup,
                            onItemTap = { item ->
                                if (multiSelect) selectedIds = if (item.id in selectedIds) selectedIds - item.id else selectedIds + item.id
                                else { viewerItems = filteredCloud; viewerStartIndex = filteredCloud.indexOfFirst { it.id == item.id }.coerceAtLeast(0); showViewer = true }
                            },
                            onItemLongPress = { item -> multiSelect = true; selectedIds = selectedIds + item.id }
                        )
                    }
                }
            }
        }
    }

    if (showViewer && viewerItems.isNotEmpty()) {
        FullscreenPhotoViewerDialog(
            items = viewerItems, initialIndex = viewerStartIndex.coerceIn(0, viewerItems.lastIndex),
            favoriteKeys = favoritePhotoKeys, onDismiss = { showViewer = false },
            onToggleFavorite = onToggleFavorite, onShare = { onSharePhotos(listOf(it)) },
            onUpload = { onUploadPhotosToCloud(listOf(it)) },
            onDelete = { item ->
                onDeletePhotos(listOf(item))
                val remaining = viewerItems.filterNot { it.id == item.id }
                if (remaining.isEmpty()) showViewer = false else viewerItems = remaining
            },
            onPrint = onOpenInPrintTool, onGemini = onOpenInGemini, onOpenWith = onOpenWithExternal
        )
    }
}

private sealed class TimelineCell {
    data class DayHeader(val label: String, val count: Int) : TimelineCell()
    data class Media(val item: PhotoItem) : TimelineCell()
}

@Composable
private fun TimelineGridView(
    items: List<PhotoItem>, filter: PhotoFilter, gridColumns: Int, isTabletWidth: Boolean,
    favoriteKeys: Set<String>, multiSelect: Boolean, selectedIds: Set<String>, searchQuery: String,
    onFilterChange: (PhotoFilter) -> Unit, onCycleColumns: () -> Unit, onRefresh: () -> Unit,
    onItemTap: (PhotoItem, List<PhotoItem>) -> Unit, onItemLongPress: (PhotoItem) -> Unit
) {
    val palette = LocalFinderPalette.current
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val cells = remember(items) {
        val list = mutableListOf<TimelineCell>()
        items.groupBy { Formatters.photoDayGroup(it.dateTakenMs) }.forEach { (dayLabel, dayItems) ->
            list += TimelineCell.DayHeader(dayLabel, dayItems.size)
            dayItems.forEach { list += TimelineCell.Media(it) }
        }
        list
    }

    val monthTargets = remember(cells) {
        val seen = linkedMapOf<String, Int>()
        cells.forEachIndexed { idx, cell ->
            if (cell is TimelineCell.Media) {
                val month = Formatters.monthLabel(cell.item.dateTakenMs)
                if (month !in seen) seen[month] = (idx - 1).coerceAtLeast(0)
            }
        }
        seen.entries.toList().take(24)
    }

    Column(Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().background(palette.toolbarBg).padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    PhotoFilter.ALL to "All", PhotoFilter.PHOTOS to "Photos", PhotoFilter.VIDEOS to "Videos",
                    PhotoFilter.CAMERA to "Camera", PhotoFilter.SCREENSHOTS to "Screenshots"
                ).forEach { (f, lbl) ->
                    FilterChip(
                        selected = filter == f, onClick = { onFilterChange(f) },
                        label = { Text(lbl, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.selectionSoftBg, selectedLabelColor = palette.accentBlue),
                        modifier = Modifier.height(30.dp)
                    )
                }
            }
            if (!isTabletWidth) {
                IconButton(onClick = onCycleColumns, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.GridView, "Columns ($gridColumns)", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onRefresh, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Refresh, "Refresh", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            }
        }

        if (monthTargets.size > 1) {
            Row(modifier = Modifier.fillMaxWidth().background(palette.sidebarBg).horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                monthTargets.forEach { (label, targetIndex) ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(palette.canvasBg)
                            .border(0.6.dp, palette.divider, RoundedCornerShape(12.dp))
                            .clickable { scope.launch { gridState.animateScrollToItem(targetIndex) } }
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) { Text(label, fontSize = 10.5.sp, color = palette.textSecondary) }
                }
            }
        }
        HorizontalDivider(color = palette.divider, thickness = 0.6.dp)

        if (cells.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (searchQuery.isNotBlank()) "No photos matching \"$searchQuery\"." else "No photos match this filter.", color = palette.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
            }
        } else {
            LazyVerticalGrid(
                state = gridState, columns = GridCells.Fixed(gridColumns),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                cells.forEachIndexed { idx, cell ->
                    when (cell) {
                        is TimelineCell.DayHeader -> item(key = "hdr_${cell.label}_$idx", span = { GridItemSpan(maxLineSpan) }) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(cell.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                Text("${cell.count}", fontSize = 11.sp, color = palette.textSecondary)
                            }
                        }
                        is TimelineCell.Media -> item(key = cell.item.id) {
                            PhotoGridTile(
                                item = cell.item, isFavorite = cell.item.favoriteKey in favoriteKeys,
                                multiSelect = multiSelect, selected = cell.item.id in selectedIds,
                                onTap = { onItemTap(cell.item, items) }, onLongPress = { onItemLongPress(cell.item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumsGridView(albums: List<PhotoAlbum>, onSelectAlbum: (PhotoAlbum) -> Unit) {
    val palette = LocalFinderPalette.current
    if (albums.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No albums found.", color = palette.textSecondary, fontSize = 13.sp) }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp), contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(albums, key = { it.name }) { album ->
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onSelectAlbum(album) }) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(palette.sidebarBg)) {
                    CoilPhotoImage(item = album.cover, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.height(5.dp))
                Text(album.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${album.count} items", fontSize = 11.sp, color = palette.textSecondary)
            }
        }
    }
}

@Composable
private fun TelegramPhotosView(
    tgConfigured: Boolean, currentPath: String, folders: List<FileNode>, photos: List<PhotoItem>,
    gridColumns: Int, favoriteKeys: Set<String>, multiSelect: Boolean, selectedIds: Set<String>,
    onOpenFolder: (FileNode) -> Unit, onFolderUp: () -> Unit, onRefresh: () -> Unit,
    onOpenTelegramSetup: () -> Unit, onItemTap: (PhotoItem) -> Unit, onItemLongPress: (PhotoItem) -> Unit
) {
    val palette = LocalFinderPalette.current
    if (!tgConfigured) {
        Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Cloud, null, tint = palette.accentBlue.copy(alpha = 0.6f), modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(12.dp))
            Text("Telegram ÷ Channel Not Configured", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text("Set your Bot Token and Private Channel ID to browse photos stored under ÷ paths.", fontSize = 12.5.sp, color = palette.textSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onOpenTelegramSetup) { Text("Configure Telegram ÷") }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().background(palette.toolbarBg).padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFolderUp, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Up", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            }
            Text(currentPath.ifBlank { "drihsan" }, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Refresh, "Refresh", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            }
        }
        HorizontalDivider(color = palette.divider, thickness = 0.6.dp)

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns), contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (folders.isNotEmpty()) {
                item(key = "hdr_tg_folders", span = { GridItemSpan(maxLineSpan) }) {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        folders.forEach { f ->
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(palette.sidebarBg)
                                    .border(0.6.dp, palette.divider, RoundedCornerShape(8.dp)).clickable { onOpenFolder(f) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Folder, null, tint = palette.folderBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(f.name, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1)
                            }
                        }
                    }
                }
            }
            if (photos.isEmpty()) {
                item(key = "empty_tg_photos", span = { GridItemSpan(maxLineSpan) }) {
                    Box(modifier = Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) {
                        Text("No cached/image items in this ÷ folder. Tap a ÷ subfolder or refresh.", color = palette.textSecondary, fontSize = 12.5.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(photos, key = { it.id }) { item ->
                    PhotoGridTile(
                        item = item, isFavorite = item.favoriteKey in favoriteKeys,
                        multiSelect = multiSelect, selected = item.id in selectedIds,
                        onTap = { onItemTap(item) }, onLongPress = { onItemLongPress(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SimplePhotoGrid(
    items: List<PhotoItem>, gridColumns: Int, favoriteKeys: Set<String>, multiSelect: Boolean,
    selectedIds: Set<String>, emptyTitle: String, onItemTap: (PhotoItem) -> Unit, onItemLongPress: (PhotoItem) -> Unit
) {
    val palette = LocalFinderPalette.current
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(emptyTitle, color = palette.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns), contentPadding = PaddingValues(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { item ->
            PhotoGridTile(
                item = item, isFavorite = item.favoriteKey in favoriteKeys,
                multiSelect = multiSelect, selected = item.id in selectedIds,
                onTap = { onItemTap(item) }, onLongPress = { onItemLongPress(item) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoGridTile(
    item: PhotoItem, isFavorite: Boolean, multiSelect: Boolean, selected: Boolean,
    onTap: () -> Unit, onLongPress: () -> Unit
) {
    val palette = LocalFinderPalette.current
    Box(
        modifier = Modifier.aspectRatio(1f).background(palette.sidebarBg)
            .border(width = if (selected) 2.5.dp else 0.dp, color = if (selected) palette.accentBlue else Color.Transparent)
            .combinedClickable(onClick = onTap, onLongClick = onLongPress)
    ) {
        CoilPhotoImage(item = item, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().padding(if (selected) 3.dp else 0.dp))
        if (item.isVideo) {
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.62f)).padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Videocam, null, tint = Color.White, modifier = Modifier.size(11.dp))
                if (item.durationMs > 0L) {
                    Spacer(Modifier.width(3.dp))
                    Text(Formatters.duration(item.durationMs), color = Color.White, fontSize = 9.5.sp)
                }
            }
        }
        if (item.hasGps && !multiSelect) {
            Icon(Icons.Rounded.LocationOn, "Geotagged", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).size(14.dp))
        }
        if (isFavorite && !multiSelect) {
            Icon(Icons.Rounded.Favorite, "Favorite", tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(5.dp).size(15.dp))
        }
        if (multiSelect) {
            Icon(
                if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                tint = if (selected) palette.accentBlue else Color.White,
                modifier = Modifier.align(Alignment.TopStart).padding(5.dp).size(21.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
private fun CoilPhotoImage(item: PhotoItem, contentScale: ContentScale, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val model = remember(item.id, item.remoteUrl, item.contentUri, item.localPath) {
        val data: Any? = when {
            item.localPath.isNotBlank() && File(item.localPath).exists() -> File(item.localPath)
            item.contentUri != null -> item.contentUri
            item.remoteUrl.isNotBlank() -> item.remoteUrl
            else -> null
        }
        ImageRequest.Builder(context).data(data).crossfade(true).build()
    }
    AsyncImage(model = model, contentDescription = item.name, contentScale = contentScale, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullscreenPhotoViewerDialog(
    items: List<PhotoItem>, initialIndex: Int, favoriteKeys: Set<String>,
    onDismiss: () -> Unit, onToggleFavorite: (PhotoItem) -> Unit, onShare: (PhotoItem) -> Unit,
    onUpload: (PhotoItem) -> Unit, onDelete: (PhotoItem) -> Unit, onPrint: (PhotoItem) -> Unit,
    onGemini: (PhotoItem) -> Unit, onOpenWith: (PhotoItem) -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { items.size })
    var overlaysVisible by remember { mutableStateOf(true) }
    var rotationDeg by remember { mutableFloatStateOf(0f) }
    var isZoomed by remember { mutableStateOf(false) }
    var slideshowActive by remember { mutableStateOf(false) }
    var showExifSheet by remember { mutableStateOf(false) }
    var exifInfo by remember { mutableStateOf<PhotoExifInfo?>(null) }

    val currentItem = items.getOrNull(pagerState.currentPage) ?: items.first()

    LaunchedEffect(pagerState.currentPage) { rotationDeg = 0f; isZoomed = false }
    LaunchedEffect(slideshowActive, pagerState.currentPage, items.size) {
        if (slideshowActive && items.size > 1) {
            delay(3000L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }
    LaunchedEffect(showExifSheet, currentItem.id) {
        if (showExifSheet) exifInfo = withContext(Dispatchers.IO) { MediaStoreRepository.readExif(context, currentItem) }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(state = pagerState, userScrollEnabled = !isZoomed, modifier = Modifier.fillMaxSize()) { pageIndex ->
                ZoomablePhotoPage(
                    item = items[pageIndex],
                    rotationDeg = if (pageIndex == pagerState.currentPage) rotationDeg else 0f,
                    onTap = { overlaysVisible = !overlaysVisible },
                    onZoomChanged = { zoomed -> if (pageIndex == pagerState.currentPage) isZoomed = zoomed }
                )
            }
            if (currentItem.isVideo && overlaysVisible) {
                Box(modifier = Modifier.align(Alignment.Center).size(64.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)).clickable { onOpenWith(currentItem) }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayArrow, "Play Video", tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }
            if (overlaysVisible) {
                Row(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)))
                        .statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Close", tint = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text(currentItem.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${pagerState.currentPage + 1}/${items.size} · ${Formatters.photoDayGroup(currentItem.dateTakenMs)}", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { rotationDeg = (rotationDeg + 90f) % 360f }) { Icon(Icons.Rounded.RotateRight, "Rotate", tint = Color.White) }
                    IconButton(onClick = { slideshowActive = !slideshowActive }) { Icon(if (slideshowActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Slideshow", tint = Color.White) }
                    IconButton(onClick = { showExifSheet = true }) { Icon(Icons.Rounded.Info, "EXIF Info", tint = Color.White) }
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                        .navigationBarsPadding().padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val isFav = currentItem.favoriteKey in favoriteKeys
                    ViewerActionBtn(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Fav", if (isFav) Color(0xFFFF4D6D) else Color.White) { onToggleFavorite(currentItem) }
                    ViewerActionBtn(Icons.Rounded.Share, "Share", Color.White) { onShare(currentItem) }
                    if (!currentItem.isRemote) ViewerActionBtn(Icons.Rounded.CloudUpload, "Backup", Color.White) { onUpload(currentItem) }
                    if (!currentItem.isVideo) {
                        ViewerActionBtn(Icons.Rounded.Print, "Print", Color.White) { onPrint(currentItem) }
                        ViewerActionBtn(Icons.Rounded.AutoAwesome, "Gemini", Color(0xFF7CB8FF)) { onGemini(currentItem) }
                    }
                    ViewerActionBtn(Icons.Rounded.OpenInNew, "Open…", Color.White) { onOpenWith(currentItem) }
                    ViewerActionBtn(Icons.Rounded.Delete, "Delete", Color(0xFFFF6B6B)) { onDelete(currentItem) }
                }
            }
        }
    }

    if (showExifSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { showExifSheet = false }, sheetState = sheetState) {
            val info = exifInfo
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Photo Details & EXIF", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                HorizontalDivider()
                if (info == null) Text("Reading metadata…", fontSize = 13.sp)
                else {
                    ExifRow("File", info.fileName); ExifRow("Date Created", info.dateTaken); ExifRow("Dimensions", info.dimensions)
                    ExifRow("Size", info.sizeText); ExifRow("Camera", info.camera); ExifRow("Exposure", info.lensSettings); ExifRow("Path", info.path)
                    if (info.latitude != null && info.longitude != null) {
                        ExifRow("GPS", "${info.latitude}, ${info.longitude}")
                        Button(onClick = { ActionRouter.openInMaps(context, info.latitude, info.longitude) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.LocationOn, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Open in Maps")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomablePhotoPage(item: PhotoItem, rotationDeg: Float, onTap: () -> Unit, onZoomChanged: (Boolean) -> Unit) {
    var scale by remember(item.id) { mutableFloatStateOf(1f) }
    var offset by remember(item.id) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize(1080, 1920)) }
    LaunchedEffect(scale) { onZoomChanged(scale > 1.05f) }
    Box(
        modifier = Modifier.fillMaxSize().onSizeChanged { containerSize = it }
            .pointerInput(item.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { if (scale > 1.2f) { scale = 1f; offset = Offset.Zero } else scale = 2.5f }
                )
            }
            .pointerInput(item.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2 || scale > 1.05f) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
                            scale = nextScale
                            val maxX = ((containerSize.width * (nextScale - 1f)) / 2f).coerceAtLeast(0f)
                            val maxY = ((containerSize.height * (nextScale - 1f)) / 2f).coerceAtLeast(0f)
                            offset = if (nextScale > 1.05f) Offset((offset.x + panChange.x).coerceIn(-maxX, maxX), (offset.y + panChange.y).coerceIn(-maxY, maxY)) else Offset.Zero
                            if (pointerCount >= 2 || scale > 1.05f) event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        CoilPhotoImage(
            item = item, contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale; scaleY = scale; translationX = offset.x; translationY = offset.y; rotationZ = rotationDeg
            }
        )
    }
}

@Composable
private fun ViewerActionBtn(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun ExifRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(92.dp))
        Text(value, fontSize = 12.sp, modifier = Modifier.weight(1f))
    }
}
