package com.example.spotifly.player

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.audiofx.PresetReverb
import android.media.audiofx.Visualizer
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Max-Dev Mode real-time audio engine:
 * - 28-band FFT audio spectrum + bass energy via Android Visualizer
 * - PresetReverb + 8D spatial orbit state
 * - Procedural Abyssal Ambient Mixer (Ocean, Rain, Vinyl) via AudioTrack
 */
class MaxDevAudioEngine private constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _audioSessionId = MutableStateFlow(0)
    val audioSessionId: StateFlow<Int> = _audioSessionId.asStateFlow()

    private val _spectrumBands = MutableStateFlow(List(28) { 0f })
    val spectrumBands: StateFlow<List<Float>> = _spectrumBands.asStateFlow()

    private val _bassEnergy = MutableStateFlow(0f)
    val bassEnergy: StateFlow<Float> = _bassEnergy.asStateFlow()

    private val _orbitAngleDeg = MutableStateFlow(0f)
    val orbitAngleDeg: StateFlow<Float> = _orbitAngleDeg.asStateFlow()

    private val _visualizerStatus = MutableStateFlow("Idle")
    val visualizerStatus: StateFlow<String> = _visualizerStatus.asStateFlow()

    private var visualizer: Visualizer? = null
    private var presetReverb: PresetReverb? = null
    private var visualizerJob: Job? = null
    private var orbitJob: Job? = null
    private var ambientJob: Job? = null

    private var reactiveEnabled = false
    private var isPlayingNow = false
    private var reverbEnabled = false
    private var spatial8DEnabled = false
    private var ambientMode = "OFF"
    private var ambientVolume = 0.35f

    fun updatePlaybackState(sessionId: Int, isPlaying: Boolean) {
        if (sessionId > 0 && sessionId != _audioSessionId.value) {
            _audioSessionId.value = sessionId
            attachReverb(sessionId)
        }
        isPlayingNow = isPlaying
        syncVisualizer()
    }

    fun setAudioReactive(enabled: Boolean) {
        reactiveEnabled = enabled
        syncVisualizer()
    }

    fun setReverbAndSpatial(reverb: Boolean, spatial8D: Boolean) {
        reverbEnabled = reverb
        spatial8DEnabled = spatial8D
        applyReverb()
        syncOrbit()
    }

    fun setAmbient(mode: String, volume: Float) {
        val modeChanged = ambientMode != mode
        ambientMode = mode
        ambientVolume = volume.coerceIn(0f, 1f)
        if (mode == "OFF") {
            ambientJob?.cancel()
            ambientJob = null
        } else if (modeChanged || ambientJob?.isActive != true) {
            startAmbientLoop()
        }
    }

    private fun attachReverb(sessionId: Int) {
        runCatching { presetReverb?.release() }
        presetReverb = runCatching {
            PresetReverb(0, sessionId).apply {
                preset = PresetReverb.PRESET_LARGEHALL
            }
        }.getOrNull()
        applyReverb()
    }

    private fun applyReverb() {
        runCatching {
            presetReverb?.let { rev ->
                val active = reverbEnabled || spatial8DEnabled
                rev.preset = if (spatial8DEnabled) PresetReverb.PRESET_PLATE else PresetReverb.PRESET_LARGEHALL
                rev.enabled = active
            }
        }
    }

    private fun syncOrbit() {
        if (!spatial8DEnabled) {
            orbitJob?.cancel()
            orbitJob = null
            _orbitAngleDeg.value = 0f
            return
        }
        if (orbitJob?.isActive == true) return
        orbitJob = scope.launch {
            var angle = 0f
            while (isActive && spatial8DEnabled) {
                if (isPlayingNow) {
                    angle = (angle + 2.4f) % 360f
                    _orbitAngleDeg.value = angle
                }
                delay(40L)
            }
        }
    }

    private fun syncVisualizer() {
        if (!reactiveEnabled || !isPlayingNow) {
            visualizerJob?.cancel()
            visualizerJob = null
            releaseVisualizer()
            _bassEnergy.value = 0f
            _spectrumBands.value = List(28) { 0f }
            _visualizerStatus.value = if (reactiveEnabled) "Waiting for playback" else "Off"
            return
        }
        if (visualizerJob?.isActive == true) return
        visualizerJob = scope.launch {
            val sid = _audioSessionId.value
            val attached = if (sid > 0) attachVisualizer(sid) else false
            if (attached) {
                _visualizerStatus.value = "Live FFT (session $sid)"
            } else {
                _visualizerStatus.value = "Fallback beat envelope"
            }

            val fft = ByteArray(512)
            val rawBands = FloatArray(28)
            val bands = FloatArray(28)
            var peakEnvelope = 10f
            var t = 0f
            while (isActive && reactiveEnabled && isPlayingNow) {
                val vis = visualizer
                if (vis != null) {
                    val ok = runCatching { vis.getFft(fft) == Visualizer.SUCCESS }.getOrDefault(false)
                    if (ok) {
                        var frameMax = 0f
                        for (i in rawBands.indices) {
                            val from = Math.pow(250.0, i / 28.0).toInt().coerceIn(1, 254)
                            val to = Math.pow(250.0, (i + 1) / 28.0).toInt().coerceAtLeast(from + 1).coerceAtMost(255)
                            var power = 0.0
                            for (bin in from until to) {
                                val re = fft[bin * 2].toDouble()
                                val im = fft[bin * 2 + 1].toDouble()
                                power += re * re + im * im
                            }
                            val rms = sqrt(power / (to - from).coerceAtLeast(1))
                            val tilt = 1.0 + i * 0.075
                            val boosted = (rms * tilt - 0.35).coerceAtLeast(0.0).toFloat()
                            rawBands[i] = boosted
                            if (boosted > frameMax) frameMax = boosted
                        }
                        peakEnvelope = kotlin.math.max(peakEnvelope * 0.992f, frameMax.coerceAtLeast(8f))
                        val denom = ln(1.0 + peakEnvelope * 1.35)
                        for (i in bands.indices) {
                            val norm = if (denom > 0.001) {
                                (ln(1.0 + rawBands[i] * 1.35) / denom).toFloat().coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            val target = Math.pow(norm.toDouble(), 0.85).toFloat().coerceIn(0f, 1f)
                            val coeff = if (target > bands[i]) 0.75f else 0.28f
                            bands[i] = bands[i] + (target - bands[i]) * coeff
                        }
                        _spectrumBands.value = bands.toList()
                        _bassEnergy.value = ((bands[0] + bands[1] + bands[2] + bands[3]) / 4f).coerceIn(0f, 1f)
                        delay(25L)
                        continue
                    }
                }
                // Fallback rhythmic envelope when device restricts Visualizer
                t += 0.16f
                val pulse = ((sin(t.toDouble()) * 0.5 + 0.5) * 0.65 + (sin(t * 2.1) * 0.5 + 0.5) * 0.35).toFloat()
                for (i in bands.indices) {
                    val wave = ((sin((t + i * 0.28f).toDouble()) * 0.5 + 0.5) * pulse).toFloat()
                    bands[i] = wave.coerceIn(0f, 1f)
                }
                _spectrumBands.value = bands.toList()
                _bassEnergy.value = pulse.coerceIn(0f, 1f)
                delay(25L)
            }
        }
    }

    private fun attachVisualizer(sessionId: Int): Boolean {
        releaseVisualizer()
        return runCatching {
            val v = Visualizer(sessionId)
            v.enabled = false
            v.captureSize = 512.coerceIn(
                Visualizer.getCaptureSizeRange()[0],
                Visualizer.getCaptureSizeRange()[1]
            )
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN) {
                v.scalingMode = Visualizer.SCALING_MODE_NORMALIZED
            }
            v.enabled = true
            visualizer = v
            true
        }.getOrElse {
            Log.d(TAG, "Visualizer unavailable: ${it.message}")
            false
        }
    }

    private fun releaseVisualizer() {
        runCatching { visualizer?.release() }
        visualizer = null
    }

    private fun startAmbientLoop() {
        ambientJob?.cancel()
        ambientJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val bufSamples = 2048
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufSamples * 2)

            val track = runCatching {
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val pcm = ShortArray(bufSamples)
            var brown = 0f
            var phase = 0.0
            runCatching { track.play() }

            try {
                while (isActive && ambientMode != "OFF") {
                    val vol = ambientVolume
                    when (ambientMode) {
                        "OCEAN" -> {
                            for (i in pcm.indices) {
                                val white = Random.nextFloat() * 2f - 1f
                                brown = (brown + 0.02f * white).coerceIn(-1f, 1f) / 1.02f
                                phase += 2.0 * PI * 0.14 / sampleRate
                                val wave = (0.55 + 0.45 * sin(phase)).toFloat()
                                pcm[i] = (brown * wave * vol * 16000f).toInt().coerceIn(-32767, 32767).toShort()
                            }
                        }
                        "RAIN" -> {
                            var prev = 0f
                            for (i in pcm.indices) {
                                val white = Random.nextFloat() * 2f - 1f
                                val filtered = (white - prev) * 0.38f
                                prev = white
                                val drop = if (Random.nextInt(900) == 0) (Random.nextFloat() * 0.5f) else 0f
                                pcm[i] = ((filtered + drop) * vol * 14000f).toInt().coerceIn(-32767, 32767).toShort()
                            }
                        }
                        "VINYL" -> {
                            for (i in pcm.indices) {
                                val hiss = (Random.nextFloat() * 2f - 1f) * 0.12f
                                val crackle = if (Random.nextInt(1400) == 0) (Random.nextFloat() * 2f - 1f) * 0.85f else 0f
                                pcm[i] = ((hiss + crackle) * vol * 14000f).toInt().coerceIn(-32767, 32767).toShort()
                            }
                        }
                        else -> pcm.fill(0)
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    companion object {
        private const val TAG = "MaxDevAudioEngine"

        @Volatile
        private var instance: MaxDevAudioEngine? = null

        fun getInstance(): MaxDevAudioEngine =
            instance ?: synchronized(this) {
                instance ?: MaxDevAudioEngine().also { instance = it }
            }
    }
}
