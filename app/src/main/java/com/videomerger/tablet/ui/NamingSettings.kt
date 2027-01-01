package com.videomerger.tablet.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.videomerger.tablet.R
import com.videomerger.tablet.app.MainViewModel
import com.videomerger.tablet.media.*
import com.videomerger.tablet.model.DailyAnalysis
import com.videomerger.tablet.model.DateSource
import com.videomerger.tablet.model.moving
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat

@Composable
internal fun NamingSummary(scan: DailyAnalysis) {
    val counts = scan.dateSources
    Text(stringResource(R.string.rule_summary, counts[DateSource.NAME] ?: 0, counts[DateSource.EMBEDDED] ?: 0,
        counts[DateSource.MODIFIED] ?: 0, scan.abnormalFiles.size),
        Modifier.padding(vertical = 4.dp), style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun DateSourceLabel(source: DateSource?) {
    val id = when (source) {
        DateSource.EMBEDDED -> R.string.rule_from_meta
        DateSource.MODIFIED -> R.string.rule_from_file
        else -> return
    }
    Text(stringResource(id), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
internal fun NamingSettings(vm: MainViewModel) {
    val current by vm.naming.collectAsStateWithLifecycle()
    var open by rememberSaveable { mutableStateOf(false) }
    Text(stringResource(if (current.custom) R.string.rule_manual else R.string.rule_auto))
    Hint(R.string.rule_intro)
    OutlinedButton(onClick = { open = true }) { Text(stringResource(R.string.rule_edit)) }
    if (open) NamingDialog(vm, current) { open = false }
}

@Composable
private fun Hint(id: Int) {
    Text(stringResource(id), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Option(id: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(id), Modifier.weight(1f))
        Switch(checked, change)
    }
}

@Composable
private fun NamingDialog(vm: MainViewModel, current: NamingOptions, close: () -> Unit) {
    var draft by rememberSaveable { mutableStateOf(current) }
    var sample by rememberSaveable { mutableStateOf("VID_20261228_114234_491.mp4") }
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    val rules = draft.rules
    val allowed = !draft.custom || rules.any { it.enabled }
    val scope = rememberCoroutineScope()
    var badPick by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val name = runCatching { vm.sampleName(uri) }.getOrNull()
            badPick = name == null
            if (name != null) sample = name
        }
    }
    val index = editing
    Dialog(onDismissRequest = { if (editing != null) editing = null else close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Surface(Modifier.imePadding().padding(10.dp).widthIn(max = 740.dp).fillMaxSize(),
            shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text(stringResource(if (index == null) R.string.naming else R.string.rule_format),
                    style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 6.dp))
                if (index != null) {
                    RuleEditor(vm, rules.getOrNull(index), sample, { sample = it }, { editing = null }) { rule ->
                        val updated = rules.toMutableList()
                        if (index in updated.indices) updated[index] = rule else updated.add(rule)
                        draft = draft.copy(rules = updated)
                        editing = null
                    }
                } else {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(false, true).forEach { custom ->
                                FilterChip(selected = draft.custom == custom, onClick = { draft = draft.copy(custom = custom) },
                                    label = { Text(stringResource(if (custom) R.string.rule_manual else R.string.rule_auto)) })
                            }
                        }
                        if (draft.custom) {
                            Text(stringResource(R.string.rule_order), style = MaterialTheme.typography.titleMedium)
                            rules.forEachIndexed { i, rule ->
                                OutlinedCard(Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(rule.enabled, { on ->
                                            draft = draft.copy(rules = rules.toMutableList().apply { set(i, rule.copy(enabled = on)) })
                                        })
                                        Text(rule.title, Modifier.weight(1f))
                                        IconButton({ draft = draft.copy(rules = rules.moving(i, i - 1)) }, enabled = i > 0) {
                                            Icon(Icons.Default.ArrowUpward, stringResource(R.string.rule_up))
                                        }
                                        IconButton({ draft = draft.copy(rules = rules.moving(i, i + 1)) }, enabled = i < rules.lastIndex) {
                                            Icon(Icons.Default.ArrowDownward, stringResource(R.string.rule_down))
                                        }
                                        IconButton({ draft = draft.copy(rules = rules.filterIndexed { j, _ -> i != j }) }) {
                                            Icon(Icons.Default.Delete, stringResource(R.string.remove))
                                        }
                                    }
                                    Text(rule.pattern, Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.bodySmall)
                                    TextButton({ editing = i }) { Text(stringResource(R.string.rule_change)) }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton({ editing = rules.size }) { Text(stringResource(R.string.rule_add)) }
                                val missing = NamingOptions.luna.filter { preset -> rules.none { it.pattern == preset.pattern } }
                                if (missing.isNotEmpty()) TextButton({ draft = draft.copy(rules = rules + missing) }) {
                                    Text(stringResource(R.string.rule_reset))
                                }
                            }
                            if (!allowed) Text(stringResource(R.string.rule_enable), color = MaterialTheme.colorScheme.error)
                        } else Hint(R.string.rule_auto_hint)
                        Option(R.string.rule_metadata, draft.useEmbedded) {
                            draft = if (draft.custom) draft.copy(customEmbedded = it) else draft.copy(embedded = it)
                        }
                        Option(R.string.rule_modified, draft.useModified) {
                            draft = if (draft.custom) draft.copy(customModified = it) else draft.copy(modified = it)
                        }
                        HorizontalDivider()
                        SampleField(sample, { sample = it }) { picker.launch(arrayOf("video/mp4")) }
                        if (badPick) Text(stringResource(R.string.rule_bad_pick), color = MaterialTheme.colorScheme.error)
                        val recognizer = remember(draft) { FilenameRecognizer(draft) }
                        MatchPreview(remember(sample, recognizer) { recognizer.match(sample) })
                        key(draft) { BatchTest(vm, recognizer, allowed) }
                    }
                    Actions(R.string.apply_changes, allowed, close) { vm.saveNaming(draft); close() }
                }
            }
        }
    }
}

