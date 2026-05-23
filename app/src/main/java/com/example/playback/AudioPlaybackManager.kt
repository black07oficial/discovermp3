package com.example.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sin

class AudioPlaybackManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null
    
    // Playback state flows
    var onPlaybackCompleted: (() -> Unit)? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs

    private var durationMs = 180000 // default dummy duration
    private var currentUri: String? = null

    // For generative synth
    private val synthLock = Any()
    private var synthJob: Job? = null
    private val synthScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    @Volatile private var isSynthRunning = false

    private var positionJob: Job? = null

    init {
        startPositionTracker()
    }

    private fun startPositionTracker() {
        positionJob?.cancel()
        positionJob = synthScope.launch {
            while (isActive) {
                if (_isPlaying.value) {
                    val currentTrack = mediaPlayer
                    if (currentTrack != null) {
                        try {
                            _currentPositionMs.value = currentTrack.currentPosition
                        } catch (e: Exception) {
                            // ignore when state changes
                        }
                    } else if (isSynthRunning) {
                        // For synth, simulate or advance position manually
                        val newPos = _currentPositionMs.value + 100
                        if (newPos >= durationMs) {
                            _currentPositionMs.value = 0
                            launch(Dispatchers.Main) {
                                onPlaybackCompleted?.invoke()
                            }
                        } else {
                            _currentPositionMs.value = newPos
                        }
                    }
                }
                delay(100)
            }
        }
    }

    fun prepareAndPlay(uriString: String, songDurationMs: Int) {
        stopCurrent()
        currentUri = uriString
        durationMs = songDurationMs
        _currentPositionMs.value = 0

        if (uriString.startsWith("demo_")) {
            // Generative Synth Mode
            playGenerativeSynth(uriString)
        } else {
            // Real physical Media Mode
            playLocalFile(uriString)
        }
    }

    private fun playLocalFile(uriString: String) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, Uri.parse(uriString))
                setOnPreparedListener {
                    start()
                    _isPlaying.value = true
                }
                setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPositionMs.value = 0
                    try {
                        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                        mainHandler.post {
                            onPlaybackCompleted?.invoke()
                        }
                    } catch (e: Exception) {
                        onPlaybackCompleted?.invoke()
                    }
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e("AudioPlayback", "Failed to play physical MP3 $uriString, falling back to synth", e)
            // Fallback to synth if file fails to load
            playGenerativeSynth(uriString)
        }
    }

    private fun playGenerativeSynth(songType: String) {
        isSynthRunning = true
        _isPlaying.value = true
        
        synthJob = synthScope.launch {
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                Log.e("AudioPlayback", "Failed to build AudioTrack", e)
                return@launch
            }

            synchronized(synthLock) {
                audioTrack = track
            }

            try {
                track.play()
            } catch (e: Exception) {
                Log.e("AudioPlayback", "Failed playing audio track", e)
                return@launch
            }

            // Define scale note frequencies based on song
            // Beautiful soft ambient sound scales
            val scale = when (songType) {
                "demo_ekon" -> listOf(130.81, 155.56, 196.00, 220.00, 261.63, 311.13, 392.00) // C minor 7, Ab, Fm vibe (Dreamy, cinematic)
                "demo_matio" -> listOf(146.83, 164.81, 220.00, 246.94, 293.66, 329.63, 440.00) // D major, A, B modal (Uplifting, colorful)
                else -> listOf(110.00, 130.81, 164.81, 174.61, 220.00, 261.63, 329.63) // A Minor, F, C (Deep ambient teal)
            }

            val buffer = ShortArray(1024)
            var phase = 0.0
            var noteIndex = 0
            var noteTimer = 0
            var currentFreq = scale[0]
            var amplitude = 0.3f // low volume soft ambient synth

            while (isSynthRunning) {
                // Change note every 0.6 seconds
                val noteDurationSamples = (0.6 * sampleRate).toInt()
                if (noteTimer >= noteDurationSamples) {
                    noteTimer = 0
                    noteIndex = (noteIndex + 1) % scale.size
                    // Sometimes play chord-like layered frequencies inside note choice
                    currentFreq = scale[noteIndex]
                }

                for (i in buffer.indices) {
                    // Generative synthesis: soft sine wave melody + lower octave base pad
                    val angle1 = 2.0 * Math.PI * currentFreq / sampleRate
                    val angleBase = 2.0 * Math.PI * (currentFreq / 2.0) / sampleRate // 1 octave lower base

                    val sample1 = sin(phase * angle1)
                    val sampleBase = sin(phase * angleBase)
                    
                    // Fade envelope to prevent clicks at note boundaries
                    val envProgress = noteTimer.toFloat() / noteDurationSamples
                    val ampEnvelope = if (envProgress < 0.1f) {
                        envProgress / 0.1f // Fade in
                    } else if (envProgress > 0.8f) {
                        (1.0f - envProgress) / 0.2f // Fade out
                    } else {
                        1.0f
                    }

                    val rawVal = (0.6f * sample1 + 0.4f * sampleBase) * amplitude * ampEnvelope
                    val outVal = (rawVal * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = outVal.toShort()
                    
                    phase += 1.0
                    noteTimer++
                }

                var successWrite = false
                synchronized(synthLock) {
                    if (isSynthRunning && audioTrack != null) {
                        try {
                            track.write(buffer, 0, buffer.size)
                            successWrite = true
                        } catch (e: Exception) {
                            Log.e("AudioPlayback", "Error writing to AudioTrack", e)
                        }
                    }
                }
                if (!successWrite) {
                    break
                }

                // Limit CPU usage
                yield()
            }

            synchronized(synthLock) {
                try {
                    track.stop()
                    track.release()
                } catch (e: Exception) {
                    // already stopped
                }
                if (audioTrack == track) {
                    audioTrack = null
                }
            }
        }
    }

    fun play(fallbackUri: String? = null, fallbackDuration: Int = 180000) {
        if (_isPlaying.value) return

        mediaPlayer?.let {
            it.start()
            _isPlaying.value = true
        } ?: run {
            val uri = currentUri ?: fallbackUri
            val duration = if (currentUri != null) durationMs else fallbackDuration
            if (uri != null) {
                prepareAndPlay(uri, duration)
            }
        }
    }

    fun pause() {
        if (!_isPlaying.value) return

        mediaPlayer?.let {
            it.pause()
            _isPlaying.value = false
        } ?: run {
            // Stop generative synth
            isSynthRunning = false
            synthJob?.cancel()
            _isPlaying.value = false
            synchronized(synthLock) {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (e: Exception) {
                    // ignore
                }
                audioTrack = null
            }
        }
    }

    fun seekTo(positionMs: Int) {
        _currentPositionMs.value = positionMs.coerceIn(0, durationMs)
        mediaPlayer?.let {
            try {
                it.seekTo(_currentPositionMs.value)
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    private fun stopCurrent() {
        _isPlaying.value = false
        
        // Stop Media Player
        mediaPlayer?.let {
            try {
                it.stop()
                it.release()
            } catch (e: Exception) {
                // ignore
            }
            mediaPlayer = null
        }

        // Stop Synth
        isSynthRunning = false
        synthJob?.cancel()
        synthJob = null
        synchronized(synthLock) {
            try {
                audioTrack?.stop()
                audioTrack?.release()
            } catch (e: Exception) {
                // ignore
            }
            audioTrack = null
        }
    }

    fun release() {
        stopCurrent()
        positionJob?.cancel()
    }
}
