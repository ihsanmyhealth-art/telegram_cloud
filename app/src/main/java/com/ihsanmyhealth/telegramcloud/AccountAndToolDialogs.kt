package com.ihsanmyhealth.telegramcloud

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
private fun SecretOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var revealed by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (revealed) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { revealed = !revealed }) {
                Icon(
                    if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (revealed) "Hide" else "Show",
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        modifier = modifier
    )
}

@Composable
fun TelegramVaultSetupDialog(
    initial: TelegramVaultConfig,
    onDismiss: () -> Unit,
    onSave: (TelegramVaultConfig) -> Unit
) {
    val palette = LocalFinderPalette.current
    var botToken by remember(initial) { mutableStateOf(initial.botToken) }
    var channelId by remember(initial) { mutableStateOf(initial.channelId) }
    var rootPrefix by remember(initial) { mutableStateOf(initial.rootPrefix.ifBlank { "drihsan" }) }
    var apiIdStr by remember(initial) { mutableStateOf(if (initial.apiId != 0) initial.apiId.toString() else "") }
    var apiHash by remember(initial) { mutableStateOf(initial.apiHash) }

    AlertDialog(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        title = { Text("Telegram ÷ Channel Setup") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecretOutlinedField(
                    value = botToken,
                    onValueChange = { botToken = it },
                    label = "Bot Token (from @BotFather)"
                )
                OutlinedTextField(
                    value = channelId,
                    onValueChange = { channelId = it },
                    label = { Text("Private Channel ID (e.g. -100...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rootPrefix,
                    onValueChange = { rootPrefix = it },
                    label = { Text("Root ÷ Prefix (default: drihsan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apiIdStr,
                    onValueChange = { apiIdStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Optional Telegram API ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SecretOutlinedField(
                    value = apiHash,
                    onValueChange = { apiHash = it },
                    label = "Optional Telegram API Hash"
                )
                Text(
                    "Files store virtual paths using ÷ in message captions (e.g. drihsan÷Personal÷Career÷file.pdf). Make sure your bot is an Admin in the private channel.",
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    TelegramVaultConfig(
                        botToken = botToken.trim(),
                        channelId = channelId.trim(),
                        rootPrefix = TelegramDivRepository.sanitizeSegment(rootPrefix).ifBlank { "drihsan" },
                        apiId = apiIdStr.toIntOrNull() ?: 0,
                        apiHash = apiHash.trim()
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleBinSheet(
    entries: List<TrashEntry>,
    onDismiss: () -> Unit,
    onRestore: (TrashEntry) -> Unit,
    onDeleteForever: (TrashEntry) -> Unit,
    onEmptyAll: () -> Unit
) {
    val palette = LocalFinderPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = palette.canvasBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Recycle Bin (${entries.size})", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (entries.isNotEmpty()) {
                    TextButton(onClick = onEmptyAll) {
                        Text("Empty Bin", color = palette.dangerRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            HorizontalDivider(color = palette.divider)
            if (entries.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("Recycle Bin is empty.", color = palette.textSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.height(380.dp)) {
                    items(entries, key = { it.trashId }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (entry.isDir) Icons.Rounded.Folder else Icons.Rounded.Description,
                                null,
                                tint = palette.folderBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.fileName, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${Formatters.bytes(entry.sizeBytes)} · ${Formatters.date(entry.deletedAtMs)}",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                            IconButton(onClick = { onRestore(entry) }) {
                                Icon(Icons.Rounded.RestoreFromTrash, "Restore", tint = palette.accentBlue)
                            }
                            IconButton(onClick = { onDeleteForever(entry) }) {
                                Icon(Icons.Rounded.DeleteForever, "Delete forever", tint = palette.dangerRed)
                            }
                        }
                        HorizontalDivider(color = palette.divider.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageAnalyzerSheet(
    report: StorageAnalysisReport?,
    isScanning: Boolean,
    onRescan: () -> Unit,
    onDeleteFile: (FileNode) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalFinderPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = palette.canvasBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Storage Analyzer", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = onRescan, enabled = !isScanning) { Text("Rescan") }
            }
            if (isScanning || report == null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 24.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Text("Scanning storage & SHA-256 duplicates…", fontSize = 13.sp, color = palette.textSecondary)
                }
            } else {
                val frac = if (report.totalBytes > 0L) (report.usedBytes.toFloat() / report.totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { frac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = palette.accentBlue,
                    trackColor = palette.sidebarBg
                )
                Text(
                    "${Formatters.bytes(report.usedBytes)} used of ${Formatters.bytes(report.totalBytes)} · ${Formatters.bytes(report.freeBytes)} free · ${report.scannedCount} files",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary
                )

                Text("Categories", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                report.categories.forEach { cat ->
                    val catFrac = if (report.usedBytes > 0L) (cat.bytes.toFloat() / report.usedBytes.toFloat()).coerceIn(0f, 1f) else 0f
                    Column {
                        Row(Modifier.fillMaxWidth()) {
                            Text("${cat.category.label} (${cat.count})", fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text(Formatters.bytes(cat.bytes), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        LinearProgressIndicator(
                            progress = { catFrac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = palette.folderBlue,
                            trackColor = palette.sidebarBg
                        )
                    }
                }

                HorizontalDivider(color = palette.divider)
                Text("Duplicate Files (${report.duplicateGroups.size} groups)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                if (report.duplicateGroups.isEmpty()) {
                    Text("No exact duplicates detected.", fontSize = 12.sp, color = palette.textSecondary)
                } else {
                    report.duplicateGroups.take(10).forEach { grp ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.sidebarBg)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "${grp.files.size} copies · ${Formatters.bytes(grp.sizeEach)} each · #${grp.hashShort}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accentBlue
                            )
                            grp.files.forEachIndexed { idx, f ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        f.path.removePrefix(LocalRepository.internalRoot.absolutePath),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (idx > 0) {
                                        IconButton(onClick = { onDeleteFile(f) }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Rounded.Delete, "Delete duplicate", tint = palette.dangerRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.divider)
                Text("Largest Files (Top 15)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                report.largestFiles.take(15).forEach { f ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(f.name, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(Formatters.bytes(f.sizeBytes), fontSize = 11.sp, color = palette.textSecondary)
                        }
                        IconButton(onClick = { onDeleteFile(f) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Delete, "Delete", tint = palette.dangerRed, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstalledAppsSheet(
    apps: List<InstalledAppInfo>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onBackupApk: (InstalledAppInfo) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalFinderPalette.current
    var showSystem by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered = remember(apps, showSystem, search) {
        apps.filter { (showSystem || !it.isSystem) && (search.isBlank() || it.appName.contains(search, true) || it.packageName.contains(search, true)) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = palette.canvasBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Installed Apps (${filtered.size})", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                FilterChip(selected = showSystem, onClick = { showSystem = !showSystem }, label = { Text("System", fontSize = 11.sp) })
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search apps…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.height(400.dp)) {
                    items(filtered, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bmp = app.icon
                            if (bmp != null) {
                                Image(bitmap = bmp.asImageBitmap(), contentDescription = app.appName, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)))
                            } else {
                                Icon(Icons.Rounded.Android, null, tint = palette.successGreen, modifier = Modifier.size(36.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.appName, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "v${app.versionName} · ${Formatters.bytes(app.apkSizeBytes)}",
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = { onBackupApk(app) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Backup, "Backup APK", tint = palette.accentBlue, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { ActionRouter.openAppInfo(context, app.packageName) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Info, "App Info", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                            }
                            if (!app.isSystem) {
                                IconButton(onClick = { ActionRouter.uninstallApp(context, app.packageName) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Delete, "Uninstall", tint = palette.dangerRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        HorizontalDivider(color = palette.divider.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun BatchRenameDialog(
    items: List<FileNode>,
    onDismiss: () -> Unit,
    onApply: (prefix: String, suffix: String, findText: String, replaceText: String, addNumber: Boolean) -> Unit
) {
    var prefix by remember { mutableStateOf("") }
    var suffix by remember { mutableStateOf("") }
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var addNumber by remember { mutableStateOf(true) }

    val preview = items.firstOrNull()?.let { node ->
        val base = if (node.isDir) node.name else node.name.substringBeforeLast('.')
        val ext = if (node.isDir || !node.name.contains('.')) "" else ".${node.name.substringAfterLast('.')}"
        val replaced = if (findText.isNotEmpty()) base.replace(findText, replaceText) else base
        "$prefix$replaced$suffix${if (addNumber) "_01" else ""}$ext"
    }.orEmpty()

    AlertDialog(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        title = { Text("Batch Rename (${items.size} items)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(suffix, { suffix = it }, label = { Text("Suffix") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(findText, { findText = it }, label = { Text("Find Text") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(replaceText, { replaceText = it }, label = { Text("Replace With") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { addNumber = !addNumber }) {
                    Checkbox(checked = addNumber, onCheckedChange = { addNumber = it })
                    Text("Append sequential number (_01, _02…)", fontSize = 12.sp)
                }
                Text("Preview: $preview", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = LocalFinderPalette.current.accentBlue)
            }
        },
        confirmButton = {
            Button(onClick = { onApply(prefix, suffix, findText, replaceText, addNumber) }) { Text("Rename All") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FilePropertiesDialog(
    node: FileNode,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalFinderPalette.current
    var md5 by remember(node.id) { mutableStateOf("") }
    var sha256 by remember(node.id) { mutableStateOf("") }
    var computing by remember(node.id) { mutableStateOf(false) }

    LaunchedEffect(node.id) {
        if (node.source == StorageSource.LOCAL && !node.isDir && node.sizeBytes <= 200L * 1024L * 1024L) {
            computing = true
            val f = File(node.path)
            withContext(Dispatchers.IO) {
                md5 = runCatching { LocalRepository.checksum(f, "MD5") }.getOrDefault("Error")
                sha256 = runCatching { LocalRepository.checksum(f, "SHA-256") }.getOrDefault("Error")
            }
            computing = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Properties") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                PropRow("Name", node.name)
                PropRow("Type", node.kindLabel)
                PropRow("Size", if (node.isDir) "Folder" else "${Formatters.bytes(node.sizeBytes)} (${node.sizeBytes} B)")
                PropRow("Modified", Formatters.fullDate(node.lastModifiedMs))
                PropRow("Location", if (node.source == StorageSource.TELEGRAM_DIV) "Telegram ÷ Channel" else "Local Storage")
                PropRow("Path", node.path)
                if (node.telegramMessageId > 0L) PropRow("Msg ID", node.telegramMessageId.toString())
                if (node.eTag.isNotBlank()) PropRow("Unique ID", node.eTag)
                if (computing) {
                    Text("Calculating checksums…", fontSize = 11.sp, color = palette.textSecondary)
                } else if (md5.isNotBlank()) {
                    HorizontalDivider()
                    PropRow("MD5", md5)
                    PropRow("SHA-256", sha256)
                    TextButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("sha256", sha256))
                        Toast.makeText(context, "SHA-256 copied", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy SHA-256", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun PropRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(74.dp))
        Text(value, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
fun MobileSettingsDialog(
    config: HubConfig,
    tgConfig: TelegramVaultConfig,
    onDismiss: () -> Unit,
    onSave: (HubConfig) -> Unit,
    onOpenTelegramSetup: () -> Unit
) {
    var printUrl by remember(config) { mutableStateOf(config.printPortalUrl) }
    var printMode by remember(config) { mutableStateOf(config.printMode) }
    var accentStyle by remember(config) { mutableStateOf(config.accentStyle) }
    var themeMode by remember(config) { mutableStateOf(config.themeMode) }
    var useRecycleBin by remember(config) { mutableStateOf(config.useRecycleBin) }
    var showHidden by remember(config) { mutableStateOf(config.showHiddenFiles) }
    var defaultDivFolder by remember(config) { mutableStateOf(config.defaultUploadFolderPath) }

    AlertDialog(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        title = { Text("Settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Appearance", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeMode.values().forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { themeMode = mode },
                            leadingIcon = if (themeMode == mode) ({ Icon(Icons.Rounded.Check, null, Modifier.size(14.dp)) }) else null,
                            label = { Text(mode.label, fontSize = 11.5.sp) }
                        )
                    }
                }
                Text("Colour Scheme", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = accentStyle == AccentStyle.FINDER_BLUE,
                        onClick = { accentStyle = AccentStyle.FINDER_BLUE },
                        leadingIcon = if (accentStyle == AccentStyle.FINDER_BLUE) ({ Icon(Icons.Rounded.Check, null, Modifier.size(14.dp)) }) else null,
                        label = { Text("Finder Blue") }
                    )
                    FilterChip(
                        selected = accentStyle == AccentStyle.TEAL,
                        onClick = { accentStyle = AccentStyle.TEAL },
                        leadingIcon = if (accentStyle == AccentStyle.TEAL) ({ Icon(Icons.Rounded.Check, null, Modifier.size(14.dp)) }) else null,
                        label = { Text("Teal") }
                    )
                }

                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Use Recycle Bin for local deletes", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                    Switch(checked = useRecycleBin, onCheckedChange = { useRecycleBin = it })
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Show hidden files (.dotfiles)", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                    Switch(checked = showHidden, onCheckedChange = { showHidden = it })
                }

                HorizontalDivider()
                Text("Telegram ÷ Channel", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (tgConfig.isConfigured) "Channel: ${tgConfig.channelId} · Prefix: ${tgConfig.rootPrefix}"
                    else "Not configured yet",
                    fontSize = 11.5.sp,
                    color = LocalFinderPalette.current.textSecondary
                )
                OutlinedTextField(
                    value = defaultDivFolder,
                    onValueChange = { defaultDivFolder = it },
                    label = { Text("Default Upload ÷ Folder") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = onOpenTelegramSetup) {
                    Text("Configure Bot Token & Channel")
                }

                HorizontalDivider()
                Text("Print Preprocessor Mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { printMode = PrintMode.EMBEDDED }
                ) {
                    RadioButton(selected = printMode == PrintMode.EMBEDDED, onClick = { printMode = PrintMode.EMBEDDED })
                    Text("In-App Tool (Auto-loads file)", fontSize = 12.sp)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { printMode = PrintMode.HOSTED }
                ) {
                    RadioButton(selected = printMode == PrintMode.HOSTED, onClick = { printMode = PrintMode.HOSTED })
                    Text("Hosted Link in Browser", fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = printUrl,
                    onValueChange = { printUrl = it },
                    label = { Text("Hosted Print Portal URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    config.copy(
                        printPortalUrl = printUrl.trim(),
                        printMode = printMode,
                        accentStyle = accentStyle,
                        themeMode = themeMode,
                        useRecycleBin = useRecycleBin,
                        showHiddenFiles = showHidden,
                        defaultUploadFolderPath = TelegramDivRepository.normalizeDivPath(defaultDivFolder, tgConfig.rootPrefix)
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun StatusDetailDialog(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    onOpenTelegramSetup: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalFinderPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            if (isError) Icon(Icons.Rounded.Warning, null, tint = palette.dangerRed)
            else Icon(Icons.Rounded.Info, null, tint = palette.accentBlue)
        },
        title = { Text(if (isError) "Error Details" else "Status Details") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(message, fontSize = 12.5.sp, color = palette.textPrimary)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("status", message))
                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                }) { Text("Copy") }
                Button(onClick = onDismiss) { Text("OK") }
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss(); onOpenTelegramSetup() }) {
                Text("Telegram Setup")
            }
        }
    )
}
