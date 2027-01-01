
package com.videomerger.tablet.service

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import com.videomerger.tablet.media.RotatingMerger
import com.videomerger.tablet.model.requiresTranscoding
import android.os.SystemClock
import com.videomerger.tablet.media.NativeMp4Merger
import com.videomerger.tablet.media.VideoInspector
import com.videomerger.tablet.media.mergeIssue
import com.videomerger.tablet.model.MergeItemResult
import com.videomerger.tablet.model.MergeMode
import com.videomerger.tablet.model.MergeRequest
import com.videomerger.tablet.model.ResultStatus
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.ClipTracker
import com.videomerger.tablet.model.ClipProgress
import com.videomerger.tablet.model.encodingReasons
import com.videomerger.tablet.repository.LatestRunLogger
import com.videomerger.tablet.storage.MediaStoreOutputRepository
import com.videomerger.tablet.storage.SafSourceRepository
import com.videomerger.tablet.util.StorageSpace
import java.io.IOException

class MergeCoordinator(private val context: Context) {

    fun execute(request: MergeRequest) {
        val outputRepository = MediaStoreOutputRepository(context)
        val logger = LatestRunLogger(context)
        val engine = NativeMp4Merger(context)

        val startedAt = System.currentTimeMillis()
        val startedElapsed = SystemClock.elapsedRealtime()
        val results = mutableListOf<MergeItemResult>()
        val progress = BatchProgress(
            request.jobs.map { job -> job.clips.sumOf { it.keptDurationUs }.takeIf { job.clips.all { c -> c.keptDurationUs > 0 } } ?: 0L },
            request.jobs.map { job -> job.clips.sumOf { it.sizeBytes }.takeIf { job.clips.all { c -> c.sizeBytes > 0 } } ?: 0L }
        )

        runCatching {
            logger.write(request.mode, startedAt, startedAt, emptyList())
        }

        var stopped = false
        var publishedClips = emptySet<String>()
        var insufficientSpace = false
        var sourceUnavailable = false

        try {
            for ((jobIndex, job) in request.jobs.withIndex()) {
                if (MergeRuntime.shouldStop()) {
                    stopped = true
                    break
                }

                if (
                    request.mode == MergeMode.DAILY &&
                    request.sourceTreeUri != null &&
                    !SafSourceRepository(context).canReadTree(request.sourceTreeUri)
                ) {
                    sourceUnavailable = true

                    request.jobs.drop(jobIndex).forEach { pendingJob ->
                        results += MergeItemResult(
                            pendingJob.label,
                            null,
                            ResultStatus.FAILED,
                            0L,
                            localized(R.string.day_access_lost)
                        )
                    }

                    break
                }

                val jobStartElapsed = SystemClock.elapsedRealtime()
                val expectedBytes = job.clips.sumOf {
                    it.sizeBytes.coerceAtLeast(0L)
                }

                val initialAvailable = StorageSpace.availableBytes()

                if (
                    initialAvailable != null &&
                    expectedBytes > initialAvailable
                ) {
                    results += MergeItemResult(
                        job.label,
                        null,
                        ResultStatus.FAILED,
                        0L,
                        localized(R.string.job_space)
                    )

                    request.jobs.drop(jobIndex + 1).forEach { pendingJob ->
                        results += MergeItemResult(
                            pendingJob.label,
                            null,
                            ResultStatus.FAILED,
                            0L,
                            localized(R.string.day_space)
                        )
                    }

                    insufficientSpace = true
                    break
                }

                MergeRuntime.update {
                    it.copy(
                        isRunning = true,
                        status = localized(R.string.preparing),
                        currentLabel = job.label,
                        currentFile = "",
                        clipProgress = ClipProgress(publishedClips),
                        completedJobs = jobIndex,
                        totalJobs = request.jobs.size,
                        progressPercent = progress.percent(jobIndex, 0.0),
                        currentJobElapsedMs = 0L,
                        currentOutputBytes = 0L,
                        elapsedMs =
                            SystemClock.elapsedRealtime() - startedElapsed
                    )
                }

                // 第一階段：重新檢查來源影片。
                val validClips = mutableListOf<VideoClip>()
                val preflightIssues = mutableListOf<String>()

                for ((index, clip) in job.clips.withIndex()) {
                    if (MergeRuntime.shouldStop()) break

                    val now = SystemClock.elapsedRealtime()

                    MergeRuntime.update {
                        it.copy(
                            status = localized(R.string.reading_source),
                            currentFile = clip.displayName,
                            clipProgress = ClipProgress(publishedClips, number = index + 1, total = job.clips.size),
                            progressPercent = progress.percent(jobIndex, .03 * index / job.clips.size),
                            elapsedMs = now - startedElapsed,
                            currentJobElapsedMs = now - jobStartElapsed
                        )
                    }

                    val inspection = VideoInspector.inspect(
                        context,
                        clip.uri
                    )

                    when {
                        !inspection.isReadable -> {
                            preflightIssues +=
                                "${clip.displayName}：${inspection.error ?: localized(R.string.unreadable)}"
                        }

                        !inspection.hasAudio -> {
                            preflightIssues +=
                                localized(R.string.clip_no_audio, clip.displayName)
                        }

                        else -> {
                            validClips += VideoInspector.toClip(
                                clip.uri,
                                clip.displayName,
                                clip.sizeBytes,
                                clip.parsedName,
                                inspection
                            ).copy(turn = clip.turn, automaticTurn = clip.automaticTurn, trim = clip.trim)
                        }
                    }
                }

                if (MergeRuntime.shouldStop()) {
                    stopped = true
                    break
                }

                if (
                    request.mode == MergeMode.DAILY &&
                    request.sourceTreeUri != null &&
                    !SafSourceRepository(context).canReadTree(request.sourceTreeUri)
                ) {
                    sourceUnavailable = true

                    results += MergeItemResult(
                        job.label,
                        null,
                        ResultStatus.FAILED,
                        0L,
                        localized(R.string.lost_read)
                    )

                    request.jobs.drop(jobIndex + 1).forEach { pendingJob ->
                        results += MergeItemResult(
                            pendingJob.label,
                            null,
                            ResultStatus.FAILED,
                            0L,
                            localized(R.string.day_access_lost)
                        )
                    }

                    break
                }

                val rotating = validClips.requiresTranscoding()
                val formatIssue = validClips.mergeIssue()
                if (formatIssue != null) {
                    results += MergeItemResult(
                        job.label,
                        null,
                        ResultStatus.FAILED,
                        0L,
                        formatIssue
                    )

                    MergeRuntime.update {
                        it.copy(
                            status = localized(R.string.incompatible),
                            currentFile = ""
                        )
                    }

                    continue
                }

                if (validClips.size < 2) {
                    val reason = buildString {
                        append(localized(R.string.recheck_failed))

                        if (preflightIssues.isNotEmpty()) {
                            append("\n")
                            append(preflightIssues.joinToString("\n"))
                        }
                    }

                    results += MergeItemResult(
                        job.label,
                        null,
                        ResultStatus.FAILED,
                        0L,
                        reason
                    )

                    continue
                }

                var created: MediaStoreOutputRepository.CreatedOutput? = null
                var fileDescriptor: android.os.ParcelFileDescriptor? = null

                try {
                    // 所有前置檢查完成後，才建立輸出檔。
                    created = outputRepository.createPendingOutput(
                        job.outputBaseName
                    )

                    MergeRuntime.setActiveOutput(created.uri)

                    fileDescriptor = outputRepository.openForWrite(
                        created.uri
                    )
                    val outputName = created.displayName
                    val tracker = ClipTracker(validClips.map { it.uri.toString() }, publishedClips)
                    val done = tracker.finished()

                    MergeRuntime.update {
                        it.copy(
                            status = localized(R.string.reading_source),
                            currentOutputBytes = 0L
                        )
                    }

                    var lastUiUpdate = 0L
                    var lastSizeCheck = 0L
                    val duration = validClips.sumOf { it.keptDurationUs }.takeIf { validClips.all { c -> c.keptDurationUs > 0 } } ?: 0L
                    val size = validClips.sumOf { it.sizeBytes }.takeIf { validClips.all { c -> c.sizeBytes > 0 } } ?: 0L
                    fun overall(fraction: Double) = progress.percent(jobIndex, .03 + .96 * fraction)

                    val skippedBeforeWrite = if (rotating) {
                        val reasons = encodingReasons(validClips)
                        RotatingMerger(context).merge(validClips, fileDescriptor) { update ->
                            val index = update.input
                            val file = if (index == null) outputName else validClips[index].displayName
                            val clips = if (index == null) done else tracker.processing(index, reasons[index])
                            MergeRuntime.update {
                                it.copy(status = update.status, currentFile = file, clipProgress = clips,
                                    currentOutputBytes = update.bytes,
                                    progressPercent = overall(update.fraction),
                                    elapsedMs = SystemClock.elapsedRealtime() - startedElapsed,
                                    currentJobElapsedMs = SystemClock.elapsedRealtime() - jobStartElapsed)
                            }
                        }
                        emptyList<Pair<String, String>>()
                    } else engine.merge(
                        clips = validClips,
                        outputDescriptor = fileDescriptor.fileDescriptor,
                        shouldStop = {
                            MergeRuntime.shouldStop()
                        },
                        onCurrentFile = { index, checking ->
                            val now = SystemClock.elapsedRealtime()

                            MergeRuntime.update {
                                it.copy(
                                    status = localized(if (checking) R.string.reading_source else R.string.direct_merge),
                                    currentFile = validClips[index].displayName,
                                    clipProgress = if (checking) ClipProgress(publishedClips, number = index + 1, total = validClips.size)
                                        else tracker.processing(index),
                                    elapsedMs = now - startedElapsed,
                                    currentJobElapsedMs = now - jobStartElapsed
                                )
                            }
                        },
                        onOutputProgress = { timeUs, payloadBytesWritten, clipIndex ->
                            val now = SystemClock.elapsedRealtime()

                            if (now - lastUiUpdate >= 200L) {
                                lastUiUpdate = now
                                val fraction = mediaFraction(timeUs, duration, payloadBytesWritten, size, clipIndex, validClips.size)

                                MergeRuntime.update {
                                    it.copy(
                                        status = localized(R.string.direct_merge),
                                        elapsedMs = now - startedElapsed,
                                        currentJobElapsedMs = now - jobStartElapsed,
                                        progressPercent = overall(fraction),
                                        currentOutputBytes = payloadBytesWritten
                                    )
                                }
                            }

                            if (now - lastSizeCheck >= 800L) {
                                lastSizeCheck = now
                                val free = StorageSpace.availableBytes()

                                val expectedRemaining =
                                    (expectedBytes - payloadBytesWritten)
                                        .coerceAtLeast(0L)

                                if (
                                    free != null &&
                                    free < expectedRemaining
                                ) {
                                    insufficientSpace = true

                                    throw IOException(
                                        localized(R.string.low_space_stop)
                                    )
                                }
                            }
                        }
                    ).skippedBeforeWrite

                    if (MergeRuntime.shouldStop()) {
                        throw NativeMp4Merger.MergeStoppedException()
                    }

                    if (
                        request.mode == MergeMode.DAILY &&
                        request.sourceTreeUri != null &&
                        !SafSourceRepository(context).canReadTree(request.sourceTreeUri)
                    ) {
                        sourceUnavailable = true

                        throw IOException(
                            localized(R.string.lost_export)
                        )
                    }

                    MergeRuntime.update {
                        it.copy(status = localized(R.string.mux_done), progressPercent = overall(1.0),
                            currentFile = outputName, clipProgress = done)
                    }

                    fileDescriptor.close()
                    fileDescriptor = null

                    outputRepository.publish(created.uri)
                    publishedClips = done.completed

                    val bytes = outputRepository.querySize(created.uri)

                    val skippedMessages =
                        preflightIssues +
                        skippedBeforeWrite.map {
                            "${it.first}：${it.second}"
                        }

                    val message =
                        if (skippedMessages.isEmpty()) {
                            localized(R.string.merged)
                        } else {
                            localized(R.string.merged_skipped) +
                                skippedMessages.joinToString("；")
                        }

                    results += MergeItemResult(
                        job.label,
                        created.displayName,
                        ResultStatus.SUCCESS,
                        bytes,
                        message
                    )

                } catch (error: NativeMp4Merger.MergeStoppedException) {
                    runCatching {
                        fileDescriptor?.close()
                    }

                    created?.let {
                        outputRepository.updatePendingReason(
                            it.uri,
                            localized(R.string.pending_stop)
                        )
                    }

                    stopped = true

                    results += MergeItemResult(
                        job.label,
                        created?.displayName,
                        ResultStatus.STOPPED,
                        created?.let {
                            outputRepository.querySize(it.uri)
                        } ?: 0L,
                        localized(R.string.stopped_kept)
                    )

                    break

                } catch (error: Exception) {
                    runCatching {
                        fileDescriptor?.close()
                    }

                    created?.let {
                        outputRepository.updatePendingReason(
                            it.uri,
                            localized(R.string.pending_error, error.message ?: error.javaClass.simpleName)
                        )
                    }

                    val detail = buildString {
                        append(job.label)
                        append("\n")
                        append(localized(R.string.output_prefix))
                        append(created?.displayName ?: localized(R.string.not_created))
                        append("\n")
                        append(localized(R.string.reason_prefix))
                        append(error.message ?: error.javaClass.simpleName)

                        if (preflightIssues.isNotEmpty()) {
                            append(localized(R.string.skipped_prefix))
                            append(preflightIssues.joinToString("；"))
                        }
                    }

                    results += MergeItemResult(
                        job.label,
                        created?.displayName,
                        ResultStatus.FAILED,
                        created?.let {
                            outputRepository.querySize(it.uri)
                        } ?: 0L,
                        detail
                    )

                    if (
                        request.mode == MergeMode.DAILY &&
                        request.sourceTreeUri != null &&
                        !SafSourceRepository(context).canReadTree(request.sourceTreeUri)
                    ) {
                        sourceUnavailable = true
                    }

                    if (insufficientSpace) {
                        request.jobs.drop(jobIndex + 1).forEach { pendingJob ->
                            results += MergeItemResult(
                                pendingJob.label,
                                null,
                                ResultStatus.FAILED,
                                0L,
                                localized(R.string.day_space)
                            )
                        }

                        break
                    }

                    if (sourceUnavailable) break

                } finally {
                    MergeRuntime.setActiveOutput(null)
                }

                if (sourceUnavailable) {
                    request.jobs.drop(jobIndex + 1).forEach { pendingJob ->
                        results += MergeItemResult(
                            pendingJob.label,
                            null,
                            ResultStatus.FAILED,
                            0L,
                            localized(R.string.day_access_lost)
                        )
                    }

                    break
                }

                MergeRuntime.update {
                    it.copy(
                        completedJobs = results.size,
                        totalJobs = request.jobs.size,
                        progressPercent = progress.percent(jobIndex, 1.0),
                        elapsedMs =
                            SystemClock.elapsedRealtime() - startedElapsed
                    )
                }
            }

        } catch (error: Exception) {
            results += MergeItemResult(
                localized(R.string.batch),
                null,
                ResultStatus.FAILED,
                0L,
                error.message ?: error.javaClass.simpleName
            )
        }

        if (MergeRuntime.shouldStop()) {
            stopped = true
        }

        val endedAt = System.currentTimeMillis()

        val finalStatus = when {
            stopped -> localized(R.string.user_stopped)
            sourceUnavailable -> localized(R.string.source_unavailable)

            results.isNotEmpty() &&
                results.all { it.status == ResultStatus.SUCCESS } ->
                localized(R.string.all_success)

            results.isNotEmpty() &&
                results.none { it.status == ResultStatus.SUCCESS } ->
                localized(R.string.all_failed)

            else -> localized(R.string.partial)
        }

        runCatching {
            logger.write(
                request.mode,
                startedAt,
                endedAt,
                results
            )
        }

        val combinedError = results
            .filter { it.status != ResultStatus.SUCCESS }
            .joinToString("\n\n") { it.message }
            .takeIf { it.isNotBlank() }

        MergeRuntime.update {
            it.copy(
                isRunning = false,
                clipProgress = ClipProgress(),
                currentFile = "",
                status = if (insufficientSpace) {
                    localized(R.string.storage_full)
                } else {
                    finalStatus
                },
                progressPercent = if (stopped || results.any { result -> result.status != ResultStatus.SUCCESS }) {
                    it.progressPercent
                } else {
                    100
                },
                completedJobs = results.count {
                    result -> result.status != ResultStatus.STOPPED
                },
                totalJobs = request.jobs.size,
                elapsedMs =
                    SystemClock.elapsedRealtime() - startedElapsed,
                currentOutputBytes = null,
                results = results.toList(),
                finished = true,
                wasStopped = stopped,
                errorDetails = combinedError
            )
        }
    }
}
