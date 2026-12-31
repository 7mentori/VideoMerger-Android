package com.videomerger.tablet.ui

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.DocumentsContract
import android.app.Activity.RESULT_OK
import android.net.Uri
import androidx.compose.ui.graphics.Color as Palette
import androidx.compose.foundation.shape.RoundedCornerShape as Rounded
import androidx.compose.foundation.BorderStroke as Stroke
import androidx.compose.material3.Shapes as AppShapes
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.videomerger.tablet.model.shootingOrder
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.videomerger.tablet.app.feedbackCounts
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.ui.state.ToggleableState
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videomerger.tablet.BuildConfig
import com.videomerger.tablet.app.MainViewModel
import com.videomerger.tablet.model.DailyGroup
import com.videomerger.tablet.model.DateOrder
import com.videomerger.tablet.media.mergeIssue
import com.videomerger.tablet.model.MergeMode
import com.videomerger.tablet.model.ResultStatus
import com.videomerger.tablet.model.RunUiState
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.service.MergeForegroundService
import com.videomerger.tablet.service.MergeRuntime
import com.videomerger.tablet.util.Formatters
import com.videomerger.tablet.util.StorageSpace
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MainTab(val title: String) {
    OVERVIEW("總覽"), DAILY("每日合併"), CUSTOM("自訂合併"), SETTINGS("設定")
}

@Composable
fun VideoMergerApp(viewModel: MainViewModel) {
    CompositionLocalProvider(LocalThumbnails provides viewModel.thumbnails) {
        MergerContent(viewModel)
    }
}

