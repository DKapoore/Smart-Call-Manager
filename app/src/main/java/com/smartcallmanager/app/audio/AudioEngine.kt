package com.smartcallmanager.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.os.Build
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/**
 * Records local voicemail greetings strictly into app-private internal storage
 * (`context.filesDir/greetings/sim_{slot}.m4a`).
 * Never used to fake incoming cellular call recordings.
 */
class GreetingAudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentOutputFile: File? = null

    fun greetingsDir(): File {
        return File(context.filesDir, "greetings").apply { mkdirs() }
    }

    fun getGreetingFile(simSlot: Int): File {
        return File(greetingsDir(), "greeting_sim_${simSlot}.m4a")
    }

    fun startRecording(simSlot: Int): Result<File> {
        stopRecording()
        return runCatching {
            val outFile = getGreetingFile(simSlot)
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(96_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentOutputFile = outFile
            outFile
        }
    }

    fun readNormalizedAmplitude(): Float {
        val raw = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
        return (raw / 32767f).coerceIn(0.08f, 1f)
    }

    fun stopRecording(): File? {
        val out = currentOutputFile
        runCatching {
            recorder?.stop()
        }
        runCatching {
            recorder?.release()
        }
        recorder = null
        return out
    }

    fun deleteGreeting(simSlot: Int): Boolean {
        val file = getGreetingFile(simSlot)
        return if (file.exists()) file.delete() else true
    }

    fun totalStorageBytes(): Long {
        val gBytes = greetingsDir().listFiles()?.sumOf { it.length() } ?: 0L
        val vDir = File(context.filesDir, "voicemails")
        val vBytes = vDir.listFiles()?.sumOf { it.length() } ?: 0L
        return gBytes + vBytes
    }
}

/**
 * Local MediaPlayer wrapper for greeting previews and VoiceMessage playback with
 * play, pause, resume, seek (±10s or arbitrary ms), and speed (1.0x / 1.5x / 2.0x).
 */
class VoiceMessagePlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var currentPath: String? = null
    private var playbackSpeed: Float = 1.0f

    fun playFile(
        filePath: String,
        speed: Float = 1.0f,
        onCompletion: () -> Unit = {}
    ): Result<Unit> {
        return runCatching {
            val file = File(filePath)
            if (!file.exists()) {
                throw IllegalStateException("Local audio file not available for demo sample.")
            }
            release()
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                prepare()
                playbackParams = PlaybackParams().setSpeed(speed)
                setOnCompletionListener { onCompletion() }
                start()
            }
            mediaPlayer = mp
            currentPath = filePath
            playbackSpeed = speed
        }
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        }
    }

    fun resume() {
        runCatching {
            mediaPlayer?.let {
                it.playbackParams = PlaybackParams().setSpeed(playbackSpeed)
                it.start()
            }
        }
    }

    fun seekByMs(deltaMs: Int) {
        runCatching {
            mediaPlayer?.let { mp ->
                val target = (mp.currentPosition + deltaMs).coerceIn(0, mp.duration)
                mp.seekTo(target)
            }
        }
    }

    fun seekToMs(positionMs: Int) {
        runCatching {
            mediaPlayer?.let { mp ->
                mp.seekTo(positionMs.coerceIn(0, mp.duration))
            }
        }
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.playbackParams = PlaybackParams().setSpeed(speed)
                }
            }
        }
    }

    fun currentPositionMs(): Int = runCatching { mediaPlayer?.currentPosition ?: 0 }.getOrDefault(0)
    fun durationMs(): Int = runCatching { mediaPlayer?.duration ?: 0 }.getOrDefault(0)
    fun isPlaying(): Boolean = runCatching { mediaPlayer?.isPlaying ?: false }.getOrDefault(false)

    fun release() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        currentPath = null
    }
}

/**
 * Generates clean PCM preview tones for Voicemail Beep Settings (800 Hz, Soft Chime, Double Pulse).
 */
class BeepToneGenerator {
    fun playPreview(option: String) {
        Thread {
            when (option) {
                "Soft Chime" -> {
                    playSine(587.33, 220)
                    playSine(880.0, 280)
                }
                "Double Pulse" -> {
                    playSine(760.0, 140)
                    Thread.sleep(70)
                    playSine(760.0, 140)
                }
                else -> {
                    playSine(800.0, 320)
                }
            }
        }.start()
    }

    private fun playSine(freqHz: Double, durationMs: Int) {
        val sampleRate = 44_100
        val count = (sampleRate * durationMs / 1000.0).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val env = when {
                i < 400 -> i / 400.0
                i > count - 400 -> (count - i) / 400.0
                else -> 1.0
            }
            val sample = sin(2.0 * PI * i * freqHz / sampleRate) * env
            pcm[i] = (sample * Short.MAX_VALUE * 0.25).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        runCatching {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 40)
            track.stop()
            track.release()
        }
    }
}
