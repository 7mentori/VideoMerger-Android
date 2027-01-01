package com.videomerger.tablet.app

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import com.videomerger.tablet.media.VideoInspector
import com.videomerger.tablet.media.ThumbnailCache
import com.videomerger.tablet.model.isMp4Name
import com.videomerger.tablet.model.moving
import com.videomerger.tablet.model.shootingOrder
import com.videomerger.tablet.model.requiresTranscoding
import com.videomerger.tablet.model.ClipTrim
import com.videomerger.tablet.media.VideoNameParser
import com.videomerger.tablet.media.NamingOptions
import com.videomerger.tablet.media.mergeIssue
import com.videomerger.tablet.model.DailyAnalysis
import com.videomerger.tablet.model.DateOrder
import com.videomerger.tablet.model.MergeJob
import com.videomerger.tablet.model.MergeMode
import com.videomerger.tablet.model.MergeRequest
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.FrameSize
import com.videomerger.tablet.repository.DailyAnalyzer
import com.videomerger.tablet.service.MergeForegroundService
import com.videomerger.tablet.service.MergeRuntime
import com.videomerger.tablet.storage.MediaStoreOutputRepository
import com.videomerger.tablet.storage.SafSourceRepository
import com.videomerger.tablet.storage.sameDocument
import com.videomerger.tablet.repository.withoutDocument
import kotlinx.coroutines.async
import com.videomerger.tablet.util.StorageSpace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application
    internal val thumbnails = ThumbnailCache(application)

    override fun onCleared() {
        thumbnails.close()
        super.onCleared()
    }
    private val preferences = AppPreferences(application)
    private val _naming = MutableStateFlow(preferences.naming)
    val naming = _naming.asStateFlow()

    fun saveNaming(options: NamingOptions) {
        if (options == _naming.value) return
        preferences.naming = options
        _naming.value = options
        _message.value = localized(R.string.rule_saved)
    }

    suspend fun sourceNames(uri: Uri) = withContext(Dispatchers.IO) {
        sourceRepository.listFirstLevelMp4(uri).map { it.name }
    }

    suspend fun sampleName(uri: Uri) = withContext(Dispatchers.IO) {
        queryDocumentDetails(uri).first.takeIf { it.isMp4Name() }
    }
    private val sourceRepository = SafSourceRepository(application)
    private val outputRepository = MediaStoreOutputRepository(application)

    private val _sourceUri = MutableStateFlow(preferences.sourceTreeUri)
    val sourceUri = _sourceUri.asStateFlow()
    private val _sourceName = MutableStateFlow(resolveTreeName(preferences.sourceTreeUri))
    val sourceName = _sourceName.asStateFlow()
    private val _sourceAccessible = MutableStateFlow(false)
    val sourceAccessible = _sourceAccessible.asStateFlow()
    private val _analysis = MutableStateFlow<DailyAnalysis?>(null)
    val analysis = _analysis.asStateFlow()
    private val _dateOrder = MutableStateFlow(DateOrder.NEWEST_FIRST)
    val dateOrder = _dateOrder.asStateFlow()

    fun toggleDateOrder() {
        _dateOrder.value = _dateOrder.value.reversed()
    }

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()
	private val _scanProgressPercent = MutableStateFlow<Int?>(null)
	val scanProgressPercent = _scanProgressPercent.asStateFlow()
	private val _scanScannedFiles = MutableStateFlow(0)
	val scanScannedFiles = _scanScannedFiles.asStateFlow()
	private val _scanTotalFiles = MutableStateFlow(-1)
	val scanTotalFiles = _scanTotalFiles.asStateFlow()
	private val _selectedDates = MutableStateFlow<Set<String>>(emptySet())
	val selectedDates = _selectedDates.asStateFlow()
	private val _selectedClipUris = MutableStateFlow<Set<String>>(emptySet())
	val selectedClipUris = _selectedClipUris.asStateFlow()
    private val _customClips = MutableStateFlow<List<VideoClip>>(emptyList())
    val customClips = _customClips.asStateFlow()
    private val _customIssues = MutableStateFlow<List<String>>(emptyList())
    val customIssues = _customIssues.asStateFlow()
    private val _darkTheme = MutableStateFlow(preferences.darkTheme)
    val darkTheme = _darkTheme.asStateFlow()
    private val _soundEnabled = MutableStateFlow(preferences.soundEnabled)
    val soundEnabled = _soundEnabled.asStateFlow()
    private val _vibrationEnabled = MutableStateFlow(preferences.vibrationEnabled)
    val vibrationEnabled = _vibrationEnabled.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _isBusy = MutableStateFlow(false)
    val isBusy = _isBusy.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) { outputRepository.reconcilePendingOutputs() }
        preferences.sourceTreeUri?.let { uri ->
            viewModelScope.launch(Dispatchers.IO) {
                _sourceAccessible.value = sourceRepository.canReadTree(uri)
            }
        }
    }

    fun setSourceFolder(uri: Uri) {
        _isBusy.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val permissionPersisted = sourceRepository.persistAccess(uri)
            val readable = permissionPersisted && sourceRepository.canReadTree(uri)
            withContext(Dispatchers.Main) {
                _isBusy.value = false
                if (!permissionPersisted) {
                    _message.value = localized(R.string.folder_permission_error)
                    return@withContext
                }
                val previousUri = _sourceUri.value
                if (previousUri != null && previousUri != uri) {
                    runCatching {
                        app.contentResolver.releasePersistableUriPermission(
                            previousUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                    }
                }
                preferences.sourceTreeUri = uri
                _sourceUri.value = uri
                _sourceName.value = resolveTreeName(uri)
                _sourceAccessible.value = readable
				_analysis.value = null
				_selectedDates.value = emptySet()
				_selectedClipUris.value = emptySet()
                if (!readable) _message.value = localized(R.string.folder_unreadable)
            }
        }
    }

    fun recheckSourceFolder() {
        val uri = _sourceUri.value ?: run {
            _message.value = localized(R.string.no_source)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val readable = withContext(Dispatchers.IO) { sourceRepository.canReadTree(uri) }
            _sourceAccessible.value = readable
            _isBusy.value = false
            _message.value = if (readable) localized(R.string.folder_ok) else localized(R.string.folder_reconnect)
        }
    }

	fun analyzeDaily() {
		val uri = _sourceUri.value ?: run {
			_message.value = localized(R.string.no_source)
			return
		}

		if (_isAnalyzing.value || MergeRuntime.state.value.isRunning) return

		viewModelScope.launch {
			_isAnalyzing.value = true
			_analysis.value = null
			_selectedDates.value = emptySet()
			_selectedClipUris.value = emptySet()

			// -1 表示正在取得檔案清單，尚未知道總數。
			_scanTotalFiles.value = -1
			_scanScannedFiles.value = 0
			_scanProgressPercent.value = null

			try {
				val result = withContext(Dispatchers.IO) {
					DailyAnalyzer(app).analyze(uri, naming.value) { scanned, total ->
						_scanScannedFiles.value = scanned
						_scanTotalFiles.value = total

						_scanProgressPercent.value = if (total > 0) {
							(scanned * 100 / total).coerceIn(0, 100)
						} else {
							100
						}
					}
				}

				_analysis.value = result

				// 所有有效影片預設勾選。
				_selectedClipUris.value = result.groups
					.filter { it.defaultSelected }
					.flatMap { it.clips }
					.map { it.uri.toString() }
					.toSet()

				// 日期預設選取條件：至少有兩支有效影片，且沒有 FPS 不一致。
				_selectedDates.value = result.groups
					.filter { it.defaultSelected }
					.map { it.date.toString() }
					.toSet()

				if (result.groups.isEmpty() && result.abnormalFiles.isEmpty()) {
					_message.value = localized(R.string.no_clips)
				}
			} catch (error: Exception) {
				_message.value = error.message ?: localized(R.string.scan_error)
			} finally {
				_isAnalyzing.value = false
			}
		}
	}

	fun setDateSelected(date: String, selected: Boolean) {
		val group = _analysis.value?.groups
			?.firstOrNull { it.date.toString() == date }
			?: return

		val current = _selectedClipUris.value.toMutableSet()

		group.clips.forEach { clip ->
			if (selected) {
				current.add(clip.uri.toString())
			} else {
				current.remove(clip.uri.toString())
			}
		}

		_selectedClipUris.value = current
		updateSelectedDates()
	}

	fun setClipSelected(uri: String, selected: Boolean) {
		val current = _selectedClipUris.value.toMutableSet()

		if (selected) {
			current.add(uri)
		} else {
			current.remove(uri)
		}

		_selectedClipUris.value = current
		updateSelectedDates()
	}

	private fun updateSelectedDates() {
		val selectedUris = _selectedClipUris.value

		_selectedDates.value = _analysis.value?.groups
			?.filter { group ->
				group.clips.count { it.uri.toString() in selectedUris } >= 2
			}
			?.map { it.date.toString() }
			?.toSet()
			.orEmpty()
	}

	fun selectAllDates() {
		_selectedClipUris.value = _analysis.value?.groups
			?.flatMap { it.clips }
			?.map { it.uri.toString() }
			?.toSet()
			.orEmpty()

		updateSelectedDates()
	}

	fun clearAllDates() {
		_selectedClipUris.value = emptySet()
		updateSelectedDates()
	}

	fun invertDates() {
		val allUris = _analysis.value?.groups
			?.flatMap { it.clips }
			?.map { it.uri.toString() }
			?.toSet()
			.orEmpty()

		_selectedClipUris.value = allUris - _selectedClipUris.value
		updateSelectedDates()
	}

    fun addCustomUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            val additions = withContext(Dispatchers.IO) {
                uris.distinct().mapNotNull { uri ->
                    try {
                        val (name, size) = queryDocumentDetails(uri)
                        if (!name.isMp4Name() || _customClips.value.any { it.uri == uri }) return@mapNotNull null
                        val permissionPersisted = sourceRepository.persistAccess(uri)
                        val parsed = VideoNameParser.parse(name)
                        if (!permissionPersisted) {
                            VideoClip(uri, name, size, parsed, issue = localized(R.string.file_permission_error))
                        } else {
                            val inspection = VideoInspector.inspect(app, uri)
                            val issue = when {
                                !inspection.isReadable -> inspection.error ?: localized(R.string.unreadable)
                                !inspection.hasAudio -> localized(R.string.no_audio)
                                !FrameSize(inspection.width, inspection.height).isValid -> localized(R.string.unknown_size)
                                else -> null
                            }
                            VideoInspector.toClip(uri, name, size, parsed, inspection).copy(issue = issue)
                        }
                    } catch (error: Exception) {
                        val (name, size) = runCatching { queryDocumentDetails(uri) }
                            .getOrNull() ?: return@mapNotNull null
                        if (!name.isMp4Name()) return@mapNotNull null
                        VideoClip(uri, name, size, VideoNameParser.parse(name), issue = localized(R.string.file_access_error, error.message ?: localized(R.string.unknown_reason)))
                    }
                }
            }
            _customClips.value = _customClips.value + additions
            _customIssues.value = _customClips.value.filter { it.issue != null }
                .map { "${it.displayName}：${it.issue}" }
            _isBusy.value = false
        }
    }

    fun setCustomTurn(uri: Uri, turn: Turn) {
        _customClips.value = _customClips.value.map { clip ->
            if (clip.uri == uri && clip.customEligible) {
                clip.copy(turn = turn)
            } else clip
        }
    }

    fun moveClip(date: String?, from: Int, to: Int) {
        if (date == null) {
            _customClips.value = _customClips.value.moving(from, to)
        } else {
            editDay(date) { it.moving(from, to) }
        }
    }

    fun restoreOrder(date: String) = editDay(date) { it.sortedWith(shootingOrder) }

    private fun editDay(date: String, edit: (List<VideoClip>) -> List<VideoClip>) {
        val analysis = _analysis.value ?: return
        _analysis.value = analysis.copy(groups = analysis.groups.map {
            if (it.date.toString() == date) it.copy(clips = edit(it.clips)) else it
        })
    }

    fun applyPreview(date: String?, turns: Map<Uri, Turn>, selection: Map<Uri, Boolean>,
                     removed: Set<Uri>, trims: Map<Uri, ClipTrim>) {
        fun update(clip: VideoClip) = clip.copy(turn = turns[clip.uri] ?: clip.turn, trim = trims[clip.uri] ?: clip.trim)
        if (date == null) {
            _customClips.value = _customClips.value.filterNot { it.uri in removed }.map(::update)
            _customIssues.value = _customClips.value.filter { it.issue != null }.map { "${it.displayName}：${it.issue}" }
        } else {
            editDay(date) { clips -> clips.map(::update) }
            val selected = _selectedClipUris.value.toMutableSet()
            selection.forEach { (uri, include) ->
                if (include) selected.add(uri.toString()) else selected.remove(uri.toString())
            }
            _selectedClipUris.value = selected
            updateSelectedDates()
        }
    }

    // Finish updating both lists even if the preview is recreated during the provider call.
    internal suspend fun deleteOriginal(clip: VideoClip): Boolean = viewModelScope.async {
        if (_isBusy.value || _isAnalyzing.value || MergeRuntime.state.value.isRunning) return@async false
        _isBusy.value = true
        try {
            val deleted = withContext(Dispatchers.IO) {
                runCatching { sourceRepository.deleteOriginal(clip) }.getOrDefault(false)
            }
            if (!deleted) return@async false
            _analysis.value = _analysis.value?.withoutDocument(clip.uri)
            _selectedClipUris.value = _selectedClipUris.value.filterNot { Uri.parse(it).sameDocument(clip.uri) }.toSet()
            updateSelectedDates()
            _customClips.value = _customClips.value.filterNot { it.uri.sameDocument(clip.uri) }
            _customIssues.value = _customClips.value.filter { it.issue != null }.map { "${it.displayName}：${it.issue}" }
            runCatching { thumbnails.forget(clip) }
            true
        } finally {
            _isBusy.value = false
        }
    }.await()

    fun removeCustomClip(index: Int) {
        val current = _customClips.value.toMutableList()
        if (index !in current.indices) return
        current.removeAt(index)
        _customClips.value = current
        _customIssues.value = current.filter { it.issue != null }.map { "${it.displayName}：${it.issue}" }
    }

    fun clearCustomList() {
        _customClips.value = emptyList()
        _customIssues.value = emptyList()
    }

    fun setTurn(uri: Uri, turn: Turn) {
        val analysis = _analysis.value ?: return
        _analysis.value = analysis.copy(groups = analysis.groups.map { group ->
            group.copy(clips = group.clips.map {
                if (it.uri == uri) it.copy(turn = turn) else it
            })
        })
    }

    fun startDailyMerge(allowUnknownSpace: Boolean = false): StartResult {
        val analysis = _analysis.value ?: return StartResult.Error(localized(R.string.scan_first))
        val selected = analysis.groups.filter { it.date.toString() in _selectedDates.value }
        if (selected.isEmpty()) return StartResult.Error(localized(R.string.pick_date))
		val selectedUris = _selectedClipUris.value

		val jobs = selected.mapNotNull { group ->
			val clips = group.clips.filter {
				it.uri.toString() in selectedUris
			}

			if (clips.size < 2) null else MergeJob(
				label = group.date.toString(),
				outputBaseName = "VideoMerger_${group.date}",
				clips = clips
			)
		}
        if (jobs.isEmpty()) return StartResult.Error(localized(R.string.no_valid_day))
        return startRequest(MergeRequest(MergeMode.DAILY, jobs, sourceTreeUri = _sourceUri.value), allowUnknownSpace)
    }

    fun startCustomMerge(customFileName: String, allowUnknownSpace: Boolean = false): StartResult {
        if (MergeRuntime.state.value.isRunning) return StartResult.Error(localized(R.string.merge_running))
        val valid = _customClips.value.filter { it.customEligible }
        if (valid.size < 2) return StartResult.Error(localized(R.string.custom_too_few))
        valid.mergeIssue()?.let { return StartResult.Error(it) }
        val cleaned = customFileName.trim().ifBlank {
            "VideoMerger_Custom_Merge_${DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.ROOT).format(LocalDateTime.now())}"
        }
        return startRequest(
            MergeRequest(MergeMode.CUSTOM, listOf(MergeJob(localized(R.string.custom), cleaned, valid))),
            allowUnknownSpace
        )
    }

    private fun startRequest(request: MergeRequest, allowUnknownSpace: Boolean): StartResult {
        if (MergeRuntime.state.value.isRunning) return StartResult.Error(localized(R.string.merge_running))
        // Rotated jobs export to a temporary MP4 before copying into MediaStore.
        var largestTemp = 0L
        val estimated = request.jobs.sumOf { job ->
            val bytes = job.clips.sumOf { it.sizeBytes.coerceAtLeast(0L) }
            if (job.clips.requiresTranscoding()) largestTemp = maxOf(largestTemp, bytes)
            bytes
        } + largestTemp
        val free = StorageSpace.availableBytes()
        if (free != null && free < estimated) return StartResult.Error(localized(R.string.no_space))
        if (free == null && !allowUnknownSpace) return StartResult.NeedsUnknownSpaceConfirmation
        try {
            MergeRuntime.prepare(request)
            val intent = Intent(app, MergeForegroundService::class.java)
            ContextCompat.startForegroundService(app, intent)
            return StartResult.Started
        } catch (error: Exception) {
            MergeRuntime.resetAfterServiceFailure(error.message ?: localized(R.string.service_error))
            return StartResult.Error(error.message ?: localized(R.string.service_error))
        }
    }

    fun updateTheme(dark: Boolean) {
        preferences.darkTheme = dark
        _darkTheme.value = dark
    }

    fun updateSound(enabled: Boolean) {
        preferences.soundEnabled = enabled
        _soundEnabled.value = enabled
    }

    fun updateVibration(enabled: Boolean) {
        preferences.vibrationEnabled = enabled
        _vibrationEnabled.value = enabled
    }

    private val _vibrationCount = MutableStateFlow(preferences.vibrationCount)
    val vibrationCount = _vibrationCount.asStateFlow()

    fun updateVibrationCount(count: Int) {
        preferences.vibrationCount = count
        _vibrationCount.value = preferences.vibrationCount
    }

    private val _soundCount = MutableStateFlow(preferences.soundCount)
    val soundCount = _soundCount.asStateFlow()

    fun updateSoundCount(count: Int) {
        preferences.soundCount = count
        _soundCount.value = preferences.soundCount
    }

    fun testSound() = CompletionFeedback.sound(app, soundCount.value)

    fun testVibration() = CompletionFeedback.vibrate(app, vibrationCount.value)

    fun outputFolderAccessible(): Boolean = outputRepository.outputFolderAccessible()


    fun appStorageStats(): AppStorageStats {
        val appInfo = app.applicationInfo
        val apkBytes = runCatching {
            val base = java.io.File(appInfo.sourceDir).length()
            base + (appInfo.splitSourceDirs?.sumOf { java.io.File(it).length() } ?: 0L)
        }.getOrDefault(0L)
        val privateBytes = directorySize(app.dataDir)
        val cacheBytes = directorySize(app.cacheDir)
        return AppStorageStats(
            apkBytes = apkBytes,
            privateBytes = privateBytes,
            cacheBytes = cacheBytes,
            workDataBytes = (privateBytes - cacheBytes).coerceAtLeast(0L),
            outputBytes = outputRepository.totalOutputBytes(),
            freeBytes = StorageSpace.availableBytes()
        )
    }

    fun clearMessage() { _message.value = null }
    fun showMessage(message: String) { _message.value = message }

    private fun queryDocumentDetails(uri: Uri): Pair<String, Long> {
        var name = uri.lastPathSegment.orEmpty()
        var size = 0L
        app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
            }
        }
        return name to size
    }

    private fun resolveTreeName(uri: Uri?): String {
        if (uri == null) return localized(R.string.no_source)
        return runCatching { DocumentFile.fromTreeUri(app, uri)?.name }.getOrNull() ?: uri.lastPathSegment.orEmpty()
    }

    private fun directorySize(file: java.io.File?): Long {
        if (file == null || !file.exists()) return 0L
        return if (file.isFile) file.length() else file.listFiles()?.sumOf { directorySize(it) } ?: 0L
    }

    data class AppStorageStats(
        val apkBytes: Long,
        val privateBytes: Long,
        val cacheBytes: Long,
        val workDataBytes: Long,
        val outputBytes: Long?,
        val freeBytes: Long?
    )

    sealed class StartResult {
        data object Started : StartResult()
        data object NeedsUnknownSpaceConfirmation : StartResult()
        data class Error(val message: String) : StartResult()
    }
}
