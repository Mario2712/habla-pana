package app.hablapana.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Eine Aufnahme der Sprechprobe. Dateiname: kapitel-N_JJJJ-MM-TT_HH-mm.m4a */
data class Recording(val file: File, val chapter: Int, val label: String)

/** Nimmt die Sprechproben auf (AAC, im App-Speicher) und spielt sie ab. */
class Recorder(private val context: Context) {
    private val dir = File(context.filesDir, "sprechproben").apply { mkdirs() }
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var current: File? = null

    fun list(chapter: Int): List<Recording> =
        dir.listFiles { f -> f.name.startsWith("kapitel-${chapter}_") && f.extension == "m4a" }.orEmpty()
            .sortedByDescending { it.name }
            .map { f -> Recording(f, chapter, label(f.nameWithoutExtension.substringAfter('_'))) }

    private fun label(stamp: String): String = runCatching {
        val t = LocalDateTime.parse(stamp, STAMP)
        t.format(DateTimeFormatter.ofPattern("d.M.yyyy, HH:mm"))
    }.getOrDefault(stamp)

    /** Startet eine Aufnahme; sie endet von selbst nach [maxSeconds]. */
    fun start(chapter: Int, maxSeconds: Int, onAutoStop: () -> Unit) {
        stopPlaying()
        val file = File(dir, "kapitel-${chapter}_${LocalDateTime.now().format(STAMP)}.m4a")
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setAudioSamplingRate(44_100)
        r.setAudioEncodingBitRate(64_000)
        r.setMaxDuration(maxSeconds * 1000)
        r.setOutputFile(file.absolutePath)
        r.setOnInfoListener { _, what, _ ->
            if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) { stop(); onAutoStop() }
        }
        r.prepare()
        r.start()
        recorder = r
        current = file
    }

    fun stop() {
        val r = recorder ?: return
        recorder = null
        val ok = runCatching { r.stop() }.isSuccess
        r.release()
        if (!ok) current?.delete()
        current = null
    }

    val isRecording: Boolean get() = recorder != null

    fun play(file: File, onDone: () -> Unit) {
        stopPlaying()
        player = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener { onDone(); stopPlaying() }
            prepare()
            start()
        }
    }

    fun stopPlaying() {
        player?.runCatching { stop() }
        player?.release()
        player = null
    }

    fun delete(recording: Recording) = recording.file.delete()

    fun release() {
        stop()
        stopPlaying()
    }

    companion object {
        private val STAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
    }
}
