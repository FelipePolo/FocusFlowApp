package com.fpstudio.focusflow.data.sensor

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import com.fpstudio.focusflow.domain.sensor.AudioLevelTracker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.math.log10

class AudioLevelTrackerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AudioLevelTracker {

    @SuppressLint("MissingPermission")
    override fun observeNoiseLevel(): Flow<Float> = flow {
        var recorder: MediaRecorder? = null
        try {
            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            
            // Output to nowhere, we just want amplitude
            val tempFile = java.io.File(context.cacheDir, "noise_tracker.3gp")
            recorder.setOutputFile(tempFile.absolutePath)
            
            recorder.prepare()
            recorder.start()

            while (true) {
                val amplitude = recorder.maxAmplitude
                if (amplitude > 0) {
                    // Convert raw amplitude to an approximate dB value
                    val db = 20 * log10(amplitude.toDouble())
                    emit(db.toFloat())
                } else {
                    emit(0f)
                }
                delay(1000L) // Polling every 1 second
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emit(0f)
        } finally {
            try {
                recorder?.stop()
                recorder?.release()
                // Clean up the temp file to avoid accumulating cache garbage
                java.io.File(context.cacheDir, "noise_tracker.3gp").delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
