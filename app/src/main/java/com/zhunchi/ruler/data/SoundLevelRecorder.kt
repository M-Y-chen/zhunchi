package com.zhunchi.ruler.data

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.zhunchi.ruler.core.SoundLevelMath
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SoundLevelFrame(
    val rmsDbfs: Double,
    val peakDbfs: Double,
    val silent: Boolean,
)

/**
 * Streams short PCM buffers from the microphone and emits only derived levels.
 * No raw audio is written to disk or sent anywhere. Call [stop] as soon as the
 * meter leaves the foreground; the AudioRecord instance is always released.
 */
class SoundLevelRecorder {
    private var job: Job? = null

    @SuppressLint("MissingPermission")
    fun start(
        scope: CoroutineScope,
        onFrame: (SoundLevelFrame) -> Unit,
        onError: (String) -> Unit,
    ) {
        stop()
        job = scope.launch(Dispatchers.IO) {
            val sampleRate = SAMPLE_RATE_HZ
            val minBuffer = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minBuffer <= 0) {
                withContext(Dispatchers.Main) { onError("本机麦克风初始化失败，无法测量。") }
                return@launch
            }
            val record = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBuffer, READ_SAMPLES * 2 * 2),
                )
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { onError("无法打开麦克风，请稍后重试。") }
                return@launch
            }
            try {
                if (record.state != AudioRecord.STATE_INITIALIZED) {
                    withContext(Dispatchers.Main) { onError("本机麦克风不可用，无法测量。") }
                    return@launch
                }
                record.startRecording()
                val buffer = ShortArray(READ_SAMPLES)
                while (isActive) {
                    val read = record.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        val rms = SoundLevelMath.rms(buffer, read)
                        val peak = SoundLevelMath.peakAbs(buffer, read)
                        val frame = SoundLevelFrame(
                            rmsDbfs = SoundLevelMath.dbfsFromRms(rms),
                            peakDbfs = SoundLevelMath.dbfsFromAmplitude(peak),
                            silent = SoundLevelMath.isSilent(rms),
                        )
                        withContext(Dispatchers.Main) { onFrame(frame) }
                    } else if (read < 0) {
                        throw IllegalStateException("AudioRecord read failed: $read")
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                withContext(NonCancellable + Dispatchers.Main) {
                    onError("麦克风读取中断，请重新开始测量。")
                }
            } finally {
                try {
                    record.stop()
                } catch (_: Exception) {
                    // The recorder may already be stopped after a device error.
                }
                record.release()
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private companion object {
        const val SAMPLE_RATE_HZ = 48_000
        const val READ_SAMPLES = 2_048
    }
}