@Composable
private fun MergerContent(viewModel: MainViewModel) {
    val context = LocalContext.current
    val dark by viewModel.darkTheme.collectAsStateWithLifecycle()
    val sourceUri by viewModel.sourceUri.collectAsStateWithLifecycle()
    val sourceName by viewModel.sourceName.collectAsStateWithLifecycle()
    val sourceAccessible by viewModel.sourceAccessible.collectAsStateWithLifecycle()
    val analysis by viewModel.analysis.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val selectedDates by viewModel.selectedDates.collectAsStateWithLifecycle()
	val selectedClipUris by viewModel.selectedClipUris.collectAsStateWithLifecycle()
	val scanProgressPercent by viewModel.scanProgressPercent.collectAsStateWithLifecycle()
	val scanScannedFiles by viewModel.scanScannedFiles.collectAsStateWithLifecycle()
	val scanTotalFiles by viewModel.scanTotalFiles.collectAsStateWithLifecycle()
    val customClips by viewModel.customClips.collectAsStateWithLifecycle()
    val customIssues by viewModel.customIssues.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val runState by MergeRuntime.state.collectAsState()
    var currentTab by rememberSaveable { mutableStateOf(MainTab.OVERVIEW) }
    val analyzeFromHome: () -> Unit = {
        currentTab = MainTab.DAILY
        if (!isAnalyzing) viewModel.analyzeDaily()
    }
    var showUnknownSpaceDialog by remember { mutableStateOf(false) }
    var showStopDialog by remember { mutableStateOf(false) }
    var showMessageDialog by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pendingConfirmationStart by remember { mutableStateOf<(() -> Unit)?>(null) }

    val sourcePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) viewModel.setSourceFolder(uri)
    }
    val customPicker = rememberLauncherForActivityResult(OpenMultipleVideoDocuments()) { uris ->
        if (uris.isNotEmpty()) viewModel.addCustomUris(uris)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pendingStart?.invoke()
        else viewModel.showMessage("需要允許通知，才能在合併期間顯示持續執行通知。請在系統設定中允許通知後再開始。")
        pendingStart = null
    }

    fun requestStart(action: (Boolean) -> MainViewModel.StartResult) {
        fun run(allowUnknownSpace: Boolean) {
            val result = action(allowUnknownSpace)
            when (result) {
                MainViewModel.StartResult.Started -> {
                    pendingConfirmationStart = null
                    showUnknownSpaceDialog = false
                }
                MainViewModel.StartResult.NeedsUnknownSpaceConfirmation -> {
                    pendingConfirmationStart = { run(true) }
                    showUnknownSpaceDialog = true
                }
                is MainViewModel.StartResult.Error -> viewModel.showMessage(result.message)
            }
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingStart = { run(false) }
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            run(false)
        }
    }

    LaunchedEffect(message) {
        if (message != null) showMessageDialog = true
    }
    LaunchedEffect(runState.finished, runState.mode, runState.results) {
        if (runState.finished && runState.mode == MergeMode.CUSTOM &&
            runState.results.isNotEmpty() && runState.results.all { it.status == ResultStatus.SUCCESS }) {
            viewModel.clearCustomList()
        }
    }

    val activity = context as? Activity
    DisposableEffect(runState.isRunning, activity) {
        if (runState.isRunning) activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

	val light = lightColorScheme(
        onBackground = Palette(0xFF112746), surfaceVariant = Palette(0xFFE4EFFF),
        surfaceContainer = Palette(0xFFF5F9FF), surfaceContainerHigh = Palette(0xFFEDF5FF),
        surfaceContainerHighest = Palette(0xFFE2EEFF), surfaceTint = Palette(0xFF155FD5),
        outlineVariant = Palette(0xFFD2E3FA), outline = Palette(0xFF607FA6),
		primary = androidx.compose.ui.graphics.Color(0xFF155FD5),
		onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
		primaryContainer = androidx.compose.ui.graphics.Color(0xFFDBEBFF),
		onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF103E83),
		secondary = androidx.compose.ui.graphics.Color(0xFF2061AC),
		onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
		secondaryContainer = androidx.compose.ui.graphics.Color(0xFF155FD5),
		onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
		background = androidx.compose.ui.graphics.Color(0xFFEFF6FF),
		surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
		surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
		onSurface = androidx.compose.ui.graphics.Color(0xFF112746),
		onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF506785),
		error = androidx.compose.ui.graphics.Color(0xFFBC343D)
	)
    val darkScheme = darkColorScheme(
        background = Palette(0xFF091727), surface = Palette(0xFF10243B),
        surfaceVariant = Palette(0xFF1A3653), primaryContainer = Palette(0xFF193F70),
        onPrimaryContainer = Palette(0xFFE1EFFF), secondaryContainer = Palette(0xFF2359A7),
        onSecondaryContainer = Palette.White, onPrimary = Palette(0xFF002D65),
        outlineVariant = Palette(0xFF244261),
        primary = androidx.compose.ui.graphics.Color(0xFFA9C8F4),
        secondary = androidx.compose.ui.graphics.Color(0xFFB9CBE3)
    )

    MaterialTheme(colorScheme = if (dark) darkScheme else light,
        shapes = AppShapes(small = Rounded(12.dp), medium = Rounded(16.dp), large = Rounded(22.dp))) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
				val availableHeight = this.maxHeight
                val wide = maxWidth >= 760.dp
                if (wide) {
                    Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        NavigationRail(
							containerColor = MaterialTheme.colorScheme.surface
						) {
                            Spacer(Modifier.height(24.dp))
                            MainTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { TabIcon(tab) },
                                    label = { Text(tab.title) }
                                )
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxSize()) {
                            if (runState.isRunning) {
								RunProgressCard(
									state = runState,
									compact = availableHeight < 760.dp,
									onStop = { showStopDialog = true }
								)
							}
                            MainTabContent(
                                tab = currentTab,
                                viewModel = viewModel,
                                sourceUri = sourceUri,
                                sourceName = sourceName,
                                sourceAccessible = sourceAccessible,
                                analysis = analysis,
                                isAnalyzing = isAnalyzing,
                                selectedDates = selectedDates,
								selectedClipUris = selectedClipUris,
								scanProgressPercent = scanProgressPercent,
								scanScannedFiles = scanScannedFiles,
								scanTotalFiles = scanTotalFiles,
                                customClips = customClips,
                                customIssues = customIssues,
                                isBusy = isBusy,
                                soundEnabled = soundEnabled,
                                vibrationEnabled = vibrationEnabled,
                                runState = runState,
                                onPickSource = { sourcePicker.launch(null) },
                                onAnalyze = analyzeFromHome,
                                onPickCustom = { customPicker.launch("video/mp4") },
                                onStartDaily = { requestStart { allow -> viewModel.startDailyMerge(allow) } },
                                onStartCustom = { fileName -> requestStart { allow -> viewModel.startCustomMerge(fileName, allow) } },
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Scaffold(
                        bottomBar = {
                            NavigationBar(
								containerColor = MaterialTheme.colorScheme.surface
							) {
                                MainTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { TabIcon(tab) },
                                        label = { Text(tab.title) }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Column(Modifier.fillMaxSize().padding(innerPadding)) {
                            if (runState.isRunning) {
								RunProgressCard(
									state = runState,
									compact = availableHeight < 760.dp,
									onStop = { showStopDialog = true }
								)
							}
                            MainTabContent(
                                tab = currentTab,
                                viewModel = viewModel,
                                sourceUri = sourceUri,
                                sourceName = sourceName,
                                sourceAccessible = sourceAccessible,
                                analysis = analysis,
                                isAnalyzing = isAnalyzing,
                                selectedDates = selectedDates,
								selectedClipUris = selectedClipUris,
								scanProgressPercent = scanProgressPercent,
								scanScannedFiles = scanScannedFiles,
								scanTotalFiles = scanTotalFiles,
                                customClips = customClips,
                                customIssues = customIssues,
                                isBusy = isBusy,
                                soundEnabled = soundEnabled,
                                vibrationEnabled = vibrationEnabled,
                                runState = runState,
                                onPickSource = { sourcePicker.launch(null) },
                                onAnalyze = analyzeFromHome,
                                onPickCustom = { customPicker.launch("video/mp4") },
                                onStartDaily = { requestStart { allow -> viewModel.startDailyMerge(allow) } },
                                onStartCustom = { fileName -> requestStart { allow -> viewModel.startCustomMerge(fileName, allow) } },
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUnknownSpaceDialog) {
        AlertDialog(
            onDismissRequest = { showUnknownSpaceDialog = false },
            title = { Text("無法確認剩餘空間") },
            text = { Text("系統目前無法可靠取得內部儲存空間剩餘容量。仍要開始合併嗎？") },
            confirmButton = {
                TextButton(onClick = {
                    showUnknownSpaceDialog = false
                    val action = pendingConfirmationStart
                    pendingConfirmationStart = null
                    action?.invoke()
                }) { Text("仍要開始") }
            },
            dismissButton = {
                TextButton(onClick = { showUnknownSpaceDialog = false; pendingConfirmationStart = null }) { Text("取消") }
            }
        )
    }

    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text("停止目前工作？") },
            text = { Text("系統會盡快停止讀取與寫入，並將目前尚未完成的輸出保留為「疑似未完成」。已完成的日期不受影響。") },
            confirmButton = {
                TextButton(onClick = {
                    showStopDialog = false
                    context.startService(Intent(context, MergeForegroundService::class.java).setAction(MergeForegroundService.ACTION_STOP))
                }) { Text("確認停止") }
            },
            dismissButton = { TextButton(onClick = { showStopDialog = false }) { Text("繼續合併") } }
        )
    }

    if (showMessageDialog && message != null) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false; viewModel.clearMessage() },
            title = { Text("訊息") },
            text = { Text(message.orEmpty()) },
            confirmButton = { TextButton(onClick = { showMessageDialog = false; viewModel.clearMessage() }) { Text("知道了") } }
        )
    }
}

