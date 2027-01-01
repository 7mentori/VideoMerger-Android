
package com.videomerger.tablet.repository

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import android.net.Uri
import com.videomerger.tablet.media.VideoInspector
import android.media.MediaMetadataRetriever
import com.videomerger.tablet.media.FilenameRecognizer
import com.videomerger.tablet.media.NameError
import com.videomerger.tablet.media.NamingOptions
import com.videomerger.tablet.media.recordingDate
import com.videomerger.tablet.model.DateSource
import com.videomerger.tablet.model.DailyAnalysis
import com.videomerger.tablet.model.DailyGroup
import com.videomerger.tablet.model.ScanIssue
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.shootingOrder
import com.videomerger.tablet.model.orientDaily
import com.videomerger.tablet.storage.SafSourceRepository
import com.videomerger.tablet.storage.MediaStoreOutputRepository
import java.time.LocalDate

class DailyAnalyzer(private val context: Context) {

    private val sourceRepository = SafSourceRepository(context)
    private val outputRepository = MediaStoreOutputRepository(context)

    fun analyze(
        treeUri: Uri,
        options: NamingOptions = NamingOptions(),
        onProgress: (scanned: Int, total: Int) -> Unit = { _, _ -> }
    ): DailyAnalysis {
        if (!sourceRepository.canReadTree(treeUri)) {
            throw SecurityException(
                localized(R.string.folder_lost)
            )
        }

        val children = try {
            sourceRepository.listFirstLevelMp4(treeUri)
        } catch (error: Exception) {
            throw SecurityException(
                localized(R.string.folder_error, error.message ?: localized(R.string.access_failed)),
                error
            )
        }

        val total = children.size
        var scanned = 0

        // 檔案清單取得後，先回報一次總數。
        onProgress(0, total)

        val groupedValid = linkedMapOf<LocalDate, MutableList<VideoClip>>()
        val groupedSkipped = linkedMapOf<LocalDate, MutableList<ScanIssue>>()
        val abnormal = mutableListOf<ScanIssue>()

        val cache = context.getSharedPreferences("daily_scan_v1", Context.MODE_PRIVATE)
        val snapshot = cache.edit().clear()
        val recognizer = FilenameRecognizer(options)
        val sources = mutableMapOf<DateSource, Int>()
        for (child in children) {
            try {
                val key = ScanMetadata.key(child.uri.toString(), child.name, child.sizeBytes, child.modified)
                val match = recognizer.match(child.name)
                val parsed = recognizer.resolve(match, child.modified) {
                    val dateKey = key?.let { "date:$it" }
                    val raw = dateKey?.let { cache.getString(it, null) } ?: runCatching {
                        MediaMetadataRetriever().use { reader ->
                            reader.setDataSource(context, child.uri)
                            reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE).orEmpty()
                        }
                    }.getOrNull()
                    if (dateKey != null && raw != null) snapshot.putString(dateKey, raw)
                    recordingDate(raw)
                }

                if (parsed == null) {
                    abnormal += ScanIssue(
                        name = child.name,
                        reason = localized(when (match.error) {
                            NameError.AMBIGUOUS -> R.string.rule_ambiguous
                            NameError.INVALID -> R.string.rule_bad_date
                            else -> R.string.rule_no_date
                        }),
                        uri = child.uri
                    )
                    continue
                }

                sources[parsed.source] = (sources[parsed.source] ?: 0) + 1
                val cached = key?.let { ScanMetadata.decode(cache.getString(it, null)) }
                val inspection = cached ?: VideoInspector.inspect(context, child.uri, includeSignature = false)

                val issue = when {
                    !inspection.isReadable ->
                        inspection.error ?: localized(R.string.unreadable_mp4)

                    !inspection.hasVideo ->
                        localized(R.string.no_video)

                    !inspection.hasAudio ->
                        localized(R.string.skipped_audio)

                    inspection.frameRate == null ||
                        inspection.frameRate <= 0 ->
                        localized(R.string.unknown_fps)

                    else -> null
                }

                if (issue != null) {
                    groupedSkipped.getOrPut(parsed.date) {
                        mutableListOf()
                    } += ScanIssue(
                        name = child.name,
                        reason = issue,
                        uri = child.uri
                    )
                    continue
                }

                if (key != null && inspection.width > 0 && inspection.height > 0) {
                    snapshot.putString(key, ScanMetadata.encode(inspection))
                }
                groupedValid.getOrPut(parsed.date) {
                    mutableListOf()
                } += VideoInspector.toClip(
                    child.uri,
                    child.name,
                    child.sizeBytes,
                    parsed,
                    inspection
                )
            } finally {
                // 進度僅計入 MP4，包含檔名異常的影片。
                scanned++
                onProgress(scanned, total)
            }
        }

        snapshot.apply()

        val allDates = (groupedValid.keys + groupedSkipped.keys)
            .distinct()
            .sorted()

        val existingDates = outputRepository.existingCompletedDailyDates()

        val groups = allDates.map { date ->
            val valid = groupedValid[date].orEmpty().orientDaily().sortedWith(shootingOrder)

            val skipped = groupedSkipped[date].orEmpty().toMutableList()

            // 同一天必須使用相同 FPS；不同日期可以使用不同 FPS。
			val frameRates = valid.mapNotNull {
				VideoInspector.normalizeFrameRate(it.frameRate)
			}.distinct().sorted()

            val hasMixedFrameRates = frameRates.size > 1

            if (hasMixedFrameRates) {
                skipped += ScanIssue(
                    name = localized(R.string.day_clips),
                    isDayIssue = true,
                    reason = localized(R.string.day_fps_detail, frameRates.joinToString(", "))
                )
            }

            val alreadyOutput = date in existingDates

            DailyGroup(
                date = date,
                clips = valid,
                skipped = skipped,
                hasIneligibleFiles = hasMixedFrameRates,
                alreadyOutput = alreadyOutput,
                defaultSelected = false
            )
        }

        val warnings = buildList {
            if (groups.isEmpty() && abnormal.isEmpty()) {
                add(localized(R.string.no_clips))
            }

            if (groups.any { it.validCount < 2 }) {
                add(localized(R.string.few_dates))
            }

            if (groups.any { it.hasIneligibleFiles }) {
                add(localized(R.string.mixed_dates))
            }
        }

        return DailyAnalysis(
            groups = groups,
            abnormalFiles = abnormal,
            scannedFileCount = scanned,
            dateSources = sources,
            warnings = warnings
        )
    }
}