@Composable
private fun Actions(label: Int, enabled: Boolean, cancel: () -> Unit, confirm: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
        TextButton(cancel) { Text(stringResource(R.string.cancel)) }
        Button(confirm, enabled = enabled) { Text(stringResource(label)) }
    }
}

@Composable
private fun SampleField(sample: String, change: (String) -> Unit, pick: () -> Unit) {
    OutlinedTextField(sample, { change(it.take(256)) }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(stringResource(R.string.rule_sample)) },
        trailingIcon = { IconButton(pick) { Icon(Icons.Default.Folder, stringResource(R.string.rule_pick)) } })
}

private fun NameError.label() = when (this) {
    NameError.INVALID -> R.string.rule_bad_date
    NameError.AMBIGUOUS -> R.string.rule_ambiguous
    NameError.UNMATCHED -> R.string.rule_nomatch
}

@Composable
private fun MatchPreview(match: NameMatch) {
    val parsed = match.parsed
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(stringResource(R.string.rule_preview), style = MaterialTheme.typography.labelMedium)
            if (parsed == null) Text(stringResource((match.error ?: NameError.UNMATCHED).label()))
            else {
                val time = if (parsed.hasTime) " " + parsed.dateTime.toLocalTime() else ""
                val seq = if (parsed.sequence == Int.MAX_VALUE) null else stringResource(R.string.rule_sequence, parsed.sequence)
                Text(listOfNotNull(parsed.date.toString() + time, seq, match.rule).joinToString(" · "))
            }
        }
    }
}