@Composable
private fun TabIcon(tab: MainTab) {
    when (tab) {
        MainTab.OVERVIEW -> Icon(Icons.Default.Home, contentDescription = null)
        MainTab.DAILY -> Icon(Icons.Default.PlayArrow, contentDescription = null)
        MainTab.CUSTOM -> Icon(Icons.Default.FolderOpen, contentDescription = null)
        MainTab.SETTINGS -> Icon(Icons.Default.Settings, contentDescription = null)
    }
}

@Composable
private fun MainTabContent(
    tab: MainTab,
    viewModel: MainViewModel,
    sourceUri: Uri?,
    sourceName: String,
    sourceAccessible: Boolean,
    analysis: com.videomerger.tablet.model.DailyAnalysis?,
    isAnalyzing: Boolean,
    selectedDates: Set<String>,
	selectedClipUris: Set<String>,
	scanProgressPercent: Int?,
	scanScannedFiles: Int,
	scanTotalFiles: Int,
    customClips: List<VideoClip>,
    customIssues: List<String>,
    isBusy: Boolean,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    runState: RunUiState,
    onPickSource: () -> Unit,
    onAnalyze: () -> Unit,
    onPickCustom: () -> Unit,
    onStartDaily: () -> Unit,
    onStartCustom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (tab) {
        MainTab.OVERVIEW -> OverviewScreen(
            viewModel, sourceName, sourceUri, sourceAccessible, analysis, onPickSource, onAnalyze,
            isAnalyzing = isAnalyzing, busy = isBusy || runState.isRunning, modifier = modifier
        )
        MainTab.DAILY -> DailyScreen(
			viewModel = viewModel,
			analysis = analysis,
			isAnalyzing = isAnalyzing,
			selectedDates = selectedDates,
			selectedClipUris = selectedClipUris,
			scanProgressPercent = scanProgressPercent,
			scanScannedFiles = scanScannedFiles,
			scanTotalFiles = scanTotalFiles,
			runState = runState,
			onStart = onStartDaily,
			modifier = modifier
        )
        MainTab.CUSTOM -> CustomScreen(
            viewModel, customClips, customIssues, isBusy, runState, onPickCustom, onStartCustom, modifier
        )
        MainTab.SETTINGS -> SettingsScreen(
            viewModel, soundEnabled, vibrationEnabled, modifier
        )
    }
}

