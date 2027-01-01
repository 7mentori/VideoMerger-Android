package com.videomerger.tablet.ui

import com.videomerger.tablet.R
import androidx.compose.ui.res.stringResource
import com.videomerger.tablet.languageTag
import com.videomerger.tablet.chooseLanguage
import androidx.activity.compose.LocalActivity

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
import com.videomerger.tablet.model.requiresTranscoding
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

private enum class MainTab(val title: Int) {
    OVERVIEW(R.string.overview), DAILY(R.string.daily), CUSTOM(R.string.custom), SETTINGS(R.string.settings)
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
        else viewModel.showMessage(context.getString(R.string.notifications_required))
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
                                    label = { Text(stringResource(tab.title)) }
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
                                        label = { Text(stringResource(tab.title)) }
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
            title = { Text(stringResource(R.string.space_unknown)) },
            text = { Text(stringResource(R.string.space_question)) },
            confirmButton = {
                TextButton(onClick = {
                    showUnknownSpaceDialog = false
                    val action = pendingConfirmationStart
                    pendingConfirmationStart = null
                    action?.invoke()
                }) { Text(stringResource(R.string.start_anyway)) }
            },
            dismissButton = {
                TextButton(onClick = { showUnknownSpaceDialog = false; pendingConfirmationStart = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text(stringResource(R.string.stop_question)) },
            text = { Text(stringResource(R.string.stop_explanation)) },
            confirmButton = {
                TextButton(onClick = {
                    showStopDialog = false
                    context.startService(Intent(context, MergeForegroundService::class.java).setAction(MergeForegroundService.ACTION_STOP))
                }) { Text(stringResource(R.string.confirm_stop)) }
            },
            dismissButton = { TextButton(onClick = { showStopDialog = false }) { Text(stringResource(R.string.continue_merge)) } }
        )
    }

