package org.daystack.phone.helpers

import android.content.ContentValues
import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records the microphone while a call is on screen. Android gives apps no access to the
 * other side of a call, so the far end is only captured when the speaker is on.
 * Files go to Music/Call recordings (app folder before Android 10).
 */
class CallRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var pfd: ParcelFileDescriptor? = null
    val isRecording get() = recorder != null

    fun start(label: String): Boolean {
        if (isRecording) return true
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val name = "Call_${label.filter { it.isLetterOrDigit() }.take(24)}_$stamp.m4a"
        return try {
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(96000)
            r.setAudioSamplingRate(44100)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, name)
                    put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                    put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/Call recordings")
                }
                val uri = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                pfd = context.contentResolver.openFileDescriptor(uri, "w")
                r.setOutputFile(pfd!!.fileDescriptor)
            } else {
                val dir = File(context.getExternalFilesDir(null), "Call recordings").apply { mkdirs() }
                r.setOutputFile(File(dir, name).absolutePath)
            }
            r.prepare()
            r.start()
            recorder = r
            true
        } catch (e: Exception) {
            release()
            false
        }
    }

    /** Stops and keeps the file. Returns false if nothing usable was recorded. */
    fun stop(): Boolean {
        val r = recorder ?: return false
        val ok = try {
            r.stop()
            true
        } catch (e: RuntimeException) {
            false // stopped too early, no audio written
        }
        release()
        return ok
    }

    private fun release() {
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
        try { pfd?.close() } catch (_: Exception) {}
        pfd = null
    }
}