@Composable
private fun OverviewScreen(
    viewModel: MainViewModel,
    sourceName: String,
    sourceUri: Uri?,
    sourceAccessible: Boolean,
    analysis: com.videomerger.tablet.model.DailyAnalysis?,
    onPickSource: () -> Unit,
    onAnalyze: () -> Unit,
    isAnalyzing: Boolean,
    busy: Boolean,
    modifier: Modifier = Modifier
) {
    val free = StorageSpace.availableBytes()
    Column(modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeading("總覽", Icons.Default.Home)
        var showAccessDetails by rememberSaveable { mutableStateOf(false) }
        var outputAccessible by remember { mutableStateOf<Boolean?>(null) }
        LaunchedEffect(sourceUri, busy) {
            if (!busy) outputAccessible = withContext(Dispatchers.IO) { viewModel.outputFolderAccessible() }
        }
        val sourceCard: @Composable (Modifier) -> Unit = { cardModifier ->
            AppCard(cardModifier) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("來源資料夾", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(if (sourceUri == null) "尚未選擇來源資料夾" else sourceName, style = MaterialTheme.typography.bodyLarge)
                    Text("按下分析後，會前往每日合併顯示掃描進度。", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onPickSource, enabled = !busy && !isAnalyzing) {
                            Icon(Icons.Default.FolderOpen, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (sourceUri == null) "選擇來源資料夾" else "重新選擇來源資料夾")
                        }
                        Button(onClick = onAnalyze, enabled = isAnalyzing || (sourceUri != null && !busy)) {
                            Icon(if (analysis != null) Icons.Default.Refresh else Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text(when {
                                isAnalyzing -> "查看分析進度"
                                analysis != null -> "重新分析"
                                else -> "開始分析"
                            })
                        }
                    }
                }
            }
        }
        val accessCard: @Composable (Modifier) -> Unit = { cardModifier ->
            AppCard(cardModifier) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("存取狀態", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    StatusLine(when {
                        sourceUri == null -> "來源資料夾尚未設定"
                        sourceAccessible -> "來源資料夾可以存取"
                        else -> "來源無法存取，請重新連接或授權"
                    }, sourceAccessible)
                    when (outputAccessible) {
                        true -> StatusLine("輸出位置可查詢 · Movies/VideoMerger", true)
                        false -> StatusLine("無法確認輸出位置的存取狀態", false)
                        null -> Text("正在檢查輸出位置…", style = MaterialTheme.typography.bodySmall)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = viewModel::recheckSourceFolder,
                            enabled = sourceUri != null && !busy && !isAnalyzing) { Text("重新檢查來源資料夾") }
                        TextButton(onClick = { showAccessDetails = !showAccessDetails }) {
                            Text(if (showAccessDetails) "收合資訊" else "存取資訊")
                        }
                    }
                    if (showAccessDetails) Text(
                        "來源使用 Android 系統資料夾選擇器授予的持續讀取權限。輸出使用 MediaStore 寫入內部儲存空間的 Movies/VideoMerger。App 不要求廣泛儲存空間權限。",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 680.dp) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    sourceCard(Modifier.weight(1f).fillMaxHeight())
                    accessCard(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    sourceCard(Modifier.fillMaxWidth())
                    accessCard(Modifier.fillMaxWidth())
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("影片總數", analysis?.scannedFileCount?.toString() ?: "尚未分析", Modifier.weight(1f))
            MetricCard("日期總數", analysis?.groups?.size?.toString() ?: "尚未分析", Modifier.weight(1f))
        }
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("內部儲存空間", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(Formatters.bytes(free), style = MaterialTheme.typography.headlineSmall)
                Text("顯示平板內部儲存空間可用容量", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DailyScreen(
    viewModel: MainViewModel,
    analysis: com.videomerger.tablet.model.DailyAnalysis?,
    isAnalyzing: Boolean,
    selectedDates: Set<String>,
    selectedClipUris: Set<String>,
    scanProgressPercent: Int?,
    scanScannedFiles: Int,
    scanTotalFiles: Int,
    runState: RunUiState,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val groups = analysis?.groups.orEmpty()
    val abnormalFiles = analysis?.abnormalFiles.orEmpty()
    val selectedGroups = groups.filter { it.date.toString() in selectedDates }
    val selections = selectedGroups.associate { group ->
        group.date to group.clips.filter { it.uri.toString() in selectedClipUris }
    }
    val selectedClips = selections.values.flatten()
    val mismatch = selections.entries.firstOrNull { (_, clips) ->
        clips.map { it.outputSize }.distinct().size > 1
    }?.key
    val extraBytes = selections.values.maxOfOrNull { clips ->
        if (clips.any { it.turn != Turn.NONE }) clips.sumOf { it.sizeBytes.coerceAtLeast(0L) } else 0L
    } ?: 0L
    val selectedBytes = selectedClips.sumOf { it.sizeBytes.coerceAtLeast(0L) }
    val free = StorageSpace.availableBytes()
    val canFit = free == null || selectedBytes + extraBytes <= free

    var showAbnormal by rememberSaveable { mutableStateOf(false) }
    val gridDates = remember(isAnalyzing) { mutableStateMapOf<String, Boolean>() }
    val reorder = remember { ClipReorder() }
    var preview by remember { mutableStateOf<PreviewQueue?>(null) }
    preview?.let { PreviewPlayer(it, selectedClipUris, viewModel) { preview = null } }
    val expandedDates = remember(isAnalyzing) { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier.fillMaxSize().padding(horizontal = 18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScreenHeading("每日合併", Icons.Default.PlayArrow)

            OutlinedButton(
                onClick = { viewModel.analyzeDaily() },
                enabled = !isAnalyzing && !runState.isRunning
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Refresh, null)
                }
                Spacer(Modifier.width(6.dp))
                Text(if (analysis == null) "開始分析" else "重新分析")
            }
        }

        when {
            analysis == null && !isAnalyzing -> {
                EmptyState(
                    "尚未分析來源資料夾",
                    "按下「開始分析」後，App 才會掃描所選資料夾第一層的 MP4。"
                )
            }

            isAnalyzing -> {
                AppCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            if (scanTotalFiles < 0) {
                                "正在取得檔案清單……"
                            } else {
                                "正在掃描影片"
                            },
                            fontWeight = FontWeight.SemiBold
                        )

                        if (scanTotalFiles >= 0) {
                            LinearProgressIndicator(
                                progress = {
                                    (scanProgressPercent ?: 0) / 100f
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "$scanScannedFiles / $scanTotalFiles 個 MP4",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "${scanProgressPercent ?: 0}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text(
                            "正在檢查第一層資料夾中的 MP4，請保持 App 開啟。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {
                AppCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("已選 ${selectedGroups.size} / ${groups.size} 天", fontWeight = FontWeight.SemiBold)
                            Text("${selectedClips.size} 部", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text("預估 ${Formatters.bytes(selectedBytes)}", fontWeight = FontWeight.SemiBold)
                        }
                        Text("目前可用 ${Formatters.bytes(free)}   ·   輸出後預估剩餘 ${if (free == null) "未知" else Formatters.bytes(free - selectedBytes)}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        when {
                            selectedGroups.isEmpty() -> {
                                Text(
                                    "至少選取同一天兩部影片，才能合併。",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            mismatch != null -> Text(
                                "$mismatch 的影片方向或解析度不一致，請旋轉或取消勾選。", color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            !canFit -> {
                                Text(
                                    "儲存空間不足，無法開始合併。",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            free == null -> {
                                Text(
                                    "無法確認剩餘空間，開始前會再詢問是否繼續。",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onStart,
                    enabled = selectedGroups.isNotEmpty() && mismatch == null &&
                        canFit &&
                        !runState.isRunning,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("開始合併")
                }

                val dateOrder by viewModel.dateOrder.collectAsStateWithLifecycle()
                val displayedGroups = remember(groups, dateOrder) { dateOrder.arrange(groups) }
                val listState = rememberLazyListState()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "日期清單",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    val newestFirst = dateOrder == DateOrder.NEWEST_FIRST
                    OutlinedButton(
                        enabled = groups.size > 1 && !reorder.active,
                        onClick = {
                            viewModel.toggleDateOrder()
                            listState.requestScrollToItem(0)
                        }
                    ) {
                        Icon(
                            if (newestFirst) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                            contentDescription = if (newestFirst) "切換為最舊在前" else "切換為最新在前",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (newestFirst) "最新在前" else "最舊在前")
                    }
                }

                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val layout = GalleryLayout(maxWidth.value)
                    ReorderList(Modifier.fillMaxSize(), reorder, !runState.isRunning, viewModel::moveClip,
                        state = listState,
                        lastIndex = { date -> groups.first { it.date.toString() == date }.clips.lastIndex }) {
                        if (runState.finished && runState.mode == MergeMode.DAILY) {
                            item {
                                RunResultsCard(runState)
                            }
                        }

                        if (groups.none { it.validCount > 0 }) {
                            item {
                                Text(
                                    "沒有符合條件的影片",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        displayedGroups.forEach { group ->
                            val date = group.date.toString()
                            val expanded = expandedDates[date] == true
                            val grid = gridDates[date] ?: true
                            item(key = date) {
                                DailyGroupCard(
                                    group = group,
                                    grid = grid,
                                    onGrid = { gridDates[date] = it },
                                    restore = { viewModel.restoreOrder(date) },
                                    selectedClipUris = selectedClipUris,
                                    expanded = expanded,
                                    onDateToggle = { viewModel.setDateSelected(date, it) },
                                    onExpand = { expandedDates[date] = !expanded }
                                )
                            }
                            if (expanded) {
                                val ordered = reorder.ordered(date, group.clips)
                                if (grid) {
                                    galleryRows(ordered, date, layout, reorder,
                                        selected = selectedClipUris, toggle = viewModel::setClipSelected,
                                        open = { preview = PreviewQueue(group.clips, it, date) })
                                } else {
                                    itemsIndexed(ordered, key = { i, _ -> "$date-list-$i" }) { index, clip ->
                                        val uri = clip.uri.toString()
                                        DailyClipRow(clip, index, uri in selectedClipUris,
                                            modifier = reorder.cell(date, index, clip, false),
                                            open = { preview = PreviewQueue(group.clips, index, date) },
                                            onToggle = { viewModel.setClipSelected(uri, it) },
                                            onTurn = { viewModel.setTurn(clip.uri, it) })
                                    }
                                }
                            }
                        }

                        if (abnormalFiles.isNotEmpty()) {
                            item {
                                AppCard(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth().clickable {
                                                showAbnormal = !showAbnormal
                                            },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Warning,
                                                null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "異常 MP4（${abnormalFiles.size}）",
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                if (showAbnormal) Icons.Default.ExpandLess
                                                else Icons.Default.ExpandMore,
                                                null
                                            )
                                        }

                                        if (showAbnormal) {
                                            abnormalFiles.forEach { issue ->
                                                Divider(Modifier.padding(vertical = 6.dp))
                                                Text(
                                                    issue.name,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    issue.reason,
                                                    color = MaterialTheme.colorScheme.error,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGroupCard(
    grid: Boolean,
    onGrid: (Boolean) -> Unit,
    restore: () -> Unit,
    group: DailyGroup,
    selectedClipUris: Set<String>,
    expanded: Boolean,
    onDateToggle: (Boolean) -> Unit,
    onExpand: () -> Unit
) {
    val selectedClips = group.clips.filter {
        it.uri.toString() in selectedClipUris
    }
    val selectedBytes = selectedClips.sumOf {
        it.sizeBytes.coerceAtLeast(0L)
    }
    val selectionEnabled = true
	val selectedCount = selectedClips.size

	val dateSelectionState = when {
		selectedCount == 0 -> ToggleableState.Off
		group.clips.isNotEmpty() && selectedCount == group.clips.size -> ToggleableState.On
		else -> ToggleableState.Indeterminate
	}

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				TriStateCheckbox(
					state = dateSelectionState,
					onClick = {
						onDateToggle(selectedCount != group.clips.size)
					},
					enabled = selectionEnabled && group.clips.isNotEmpty()
				)

				Column(
					Modifier.weight(1f)
						.clickable(onClick = onExpand)
						.padding(vertical = 5.dp)
				) {
                    Text(
                        Formatters.date(group.date),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "已選 ${selectedClips.size} / ${group.validCount} 部・${Formatters.bytes(selectedBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (group.alreadyOutput) {
                    Text(
                        "已輸出",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.width(6.dp))
                }

                IconButton(onClick = onExpand) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess
                        else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "收合" else "展開"
                    )
                }
            }

            if (group.hasIneligibleFiles) {
                Text(
                    group.skipped.firstOrNull { it.name == "當日影片" }?.reason
                        ?: "當日影片 FPS 不一致，無法合併。",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (group.validCount < 2) {
                Text(
                    "有效影片不足兩部，無法合併。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            val portraits = group.clips.filter { it.displaySize.portrait }
            if (portraits.isNotEmpty()) {
                Text("直式影片 ${portraits.size} 部", color = MaterialTheme.colorScheme.primary)
            }
            if (selectedClips.any { it.turn != Turn.NONE }) {
                Text("旋轉時會重新編碼當天所選影片，請預留暫存空間。", style = MaterialTheme.typography.bodySmall)
            }
            if (expanded) {
                Divider(Modifier.padding(vertical = 6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("${group.validCount} 部", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    ModeSwitch(grid, onGrid)
                }
                val changed = remember(group.clips) { group.clips != group.clips.sortedWith(shootingOrder) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("輕點播放，長按可調整當天順序。", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = restore, enabled = changed) { Text("恢復時間排序") }
                }

                if (group.skipped.isNotEmpty()) {
                    Divider(Modifier.padding(vertical = 6.dp))

                    Text(
                        "略過的影片（${group.skipped.size}）",
                        fontWeight = FontWeight.Medium
                    )

                    group.skipped.forEach { issue ->
                        Column(Modifier.padding(vertical = 4.dp)) {
                            Text(
                                issue.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                issue.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Text(
                    "符合條件影片總大小：${Formatters.bytes(group.estimatedBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyClipRow(
    clip: VideoClip, index: Int, checked: Boolean, modifier: Modifier, open: () -> Unit,
    onToggle: (Boolean) -> Unit, onTurn: (Turn) -> Unit
) {
    Surface(onClick = open, modifier = modifier, shape = Rounded(14.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${index + 1}", color = MaterialTheme.colorScheme.primary)
                Checkbox(checked = checked, onCheckedChange = onToggle)
                Column(Modifier.weight(1f)) {
                    Text(clip.displayName, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                    val duration = if (clip.durationUs > 0L) Formatters.duration(clip.durationUs / 1000L) else "長度未知"
                    Text("${Formatters.bytes(clip.sizeBytes)}　$duration",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    var menuOpen by remember { mutableStateOf(false) }
                    TextButton(onClick = { menuOpen = true }) {
                        Text(if (clip.turn == Turn.NONE) "旋轉" else clip.turn.label)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        Turn.entries.forEach { turn ->
                            DropdownMenuItem(text = { Text(turn.label) }, onClick = {
                                menuOpen = false
                                onTurn(turn)
                            })
                        }
                    }
                }
            }
            if (clip.displaySize.portrait) PortraitControls(clip, onTurn)
        }
    }
}

@Composable
private fun CustomScreen(
    viewModel: MainViewModel,
    clips: List<VideoClip>,
    issues: List<String>,
    isBusy: Boolean,
    runState: RunUiState,
    onPickFiles: () -> Unit,
    onStart: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var fileName by rememberSaveable {
        mutableStateOf("VideoMerger_Custom_Merge_${DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ROOT).format(LocalDateTime.now())}")
    }
    val valid = clips.filter { it.customEligible }
    val formatIssue = valid.mergeIssue()
    val rotating = valid.any { it.turn != Turn.NONE }
    val bytes = valid.sumOf { it.sizeBytes.coerceAtLeast(0L) }
    val free = StorageSpace.availableBytes()
    val requiredBytes = if (rotating) bytes * 2 else bytes
    val canFit = free == null || requiredBytes <= free
    val reorder = remember { ClipReorder() }
    var grid by rememberSaveable { mutableStateOf(false) }
    var preview by remember { mutableStateOf<PreviewQueue?>(null) }
    preview?.let { PreviewPlayer(it, emptySet(), viewModel) { preview = null } }

    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScreenHeading("自訂合併", Icons.Default.FolderOpen)
            Button(onClick = onPickFiles, enabled = !runState.isRunning && !isBusy) {
                Icon(Icons.Default.FolderOpen, null)
                Spacer(Modifier.width(6.dp))
                Text("加入影片")
            }
        }
        OutlinedTextField(
            value = fileName,
            onValueChange = { fileName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("輸出檔名（不含副檔名）") },
            singleLine = true
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (isBusy) "正在檢查 MP4…" else "輕點播放，長按拖曳可調整合併順序。",
                Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ModeSwitch(grid) { grid = it }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val layout = GalleryLayout(maxWidth.value)
            ReorderList(Modifier.fillMaxSize(), reorder, !isBusy && !runState.isRunning, viewModel::moveClip,
                lastIndex = { clips.lastIndex }) {
                item(key = "summary") {
                    SummaryCard(
                        title = if (rotating) "自訂清單摘要（整批重新編碼，含暫存約需 ${Formatters.bytes(requiredBytes)}）" else "自訂清單摘要",
                        rows = listOf(
                            "清單影片" to "${clips.size} 部",
                            "有效影片" to "${valid.size} 部",
                            "預估輸出大小" to Formatters.bytes(bytes),
                            "目前可用空間" to Formatters.bytes(free),
                            "輸出後預估剩餘" to if (free == null) "無法確認剩餘空間" else Formatters.bytes(free - bytes)
                        ),
                        warning = when {
                            valid.size < 2 -> "至少需要兩部符合條件的影片。"
                            formatIssue != null -> formatIssue
                            !canFit -> "儲存空間不足，無法開始合併。"
                            free == null -> "無法確認剩餘空間，開始前會再詢問是否繼續。"
                            else -> null
                        }
                    )
                }
                item(key = "start") {
                    Button(
                        onClick = { onStart(fileName) },
                        enabled = valid.size >= 2 && formatIssue == null && canFit && !runState.isRunning && !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("開始自訂合併")
                    }
                }
                if (runState.finished && runState.mode == MergeMode.CUSTOM) {
                    item(key = "results") { RunResultsCard(runState) }
                }
                if (issues.isNotEmpty()) {
                    item(key = "issues") {
                        Text("不符合條件的檔案會在開始時略過：${issues.size} 筆", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (clips.isEmpty()) {
                    item { EmptyState("自訂清單目前是空的", "請加入至少兩部含音訊的 MP4。旋轉後的解析度、FPS 與影音格式須相容。") }
                } else {
                    val ordered = reorder.ordered(null, clips)
                    val open: (Int) -> Unit = { preview = PreviewQueue(clips, it) }
                    if (grid) {
                        galleryRows(ordered, null, layout, reorder, open = open, remove = viewModel::removeCustomClip)
                    } else {
                        itemsIndexed(ordered, key = { i, _ -> "custom-$i" }) { index, clip ->
                            Card(onClick = { open(index) },
                                modifier = reorder.cell(null, index, clip, false, Modifier.fillMaxWidth()),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${index + 1}", fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(clip.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                        Text("${clip.parsedName?.dateTime?.toString()?.replace('T', ' ') ?: "時間未知"}　${clip.outputSize.width} × ${clip.outputSize.height}　${clip.frameRate ?: "未知"} FPS　${Formatters.duration(clip.durationUs / 1000L)}　${Formatters.bytes(clip.sizeBytes)}",
                                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (clip.turn != Turn.NONE) Text(clip.turn.label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        if (clip.issue != null) Text(clip.issue, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { viewModel.removeCustomClip(index) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "移除", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (clip.customEligible && clip.displaySize.portrait) {
                                    PortraitControls(clip) { viewModel.setCustomTurn(clip.uri, it) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    viewModel: MainViewModel,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    var storageStats by remember { mutableStateOf<MainViewModel.AppStorageStats?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        storageStats = withContext(Dispatchers.IO) { viewModel.appStorageStats() }
    }

    Column(modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading("設定", Icons.Default.Settings)
        SettingsCard("App 資訊") {
            SettingsValueRow("App 名稱", "影片合併器")
            SettingsValueRow("App 版本", BuildConfig.VERSION_NAME)
            SettingsValueRow("Android 版本", "${Build.VERSION.RELEASE}（API ${Build.VERSION.SDK_INT}）")
        }
        SettingsCard("外觀") {
            val dark by viewModel.darkTheme.collectAsStateWithLifecycle()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("深色主題")
                Switch(checked = dark, onCheckedChange = viewModel::updateTheme)
            }
            Text("預設淺色；不跟隨 Android 系統主題。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingsCard("完成提示") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val soundCount by viewModel.soundCount.collectAsStateWithLifecycle()
                Text("完成提示音", Modifier.weight(1f))
                FeedbackCountMenu(soundCount, "聲", viewModel::updateSoundCount)
                Switch(checked = soundEnabled, onCheckedChange = viewModel::updateSound)
            }
            val count by viewModel.vibrationCount.collectAsStateWithLifecycle()
            var soundError by remember { mutableStateOf<String?>(null) }
            var vibrationError by remember { mutableStateOf<String?>(null) }
            Text("提示音使用裝置的媒體音量。", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { soundError = viewModel.testSound() }) { Text("測試提示音") }
            soundError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Divider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("完成震動", Modifier.weight(1f))
                FeedbackCountMenu(count, "下", viewModel::updateVibrationCount)
                Switch(checked = vibrationEnabled, onCheckedChange = viewModel::updateVibration)
            }
            OutlinedButton(onClick = { vibrationError = viewModel.testVibration() }) { Text("測試震動") }
            vibrationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        SettingsCard("儲存空間使用量") {
            SettingsValueRow("App 安裝容量（估計）", Formatters.bytes(storageStats?.apkBytes))
            SettingsValueRow("App 私有資料（估計）", Formatters.bytes(storageStats?.privateBytes))
            SettingsValueRow("暫存資料（估計）", Formatters.bytes(storageStats?.cacheBytes))
            SettingsValueRow("工作紀錄及其他資料（估計）", Formatters.bytes(storageStats?.workDataBytes))
            SettingsValueRow("App 輸出影片總容量", Formatters.bytes(storageStats?.outputBytes))
            SettingsValueRow("內部儲存空間剩餘", Formatters.bytes(storageStats?.freeBytes))
            OutlinedButton(onClick = {
                scope.launch { storageStats = withContext(Dispatchers.IO) { viewModel.appStorageStats() } }
            }) { Text("重新計算") }
        }
        SettingsCard("縮圖快取管理") {
            val cache = viewModel.thumbnails
            var stats by remember { mutableStateOf<com.videomerger.tablet.media.ThumbnailCache.Stats?>(null) }
            var clearing by remember { mutableStateOf(false) }
            LaunchedEffect(cache) { stats = cache.stats() }
            stats?.let {
                SettingsValueRow("記憶體快取", "${Formatters.bytes(it.ram)} / ${Formatters.bytes(it.ramLimit)}")
                SettingsValueRow("本機縮圖快取", "${Formatters.bytes(it.disk)} / ${Formatters.bytes(it.diskLimit)}")
                SettingsValueRow("已快取縮圖", "${it.count} 張")
            }
            Text("結束 App 時清除縮圖，若遭系統中止會在下次開啟時清除。保留掃描資訊與原始影片。",
                style = MaterialTheme.typography.bodySmall)
            OutlinedButton(enabled = !clearing && stats != null, onClick = {
                clearing = true
                scope.launch {
                    try {
                        cache.clear()
                        stats = cache.stats()
                        storageStats = withContext(Dispatchers.IO) { viewModel.appStorageStats() }
                    } finally { clearing = false }
                }
            }) { Text(if (clearing) "清除中…" else "立即清除縮圖快取") }
        }
        Text("提示：解除安裝或更新 App 不會由本程式主動刪除已完成輸出影片。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

}

@Composable
private fun RunProgressCard(
    state: RunUiState,
    compact: Boolean = false,
    onStop: () -> Unit
) {
    AppCard(
        Modifier.fillMaxWidth().padding(
            horizontal = 12.dp,
            vertical = if (compact) 4.dp else 8.dp
        ),

    ) {
        Column(
            Modifier.padding(if (compact) 9.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    Modifier.size(if (compact) 16.dp else 20.dp),
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "影片正在合併中",
                    style = if (compact) MaterialTheme.typography.titleSmall
                    else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${state.completedJobs}/${state.totalJobs} 項",
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, null)
                    Text("停止")
                }
            }

            if (!compact) {
                Text(
                    "請勿切換 App 或離開程式，以免工作中斷或造成輸出失敗。",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "${state.status}　${state.completedJobs}/${state.totalJobs} 項",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    state.status,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (state.progressPercent != null) {
                LinearProgressIndicator(
                    progress = { state.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "整體工作進度 ${state.progressPercent}%",
                    style = MaterialTheme.typography.labelSmall
                )
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (state.currentLabel.isNotBlank()) {
                Text(
                    "目前項目：${state.currentLabel}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (state.currentFile.isNotBlank()) {
                Text(
                    "目前檔案：${state.currentFile}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "總經過 ${Formatters.duration(state.elapsedMs)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        "目前項目 ${Formatters.duration(state.currentJobElapsedMs)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        "輸出 ${Formatters.bytes(state.currentOutputBytes)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun RunResultsCard(state: RunUiState) {
    val context = LocalContext.current
    val successes = state.results.count { it.status == ResultStatus.SUCCESS }
    val failures = state.results.count { it.status != ResultStatus.SUCCESS }
    AppCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("本次合併結果：${state.status}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("成功 $successes　失敗／停止 $failures　總經過 ${Formatters.duration(state.elapsedMs)}")
            Text("輸出總大小：${Formatters.bytes(state.results.sumOf { it.outputBytes })}")
            state.results.forEach { result ->
                Divider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (result.status == ResultStatus.SUCCESS) Icons.Default.CheckCircle else Icons.Default.Warning,
                        null,
                        tint = if (result.status == ResultStatus.SUCCESS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(result.label, fontWeight = FontWeight.Medium)
                        Text(result.outputName ?: "沒有正式輸出檔名", style = MaterialTheme.typography.bodySmall)
                        Text(result.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            state.errorDetails?.let { details ->
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("影片合併錯誤資訊", details))
                }) { Text("複製錯誤資訊") }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, rows: List<Pair<String, String>>, warning: String?) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            rows.forEach { (label, value) -> SettingsValueRow(label, value) }
            if (warning != null) Text(warning, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}


@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),

    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}


@Composable
private fun SettingsValueRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    AppCard(modifier, MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusLine(text: String, positive: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (positive) Icons.Default.CheckCircle else Icons.Default.Info,
            contentDescription = null,
            tint = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun EmptyState(title: String, description: String) {
    AppCard(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}



/** ACTION_OPEN_DOCUMENT with a best-effort initial location at the shared internal-storage root. */
private class OpenMultipleVideoDocuments : ActivityResultContract<String, List<Uri>>() {
    override fun createIntent(context: Context, input: String): Intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = input
        putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("video/mp4"))
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        if (Build.VERSION.SDK_INT >= 26) {
            putExtra(
                DocumentsContract.EXTRA_INITIAL_URI,
                Uri.parse("content://com.android.externalstorage.documents/document/primary%3A")
            )
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): List<Uri> {
        if (resultCode != RESULT_OK || intent == null) return emptyList()
        val result = mutableListOf<Uri>()
        intent.clipData?.let { clipData ->
            for (index in 0 until clipData.itemCount) clipData.getItemAt(index).uri?.let(result::add)
        }
        if (result.isEmpty()) intent.data?.let(result::add)
        return result.distinct()
    }
}


@Composable
private fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color =
        MaterialTheme.colorScheme.surface,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = Rounded(20.dp),
        border = Stroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        content = content
    )
}

@Composable
private fun FeedbackCountMenu(count: Int, unit: String, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.padding(end = 12.dp)) {
        OutlinedButton(onClick = { expanded = true }) { Text("$count $unit ▾") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            feedbackCounts.forEach { times ->
                DropdownMenuItem(
                    text = { Text("$times $unit") },
                    onClick = {
                        onSelect(times)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = Rounded(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(icon, null, Modifier.padding(10.dp).size(24.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}