    if (showMessageDialog && message != null) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false; viewModel.clearMessage() },
            title = { Text(stringResource(R.string.message)) },
            text = { Text(message.orEmpty()) },
            confirmButton = { TextButton(onClick = { showMessageDialog = false; viewModel.clearMessage() }) { Text(stringResource(R.string.ok)) } }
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
        ScreenHeading(stringResource(R.string.overview), Icons.Default.Home)
        var showAccessDetails by rememberSaveable { mutableStateOf(false) }
        var outputAccessible by remember { mutableStateOf<Boolean?>(null) }
        LaunchedEffect(sourceUri, busy) {
            if (!busy) outputAccessible = withContext(Dispatchers.IO) { viewModel.outputFolderAccessible() }
        }
        val sourceCard: @Composable (Modifier) -> Unit = { cardModifier ->
            AppCard(cardModifier) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.source_folder), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(if (sourceUri == null) stringResource(R.string.no_source) else sourceName, style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.scan_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onPickSource, enabled = !busy && !isAnalyzing) {
                            Icon(Icons.Default.FolderOpen, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (sourceUri == null) stringResource(R.string.pick_folder) else stringResource(R.string.change_folder))
                        }
                        Button(onClick = onAnalyze, enabled = isAnalyzing || (sourceUri != null && !busy)) {
                            Icon(if (analysis != null) Icons.Default.Refresh else Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text(when {
                                isAnalyzing -> stringResource(R.string.view_progress)
                                analysis != null -> stringResource(R.string.rescan)
                                else -> stringResource(R.string.scan)
                            })
                        }
                    }
                }
            }
        }
        val accessCard: @Composable (Modifier) -> Unit = { cardModifier ->
            AppCard(cardModifier) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.access), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    StatusLine(when {
                        sourceUri == null -> stringResource(R.string.folder_unset)
                        sourceAccessible -> stringResource(R.string.folder_available)
                        else -> stringResource(R.string.restore_access)
                    }, sourceAccessible)
                    when (outputAccessible) {
                        true -> StatusLine(stringResource(R.string.output_available), true)
                        false -> StatusLine(stringResource(R.string.output_unknown), false)
                        null -> Text(stringResource(R.string.checking_output), style = MaterialTheme.typography.bodySmall)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = viewModel::recheckSourceFolder,
                            enabled = sourceUri != null && !busy && !isAnalyzing) { Text(stringResource(R.string.recheck_source)) }
                        TextButton(onClick = { showAccessDetails = !showAccessDetails }) {
                            Text(if (showAccessDetails) stringResource(R.string.hide_details) else stringResource(R.string.access_details))
                        }
                    }
                    if (showAccessDetails) Text(
                        stringResource(R.string.access_explanation),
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
            MetricCard(stringResource(R.string.total_clips), analysis?.scannedFileCount?.toString() ?: stringResource(R.string.not_scanned), Modifier.weight(1f))
            MetricCard(stringResource(R.string.total_days), analysis?.groups?.size?.toString() ?: stringResource(R.string.not_scanned), Modifier.weight(1f))
        }
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.internal_storage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(Formatters.bytes(free), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.storage_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        if (clips.requiresTranscoding()) clips.sumOf { it.sizeBytes.coerceAtLeast(0L) } else 0L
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
        val heading: @Composable () -> Unit = {
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                ScreenHeading(stringResource(R.string.daily), Icons.Default.PlayArrow)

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
                    Text(if (analysis == null) stringResource(R.string.scan) else stringResource(R.string.rescan))
                }
            }
        }
        if (analysis == null || isAnalyzing) heading()

        when {
            analysis == null && !isAnalyzing -> {
                EmptyState(
                    stringResource(R.string.scan_empty),
                    stringResource(R.string.scan_first_level)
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
                                stringResource(R.string.listing)
                            } else {
                                stringResource(R.string.scanning)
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
                                    stringResource(R.string.scan_count, scanScannedFiles, scanTotalFiles),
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
                            stringResource(R.string.keep_open),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {
                val dateOrder by viewModel.dateOrder.collectAsStateWithLifecycle()
                val displayedGroups = remember(groups, dateOrder) { dateOrder.arrange(groups) }
                val listState = rememberLazyListState()
                val header: @Composable () -> Unit = {
                    Column(Modifier.fillMaxWidth()) {
                        heading()
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(R.string.days_selected, selectedGroups.size, groups.size), fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(R.string.video_count, selectedClips.size), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.estimated, Formatters.bytes(selectedBytes)), fontWeight = FontWeight.SemiBold)
                                }
                                Text(stringResource(R.string.space_estimate, Formatters.bytes(free), if (free == null) stringResource(R.string.unknown) else Formatters.bytes(free - selectedBytes)),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                when {
                                    selectedGroups.isEmpty() -> {
                                        Text(
                                            stringResource(R.string.pick_two),
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    mismatch != null -> Text(
                                        stringResource(R.string.date_mismatch, mismatch), color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    !canFit -> {
                                        Text(
                                            stringResource(R.string.no_space),
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    free == null -> {
                                        Text(
                                            stringResource(R.string.space_prompt),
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
                            Text(stringResource(R.string.start_merge))
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(R.string.dates),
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
                                    contentDescription = if (newestFirst) stringResource(R.string.sort_ascending) else stringResource(R.string.sort_descending),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (newestFirst) stringResource(R.string.newest) else stringResource(R.string.oldest))
                            }
                        }
                    }
                }
                if (!runState.isRunning) header()

                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val layout = GalleryLayout(maxWidth.value)
                    ReorderList(Modifier.fillMaxSize(), reorder, !runState.isRunning, viewModel::moveClip,
                        state = listState,
                        lastIndex = { date -> groups.first { it.date.toString() == date }.clips.lastIndex }) {
                        if (runState.isRunning) item(key = "daily-header") { header() }
                        if (runState.finished && runState.mode == MergeMode.DAILY) {
                            item {
                                RunResultsCard(runState)
                            }
                        }

                        analysis?.let { scan ->
                            item(key = "recognition") { NamingSummary(scan) }
                        }
                        if (groups.none { it.validCount > 0 }) {
                            item {
                                Text(
                                    stringResource(R.string.no_clips),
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
                                        progress = runState.clipProgress.takeIf { runState.isRunning && runState.mode == MergeMode.DAILY },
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
                                                stringResource(R.string.invalid_mp4, abnormalFiles.size),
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
                        stringResource(R.string.selected_count, selectedClips.size, group.validCount, Formatters.bytes(selectedBytes)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (group.alreadyOutput) {
                    Text(
                        stringResource(R.string.exported),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.width(6.dp))
                }

                IconButton(onClick = onExpand) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess
                        else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) stringResource(R.string.collapse) else stringResource(R.string.expand)
                    )
                }
            }

            if (group.hasIneligibleFiles) {
                Text(
                    group.skipped.firstOrNull { it.isDayIssue }?.reason
                        ?: stringResource(R.string.day_fps),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (group.validCount < 2) {
                Text(
                    stringResource(R.string.few_clips),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            val flagged = group.clips.count { it.orientationWarning }
            if (flagged > 0) {
                Text(stringResource(R.string.angle_count, flagged), color = MaterialTheme.colorScheme.error)
            }
            if (selectedClips.requiresTranscoding()) {
                Text(stringResource(R.string.encoding_hint), style = MaterialTheme.typography.bodySmall)
            }
            if (expanded) {
                Divider(Modifier.padding(vertical = 6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.video_count, group.validCount), Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    ModeSwitch(grid, onGrid)
                }
                val changed = remember(group.clips) { group.clips != group.clips.sortedWith(shootingOrder) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.day_drag), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = restore, enabled = changed) { Text(stringResource(R.string.reset_order)) }
                }

                if (group.skipped.isNotEmpty()) {
                    Divider(Modifier.padding(vertical = 6.dp))

                    Text(
                        stringResource(R.string.skipped_clips, group.skipped.size),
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
                    stringResource(R.string.eligible_size, Formatters.bytes(group.estimatedBytes)),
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
    Surface(onClick = open, modifier = modifier, shape = Rounded(14.dp), color = MaterialTheme.colorScheme.surface,
        border = if (clip.orientationWarning) Stroke(2.dp, MaterialTheme.colorScheme.error) else null) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${index + 1}", color = MaterialTheme.colorScheme.primary)
                Checkbox(checked = checked, onCheckedChange = onToggle)
                Column(Modifier.weight(1f)) {
                    Text(clip.displayName, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                    DateSourceLabel(clip.parsedName?.source)
                    OrientationLabel(clip)
                    TrimLabel(clip)
                    val duration = if (clip.durationUs > 0L) Formatters.duration(clip.durationUs / 1000L) else stringResource(R.string.duration_unknown)
                    Text("${Formatters.bytes(clip.sizeBytes)}　$duration",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    var menuOpen by remember { mutableStateOf(false) }
                    TextButton(onClick = { menuOpen = true }) {
                        Text(if (clip.turn == Turn.NONE) stringResource(R.string.rotate) else clip.turn.label)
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
    val rotating = valid.requiresTranscoding()
    val bytes = valid.sumOf { it.sizeBytes.coerceAtLeast(0L) }
    val free = StorageSpace.availableBytes()
    val requiredBytes = if (rotating) bytes * 2 else bytes
    val canFit = free == null || requiredBytes <= free
    val reorder = remember { ClipReorder() }
    var grid by rememberSaveable { mutableStateOf(false) }
    var preview by remember { mutableStateOf<PreviewQueue?>(null) }
    preview?.let { PreviewPlayer(it, emptySet(), viewModel) { preview = null } }

    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            ScreenHeading(stringResource(R.string.custom), Icons.Default.FolderOpen)
            Button(onClick = onPickFiles, enabled = !runState.isRunning && !isBusy) {
                Icon(Icons.Default.FolderOpen, null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.add_clips))
            }
        }
        OutlinedTextField(
            value = fileName,
            onValueChange = { fileName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.filename)) },
            singleLine = true
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (isBusy) stringResource(R.string.checking_mp4) else stringResource(R.string.drag_hint),
                Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ModeSwitch(grid) { grid = it }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val layout = GalleryLayout(maxWidth.value)
            ReorderList(Modifier.fillMaxSize(), reorder, !isBusy && !runState.isRunning, viewModel::moveClip,
                lastIndex = { clips.lastIndex }) {
                item(key = "summary") {
                    SummaryCard(
                        title = if (rotating) stringResource(R.string.summary_rotation, Formatters.bytes(requiredBytes)) else stringResource(R.string.summary),
                        rows = listOf(
                            stringResource(R.string.list_count) to stringResource(R.string.video_count, clips.size),
                            stringResource(R.string.valid_count) to stringResource(R.string.video_count, valid.size),
                            stringResource(R.string.output_estimate) to Formatters.bytes(bytes),
                            stringResource(R.string.available) to Formatters.bytes(free),
                            stringResource(R.string.remaining) to if (free == null) stringResource(R.string.space_unknown) else Formatters.bytes(free - bytes)
                        ),
                        warning = when {
                            valid.size < 2 -> stringResource(R.string.minimum_clips)
                            formatIssue != null -> formatIssue
                            !canFit -> stringResource(R.string.no_space)
                            free == null -> stringResource(R.string.space_prompt)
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
                        Text(stringResource(R.string.start_custom))
                    }
                }
                if (runState.finished && runState.mode == MergeMode.CUSTOM) {
                    item(key = "results") { RunResultsCard(runState) }
                }
                if (issues.isNotEmpty()) {
                    item(key = "issues") {
                        Text(stringResource(R.string.skip_count, issues.size), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (clips.isEmpty()) {
                    item { EmptyState(stringResource(R.string.empty_list), stringResource(R.string.custom_hint)) }
                } else {
                    val ordered = reorder.ordered(null, clips)
                    val open: (Int) -> Unit = { preview = PreviewQueue(clips, it) }
                    if (grid) {
                        galleryRows(ordered, null, layout, reorder, open = open, remove = viewModel::removeCustomClip,
                            progress = runState.clipProgress.takeIf { runState.isRunning && runState.mode == MergeMode.CUSTOM })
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
                                        Text("${clip.parsedName?.dateTime?.toString()?.replace('T', ' ') ?: stringResource(R.string.time_unknown)}　${clip.outputSize.width} × ${clip.outputSize.height}　${clip.frameRate ?: stringResource(R.string.unknown)} FPS　${Formatters.duration(clip.durationUs / 1000L)}　${Formatters.bytes(clip.sizeBytes)}",
                                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TrimLabel(clip)
                                        if (clip.turn != Turn.NONE) Text(clip.turn.label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        if (clip.issue != null) Text(clip.issue, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { viewModel.removeCustomClip(index) }) {
                                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.remove), tint = MaterialTheme.colorScheme.error)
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
private fun LanguageSettings() {
    val activity = LocalActivity.current ?: return
    val options = listOf(
        "" to stringResource(R.string.system_language),
        "zh-Hant" to "繁體中文",
        "zh-Hans" to "简体中文",
        "en" to "English",
        "ja" to "日本語"
    )
    var selected by remember(activity) { mutableStateOf(activity.languageTag()) }
    var expanded by remember { mutableStateOf(false) }
    SettingsCard(stringResource(R.string.language)) {
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(options.firstOrNull { it.first == selected }?.second ?: selected, Modifier.weight(1f))
                Icon(Icons.Default.ExpandMore, null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (tag, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        trailingIcon = { if (selected == tag) Icon(Icons.Default.CheckCircle, null) },
                        onClick = {
                            expanded = false
                            selected = tag
                            activity.chooseLanguage(tag)
                        }
                    )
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
        ScreenHeading(stringResource(R.string.settings), Icons.Default.Settings)
        SettingsCard(stringResource(R.string.app_info)) {
            SettingsValueRow(stringResource(R.string.app_title), stringResource(R.string.app_name))
            SettingsValueRow(stringResource(R.string.app_version), BuildConfig.VERSION_NAME)
            SettingsValueRow(stringResource(R.string.android_version), "${Build.VERSION.RELEASE}（API ${Build.VERSION.SDK_INT}）")
        }
        LanguageSettings()
        SettingsCard(stringResource(R.string.naming)) {
            NamingSettings(viewModel)
        }
        SettingsCard(stringResource(R.string.appearance)) {
            val dark by viewModel.darkTheme.collectAsStateWithLifecycle()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.dark_theme))
                Switch(checked = dark, onCheckedChange = viewModel::updateTheme)
            }
            Text(stringResource(R.string.theme_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingsCard(stringResource(R.string.feedback)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val soundCount by viewModel.soundCount.collectAsStateWithLifecycle()
                Text(stringResource(R.string.sound), Modifier.weight(1f))
                FeedbackCountMenu(soundCount, stringResource(R.string.sound_unit), viewModel::updateSoundCount)
                Switch(checked = soundEnabled, onCheckedChange = viewModel::updateSound)
            }
            val count by viewModel.vibrationCount.collectAsStateWithLifecycle()
            var soundError by remember { mutableStateOf<String?>(null) }
            var vibrationError by remember { mutableStateOf<String?>(null) }
            Text(stringResource(R.string.volume_hint), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { soundError = viewModel.testSound() }) { Text(stringResource(R.string.test_sound)) }
            soundError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Divider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.vibration), Modifier.weight(1f))
                FeedbackCountMenu(count, stringResource(R.string.vibration_unit), viewModel::updateVibrationCount)
                Switch(checked = vibrationEnabled, onCheckedChange = viewModel::updateVibration)
            }
            OutlinedButton(onClick = { vibrationError = viewModel.testVibration() }) { Text(stringResource(R.string.test_vibration)) }
            vibrationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        SettingsCard(stringResource(R.string.storage_usage)) {
            SettingsValueRow(stringResource(R.string.install_size), Formatters.bytes(storageStats?.apkBytes))
            SettingsValueRow(stringResource(R.string.private_size), Formatters.bytes(storageStats?.privateBytes))
            SettingsValueRow(stringResource(R.string.cache_size), Formatters.bytes(storageStats?.cacheBytes))
            SettingsValueRow(stringResource(R.string.other_size), Formatters.bytes(storageStats?.workDataBytes))
            SettingsValueRow(stringResource(R.string.exports_size), Formatters.bytes(storageStats?.outputBytes))
            SettingsValueRow(stringResource(R.string.free_storage), Formatters.bytes(storageStats?.freeBytes))
            OutlinedButton(onClick = {
                scope.launch { storageStats = withContext(Dispatchers.IO) { viewModel.appStorageStats() } }
            }) { Text(stringResource(R.string.recalculate)) }
        }
        SettingsCard(stringResource(R.string.thumbnail_cache)) {
            val cache = viewModel.thumbnails
            var stats by remember { mutableStateOf<com.videomerger.tablet.media.ThumbnailCache.Stats?>(null) }
            var clearing by remember { mutableStateOf(false) }
            LaunchedEffect(cache) { stats = cache.stats() }
            stats?.let {
                SettingsValueRow(stringResource(R.string.memory_cache), "${Formatters.bytes(it.ram)} / ${Formatters.bytes(it.ramLimit)}")
                SettingsValueRow(stringResource(R.string.disk_cache), "${Formatters.bytes(it.disk)} / ${Formatters.bytes(it.diskLimit)}")
                SettingsValueRow(stringResource(R.string.cached_count), stringResource(R.string.image_count, it.count))
            }
            Text(stringResource(R.string.cache_hint),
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
            }) { Text(if (clearing) stringResource(R.string.clearing) else stringResource(R.string.clear_cache)) }
        }
        Text(stringResource(R.string.keep_outputs), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    stringResource(R.string.merge_title),
                    style = if (compact) MaterialTheme.typography.titleSmall
                    else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.job_count, state.completedJobs, state.totalJobs),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, null)
                    Text(stringResource(R.string.stop))
                }
            }

            if (!compact) {
                Text(stringResource(R.string.stay_in_app), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
            Text(listOf(state.currentLabel, state.status).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)

            if (state.progressPercent != null) {
                LinearProgressIndicator(
                    progress = { state.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = .16f)
                )
                Text(
                    stringResource(R.string.overall, state.progressPercent),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (state.currentFile.isNotBlank()) {
                Text(state.clipProgress.fileLabel(state.currentFile),
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall)
            }
            if (state.clipProgress.reason.isNotBlank()) {
                Text(state.clipProgress.reason, color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall)
            }

            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        stringResource(R.string.elapsed, Formatters.duration(state.elapsedMs)),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        stringResource(R.string.job_time, Formatters.duration(state.currentJobElapsedMs)),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        stringResource(R.string.output_size, Formatters.bytes(state.currentOutputBytes)),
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
            Text(stringResource(R.string.merge_result, state.status), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.results_summary, successes, failures, Formatters.duration(state.elapsedMs)))
            Text(stringResource(R.string.total_output, Formatters.bytes(state.results.sumOf { it.outputBytes })))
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
                        Text(result.outputName ?: stringResource(R.string.no_output_name), style = MaterialTheme.typography.bodySmall)
                        Text(result.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            state.errorDetails?.let { details ->
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.merge_error), details))
                }) { Text(stringResource(R.string.copy_error)) }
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