@Composable
private fun BatchTest(vm: MainViewModel, recognizer: FilenameRecognizer, enabled: Boolean) {
    val uri by vm.sourceUri.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var report by remember(uri) { mutableStateOf<FilenameTest?>(null) }
    Hint(R.string.rule_test_hint)
    if (uri == null) Hint(R.string.no_source)
    OutlinedButton(enabled = enabled && uri != null && !busy, onClick = {
        val folder = uri ?: return@OutlinedButton
        busy = true
        failed = false
        report = null
        scope.launch {
            try {
                val names = vm.sourceNames(folder)
                report = withContext(Dispatchers.Default) { recognizer.testNames(names) }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }) { Text(stringResource(R.string.rule_test)) }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (failed) Text(stringResource(R.string.list_failed), color = MaterialTheme.colorScheme.error)
    report?.let { test ->
        val success = test.total - test.failures.size
        val rate = NumberFormat.getPercentInstance().apply { maximumFractionDigits = 1 }
            .format(success.toDouble() / maxOf(1, test.total))
        Text(stringResource(R.string.rule_report, success, test.total, rate, test.days, test.failures.size))
        if (test.failures.isNotEmpty()) {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 240.dp)) {
                items(test.failures) { (name, reason) ->
                    Text(name)
                    Text(stringResource(reason.label()), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.RuleEditor(
    vm: MainViewModel, original: NameRule?, sample: String, changeSample: (String) -> Unit,
    cancel: () -> Unit, save: (NameRule) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(original?.title ?: "") }
    var editor by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(original?.pattern.orEmpty()))
    }
    val pattern = remember(editor.text) { FilenamePattern.compile(editor.text) }
    val tokens = FilenamePattern.fields.map { "{$it}" } + listOf("*", "?")
    val labels = stringResource(R.string.rule_tokens).split(" / ")
    var pickError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val name = runCatching { vm.sampleName(uri) }.getOrNull()
            pickError = name == null
            if (name != null) changeSample(name)
        }
    }
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(title, { title = it.take(60) }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.rule_title)) })
        SampleField(sample, changeSample) { picker.launch(arrayOf("video/mp4")) }
        TextButton({ picker.launch(arrayOf("video/mp4")) }) { Text(stringResource(R.string.rule_pick)) }
        if (pickError) Text(stringResource(R.string.rule_bad_pick), color = MaterialTheme.colorScheme.error)
        Text(stringResource(R.string.rule_segments), style = MaterialTheme.typography.labelLarge)
        val parts = remember(sample) { splitSample(sample) }
        var mapped by rememberSaveable(sample) { mutableStateOf(ArrayList(parts.map { it.token })) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            parts.forEachIndexed { i, part ->
                var open by remember(sample) { mutableStateOf(false) }
                Box {
                    val label = labels.getOrNull(tokens.indexOf(mapped[i])) ?: labels.last()
                    AssistChip(onClick = { open = true }, label = { Text(part.text + " · " + label) })
                    DropdownMenu(open, { open = false }) {
                        (tokens + part.text).forEachIndexed { position, token ->
                            DropdownMenuItem(text = { Text(labels[position] + "  " + token) }, onClick = {
                                mapped = ArrayList(mapped).apply { set(i, token) }
                                open = false
                            })
                        }
                    }
                }
            }
        }
        OutlinedButton(onClick = {
            val text = mapped.joinToString("")
            if (text.length <= 256) editor = TextFieldValue(text, TextRange(text.length))
        }) { Text(stringResource(R.string.rule_generate)) }
        OutlinedTextField(editor, { if (it.text.length <= 256) editor = it }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.rule_format)) }, singleLine = true,
            isError = editor.text.isNotEmpty() && pattern == null)
        if (pattern != null) MatchPreview(remember(pattern, sample) { pattern.match(sample) })
        Hint(R.string.rule_help)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tokens.forEachIndexed { position, token ->
                AssistChip(onClick = {
                    val start = editor.selection.min
                    val text = editor.text.replaceRange(start, editor.selection.max, token)
                    if (text.length <= 256) editor = TextFieldValue(text, TextRange(start + token.length))
                }, label = { Text(labels[position] + " " + token) })
            }
        }
        if (pattern == null || title.isBlank()) Hint(R.string.rule_invalid)
    }
    Actions(R.string.rule_save, pattern != null && title.isNotBlank(), cancel) {
        save(NameRule(title.trim(), editor.text, original?.enabled ?: true))
    }
}
