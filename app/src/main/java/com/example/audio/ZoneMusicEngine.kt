package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.catalog.MusicThemeId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Original, royalty-free procedural background music engine tailored per zoo zone.
 * Runs directly on-device via AudioTrack with smooth crossfades and zero external URLs.
 */
class ZoneMusicEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null

    @Volatile
    private var targetTheme: MusicThemeId = MusicThemeId.DINO_ADVENTURE

    @Volatile
    private var activeTheme: MusicThemeId = MusicThemeId.DINO_ADVENTURE

    @Volatile
    private var isPlaying: Boolean = false

    @Volatile
    private var masterVolume: Float = 0.65f

    @Volatile
    private var fadeGain: Float = 1.0f

    fun start(theme: MusicThemeId = targetTheme) {
        targetTheme = theme
        activeTheme = theme
        isPlaying = true
        if (playbackJob?.isActive == true) return

        playbackJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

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
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            try {
                track.play()
                val chunkSize = 1024
                val buffer = ShortArray(chunkSize)
                var sampleIndex = 0L
                val rng = Random(42)

                while (isActive) {
                    if (!isPlaying) {
                        buffer.fill(0)
                        track.write(buffer, 0, chunkSize)
                        continue
                    }

                    for (i in 0 until chunkSize) {
                        // Smooth crossfade whenever targetTheme switches
                        if (activeTheme != targetTheme) {
                            fadeGain -= 0.0005f
                            if (fadeGain <= 0.0f) {
                                fadeGain = 0.0f
                                activeTheme = targetTheme
                            }
                        } else if (fadeGain < 1.0f) {
                            fadeGain = (fadeGain + 0.0005f).coerceAtMost(1.0f)
                        }

                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val rawSample = synthesize(activeTheme, t, rng)
                        val scaled = (rawSample * masterVolume * fadeGain * 0.42f).coerceIn(-0.98f, 0.98f)
                        buffer[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }

                    track.write(buffer, 0, chunkSize)
                }
            } catch (_: Exception) {
                // Ignore AudioTrack stop/release races cleanly
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun setTheme(theme: MusicThemeId) {
        targetTheme = theme
    }

    fun setPlaying(playing: Boolean) {
        isPlaying = playing
        if (playing && playbackJob?.isActive != true) {
            start(targetTheme)
        }
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
    }

    fun release() {
        isPlaying = false
        playbackJob?.cancel()
        scope.cancel()
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun synthesize(theme: MusicThemeId, t: Double, rng: Random): Float {
        return when (theme) {
            MusicThemeId.DINO_ADVENTURE -> synthDinoAdventure(t)
            MusicThemeId.SAVANNA_GROOVE -> synthSavannaGroove(t)
            MusicThemeId.RAINFOREST_CHIMES -> synthRainforest(t, rng)
            MusicThemeId.OCEAN_SWELLS -> synthOcean(t)
            MusicThemeId.ARCTIC_CRYSTAL -> synthArctic(t, rng)
            MusicThemeId.REPTILE_PULSE -> synthReptile(t, rng)
        }
    }

    // Sweeping original prehistoric orchestral adventure theme (warm fifths, rising horn motif, timpani pulse)
    private fun synthDinoAdventure(t: Double): Float {
        val beatDur = 0.62 // stately adventure tempo
        val barPos = (t / beatDur) % 16.0
        val step = barPos.toInt()
        val frac = barPos - step

        val melodyNotes = intArrayOf(
            58, 57, 58, 62, 65, 65, 67, 65,
            62, 60, 58, 62, 60, 58, 57, 55
        )
        val bassRoots = intArrayOf(46, 46, 46, 46, 41, 41, 43, 43, 46, 46, 48, 48, 41, 41, 43, 43)

        val melFreq = midiToFreq(melodyNotes[step])
        val bassFreq = midiToFreq(bassRoots[step])
        val fifthFreq = bassFreq * 1.498

        // Warm French-horn-like harmonic blend
        val melEnv = (1.0 - exp(-frac * 18.0)) * exp(-frac * 1.4)
        val horn = (sin(2.0 * PI * melFreq * t) + 0.42 * sin(2.0 * PI * melFreq * 2.0 * t) +
            0.18 * sin(2.0 * PI * melFreq * 3.0 * t)) * melEnv * 0.36

        // Sweeping string pad fifths
        val pad = (sin(2.0 * PI * bassFreq * t) + 0.65 * sin(2.0 * PI * fifthFreq * t) +
            0.35 * sin(2.0 * PI * bassFreq * 2.0 * t)) * 0.25

        // Deep timpani roll every 2 beats
        val timpPhase = (t / (beatDur * 2.0)) % 1.0
        val timpFreq = 68.0 + 38.0 * exp(-timpPhase * 28.0)
        val timpani = sin(2.0 * PI * timpFreq * timpPhase) * exp(-timpPhase * 7.0) * 0.32

        return (horn + pad + timpani).toFloat()
    }

    // Warm African savanna marimba pentatonic groove + soft djembe
    private fun synthSavannaGroove(t: Double): Float {
        val stepDur = 0.28
        val step = ((t / stepDur) % 16.0).toInt()
        val frac = (t / stepDur) - ((t / stepDur).toInt())

        val marimbaNotes = intArrayOf(62, 66, 69, 71, 69, 66, 64, 62, 66, 69, 74, 71, 69, 66, 64, 62)
        val freq = midiToFreq(marimbaNotes[step])
        val marimba = (sin(2.0 * PI * freq * t) + 0.2 * sin(2.0 * PI * freq * 3.0 * t)) *
            exp(-frac * 8.5) * 0.42

        // Soft djembe pulse
        val drumHit = (step == 0 || step == 3 || step == 6 || step == 8 || step == 12)
        val djembe = if (drumHit) {
            sin(2.0 * PI * (110.0 * exp(-frac * 14.0) + 55.0) * frac) * exp(-frac * 12.0) * 0.34
        } else 0.0

        val drone = (sin(2.0 * PI * midiToFreq(50) * t) + 0.5 * sin(2.0 * PI * midiToFreq(57) * t)) * 0.14
        return (marimba + djembe + drone).toFloat()
    }

    // Lush emerald rainforest ambient chimes, airy pan flute & gentle breeze
    private fun synthRainforest(t: Double, rng: Random): Float {
        val stepDur = 0.72
        val step = ((t / stepDur) % 8.0).toInt()
        val frac = (t / stepDur) - (t / stepDur).toInt()

        val chimeNotes = intArrayOf(72, 76, 79, 83, 79, 74, 72, 69)
        val f = midiToFreq(chimeNotes[step])
        val chime = sin(2.0 * PI * f * t) * exp(-frac * 4.5) * 0.26

        val fluteNotes = intArrayOf(64, 67, 69, 71, 69, 67, 64, 62)
        val ff = midiToFreq(fluteNotes[(step / 2) % 8])
        val vibrato = 1.0 + 0.008 * sin(2.0 * PI * 4.8 * t)
        val flute = (sin(2.0 * PI * ff * vibrato * t) + 0.15 * sin(2.0 * PI * ff * 2.0 * t)) *
            (0.5 + 0.5 * sin(2.0 * PI * 0.18 * t)) * 0.20

        val breeze = (rng.nextDouble() * 2.0 - 1.0) * 0.035 * (0.6 + 0.4 * sin(2.0 * PI * 0.12 * t))
        return (chime + flute + breeze).toFloat()
    }

    // Dreamy underwater coral reef swells + harp harmonics
    private fun synthOcean(t: Double): Float {
        val chordStep = ((t / 3.2) % 4.0).toInt()
        val roots = intArrayOf(48, 45, 41, 43)
        val root = midiToFreq(roots[chordStep])
        val third = midiToFreq(roots[chordStep] + 4)
        val seventh = midiToFreq(roots[chordStep] + 11)

        val swell = 0.55 + 0.45 * sin(2.0 * PI * 0.15 * t)
        val pad = (sin(2.0 * PI * root * t) * 0.35 +
            sin(2.0 * PI * third * t) * 0.22 +
            sin(2.0 * PI * seventh * t) * 0.16) * swell

        val arpDur = 0.45
        val arpIdx = ((t / arpDur) % 8.0).toInt()
        val arpFrac = (t / arpDur) - (t / arpDur).toInt()
        val arpOffset = intArrayOf(12, 16, 19, 23, 24, 19, 16, 12)[arpIdx]
        val harp = sin(2.0 * PI * midiToFreq(roots[chordStep] + arpOffset) * t) *
            exp(-arpFrac * 5.2) * 0.22

        return (pad + harp).toFloat()
    }

    // Crystalline shimmering arctic bells & frosty wind bed
    private fun synthArctic(t: Double, rng: Random): Float {
        val stepDur = 0.95
        val step = ((t / stepDur) % 8.0).toInt()
        val frac = (t / stepDur) - (t / stepDur).toInt()

        val notes = intArrayOf(79, 83, 86, 84, 79, 76, 74, 79)
        val f = midiToFreq(notes[step])
        val bell = (sin(2.0 * PI * f * t) + 0.3 * sin(2.0 * PI * f * 2.01 * t)) *
            exp(-frac * 3.8) * 0.28

        val wind = (rng.nextDouble() * 2.0 - 1.0) * 0.04 * (0.5 + 0.5 * sin(2.0 * PI * 0.09 * t))
        val stringPad = (sin(2.0 * PI * midiToFreq(55) * t) + sin(2.0 * PI * midiToFreq(62) * t)) * 0.16
        return (bell + wind + stringPad).toFloat()
    }

    // Mysterious nocturnal reptile pulse
    private fun synthReptile(t: Double, rng: Random): Float {
        val stepDur = 0.38
        val step = ((t / stepDur) % 8.0).toInt()
        val frac = (t / stepDur) - (t / stepDur).toInt()

        val drone = (sin(2.0 * PI * midiToFreq(40) * t) * 0.3 +
            sin(2.0 * PI * midiToFreq(47) * t) * 0.15) * (0.6 + 0.4 * abs(sin(2.0 * PI * 0.22 * t)))
        val pulse = if (step == 0 || step == 3 || step == 5) {
            sin(2.0 * PI * midiToFreq(52 + (step % 2) * 3) * t) * exp(-frac * 14.0) * 0.24
        } else 0.0
        val rustle = if (step == 2 || step == 6) {
            (rng.nextDouble() * 2.0 - 1.0) * exp(-frac * 36.0) * 0.12
        } else 0.0
        return (drone + pulse + rustle).toFloat()
    }
}
