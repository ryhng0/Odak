package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% offline, free, ad-free procedural ambient soundscape mixer.
 * Synthesizes warm rain, brown-noise library tone, lofi chord pads, fireplace crackle,
 * masking noise, and alpha-wave hum directly via Android AudioTrack.
 */
class AmbientAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var trackLevels: Map<String, Float> = emptyMap()

    @Volatile
    private var masterVolume: Float = 0.85f

    @Volatile
    private var isPaused: Boolean = false

    fun updateMix(levels: Map<String, Float>, paused: Boolean, master: Float = 0.85f) {
        trackLevels = levels.filterValues { it > 0.01f }
        isPaused = paused
        masterVolume = master.coerceIn(0f, 1f)

        val shouldPlay = trackLevels.isNotEmpty() && !isPaused
        if (shouldPlay) {
            startLoopIfNeeded()
        } else {
            stopLoop()
        }
    }

    private fun startLoopIfNeeded() {
        if (playJob?.isActive == true) return
        playJob = scope.launch {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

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
                    .setBufferSizeInBytes(minBuffer * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            audioTrack = track
            try {
                track.play()
                val chunkSize = 1024
                val buffer = ShortArray(chunkSize)
                val rng = Random(42)

                // Pink / Brown / Wind / Wave filter states
                var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
                var brown = 0.0
                var rainLp = 0.0
                var fireLp = 0.0
                var windLp = 0.0
                var oceanLp = 0.0
                var cafeLp = 0.0
                var pianoNoteFreq = 261.63
                var pianoNoteStartSample = -100000L
                var clinkStartSample = -100000L
                var streamLp = 0.0
                var thunderLp = 0.0
                var thunderStartSample = -200000L
                var birdStartSample = -100000L
                var birdBaseFreq = 2200.0
                var chimeStartSample = -100000L
                var chimeFreq = 880.0
                var harpStartSample = -100000L
                var harpFreq = 293.66
                var deepBrown = 0.0
                var trainLp = 0.0
                var fluteNoteStartSample = -100000L
                var fluteFreq = 329.63
                var mboxStartSample = -100000L
                var mboxFreq = 523.25
                var guitarStartSample = -100000L
                var guitarFreq = 196.0
                var kalimbaStartSample = -100000L
                var kalimbaFreq = 392.0
                var snowLp = 0.0
                var vinylLp = 0.0
                var sampleIndex = 0L

                // Warm ambient chord progression: Am7 -> Fmaj7 -> Cmaj7 -> G6
                val chords = arrayOf(
                    doubleArrayOf(220.0, 261.63, 329.63, 392.00),
                    doubleArrayOf(174.61, 220.00, 261.63, 329.63),
                    doubleArrayOf(196.00, 246.94, 261.63, 329.63),
                    doubleArrayOf(196.00, 246.94, 293.66, 329.63)
                )
                val chordDurationSamples = sampleRate * 7L // slow 7-second breathing chords
                val pianoScale = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33, 659.25)

                while (isActive && !isPaused && trackLevels.isNotEmpty()) {
                    val levels = trackLevels
                    val vRain = levels["rain"] ?: 0f
                    val vLib = levels["library"] ?: 0f
                    val vLofi = levels["lofi_pad"] ?: 0f
                    val vFire = levels["fireplace"] ?: 0f
                    val vWhite = levels["white_focus"] ?: 0f
                    val vAlpha = levels["alpha_wave"] ?: 0f
                    val vWind = levels["winter_wind"] ?: 0f
                    val vOcean = levels["ocean_waves"] ?: 0f
                    val vCafe = levels["cafe_murmur"] ?: 0f
                    val vPiano = levels["soft_piano"] ?: 0f
                    val vBowl = levels["singing_bowl"] ?: 0f
                    val vCrickets = levels["night_crickets"] ?: 0f
                    val vBirds = levels["forest_birds"] ?: 0f
                    val vThunder = levels["thunder_rain"] ?: 0f
                    val vStream = levels["mountain_stream"] ?: 0f
                    val vChimes = levels["wind_chimes"] ?: 0f
                    val vTrain = levels["train_journey"] ?: 0f
                    val vClock = levels["clock_tick"] ?: 0f
                    val vHarp = levels["celtic_harp"] ?: 0f
                    val vFlute = levels["ambient_flute"] ?: 0f
                    val vPink = levels["pink_noise"] ?: 0f
                    val vDeepBrown = levels["deep_brown"] ?: 0f
                    val vCello = levels["cello_drone"] ?: 0f
                    val vMbox = levels["music_box"] ?: 0f
                    val vGuitar = levels["acoustic_guitar"] ?: 0f
                    val vEpiano = levels["electric_piano"] ?: 0f
                    val vKalimba = levels["kalimba"] ?: 0f
                    val vSynth = levels["warm_synth"] ?: 0f
                    val vSnow = levels["snow_crunch"] ?: 0f
                    val vVinyl = levels["vinyl_lofi"] ?: 0f
                    val master = masterVolume

                    for (i in 0 until chunkSize) {
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val white = rng.nextDouble(-1.0, 1.0)
                        var mixed = 0.0

                        // Update pink noise state
                        b0 = 0.997 * b0 + white * 0.029
                        b1 = 0.985 * b1 + white * 0.032
                        b2 = 0.950 * b2 + white * 0.048
                        val pink = (b0 + b1 + b2 + white * 0.05) * 0.9

                        if (vRain > 0f) {
                            rainLp = rainLp * 0.80 + (pink + white * 0.16) * 0.20
                            val gust = 0.82 + 0.18 * sin(2.0 * PI * 0.11 * t)
                            val drop = if (rng.nextInt(3200) == 0) rng.nextDouble(-0.35, 0.35) else 0.0
                            mixed += (rainLp * gust * 0.85 + drop) * vRain * 0.65
                        }

                        if (vWind > 0f) {
                            // Slow sweeping winter breeze
                            val lfo = 0.5 + 0.5 * sin(2.0 * PI * 0.075 * t)
                            val alpha = 0.90 + 0.08 * lfo
                            windLp = windLp * alpha + pink * (1.0 - alpha)
                            val howl = sin(2.0 * PI * (185.0 + 55.0 * lfo) * t) * 0.06 * lfo
                            mixed += (windLp * (0.9 + 0.7 * lfo) + howl) * vWind * 0.72
                        }

                        if (vOcean > 0f) {
                            // Rolling 9-second surf ebb & flow
                            val waveEnv = 0.22 + 0.78 * ((0.5 + 0.5 * sin(2.0 * PI * 0.11 * t - 1.2)).let { it * it })
                            oceanLp = oceanLp * (0.94 - 0.10 * waveEnv) + pink * (0.06 + 0.10 * waveEnv)
                            mixed += oceanLp * waveEnv * vOcean * 0.92
                        }

                        if (vLib > 0f) {
                            brown = (brown + 0.022 * white).coerceIn(-1.0, 1.0)
                            brown *= 0.9985
                            mixed += brown * vLib * 0.85
                        }

                        if (vCafe > 0f) {
                            val murmurMod = 0.65 + 0.35 * sin(2.0 * PI * 0.42 * t) * sin(2.0 * PI * 0.19 * t)
                            cafeLp = cafeLp * 0.93 + pink * 0.07
                            if (sampleIndex - clinkStartSample > sampleRate * 4 && rng.nextInt(95000) == 0) {
                                clinkStartSample = sampleIndex
                            }
                            val clinkAge = (sampleIndex - clinkStartSample).toDouble() / sampleRate
                            val clink = if (clinkAge in 0.0..0.35) {
                                kotlin.math.exp(-16.0 * clinkAge) * sin(2.0 * PI * 2180.0 * clinkAge) * 0.18
                            } else 0.0
                            mixed += (cafeLp * murmurMod * 0.95 + clink) * vCafe * 0.65
                        }

                        if (vWhite > 0f) {
                            val softMask = pink * 0.72 + white * 0.08
                            mixed += softMask * vWhite * 0.48
                        }

                        if (vFire > 0f) {
                            fireLp = fireLp * 0.97 + white * 0.03
                            val crackle = if (rng.nextInt(1400) == 0) {
                                rng.nextDouble(0.2, 0.7) * (if (rng.nextBoolean()) 1.0 else -1.0)
                            } else 0.0
                            mixed += (fireLp * 2.1 + crackle * 0.32) * vFire * 0.62
                        }

                        if (vLofi > 0f) {
                            val chordIdx = ((sampleIndex / chordDurationSamples) % chords.size).toInt()
                            val posInChord = (sampleIndex % chordDurationSamples).toDouble() / chordDurationSamples.toDouble()
                            val env = sin(PI * posInChord).let { it * it } * 0.65 + 0.35
                            val freqs = chords[chordIdx]
                            var pad = 0.0
                            for (f in freqs) {
                                pad += sin(2.0 * PI * f * t) * 0.18 +
                                    sin(2.0 * PI * (f * 0.5) * t) * 0.08
                            }
                            val vibrato = 0.92 + 0.08 * sin(2.0 * PI * 0.28 * t)
                            mixed += pad * env * vibrato * vLofi * 0.55
                        }

                        if (vPiano > 0f) {
                            val stepSamples = (sampleRate * 2.2).toLong()
                            if (sampleIndex - pianoNoteStartSample >= stepSamples && rng.nextInt(3) != 0) {
                                pianoNoteStartSample = sampleIndex
                                pianoNoteFreq = pianoScale[rng.nextInt(pianoScale.size)]
                            } else if (sampleIndex - pianoNoteStartSample >= stepSamples * 2) {
                                pianoNoteStartSample = sampleIndex
                                pianoNoteFreq = pianoScale[rng.nextInt(pianoScale.size)]
                            }
                            val noteAge = (sampleIndex - pianoNoteStartSample).toDouble() / sampleRate
                            if (noteAge in 0.0..3.4) {
                                val env = (1.0 - kotlin.math.exp(-40.0 * noteAge)) * kotlin.math.exp(-1.55 * noteAge)
                                val felt = sin(2.0 * PI * pianoNoteFreq * noteAge) * 0.65 +
                                    sin(2.0 * PI * pianoNoteFreq * 2.0 * noteAge) * 0.16 +
                                    sin(2.0 * PI * pianoNoteFreq * 0.5 * noteAge) * 0.12
                                mixed += felt * env * vPiano * 0.42
                            }
                        }

                        if (vBowl > 0f) {
                            val pulse = 0.55 + 0.45 * sin(2.0 * PI * 0.14 * t)
                            val bowl = sin(2.0 * PI * 256.0 * t) * 0.42 +
                                sin(2.0 * PI * 516.5 * t) * 0.16 +
                                sin(2.0 * PI * 769.2 * t) * 0.08
                            mixed += bowl * pulse * vBowl * 0.45
                        }

                        if (vCrickets > 0f) {
                            val chirpGate = if (sin(2.0 * PI * 1.45 * t) > 0.25) 1.0 else 0.0
                            val pulseEnv = 0.5 + 0.5 * sin(2.0 * PI * 28.0 * t)
                            val chirp = sin(2.0 * PI * 4120.0 * t) * chirpGate * pulseEnv * 0.045
                            mixed += (chirp + pink * 0.08) * vCrickets * 0.80
                        }

                        if (vAlpha > 0f) {
                            val left = sin(2.0 * PI * 196.0 * t)
                            val right = sin(2.0 * PI * 206.0 * t)
                            val pulse = 0.85 + 0.15 * sin(2.0 * PI * 0.15 * t)
                            mixed += ((left + right) * 0.14 * pulse) * vAlpha * 0.65
                        }

                        if (vBirds > 0f) {
                            if (sampleIndex - birdStartSample > sampleRate * 2 && rng.nextInt(48000) == 0) {
                                birdStartSample = sampleIndex
                                birdBaseFreq = 1850.0 + rng.nextDouble(0.0, 1400.0)
                            }
                            val age = (sampleIndex - birdStartSample).toDouble() / sampleRate
                            val bird = if (age in 0.0..0.32) {
                                val f = birdBaseFreq + 420.0 * sin(2.0 * PI * 14.0 * age)
                                sin(PI * (age / 0.32)) * sin(2.0 * PI * f * age) * 0.09
                            } else 0.0
                            mixed += (bird + pink * 0.12) * vBirds * 0.85
                        }

                        if (vThunder > 0f) {
                            rainLp = rainLp * 0.78 + (pink + white * 0.22) * 0.22
                            if (sampleIndex - thunderStartSample > sampleRate * 11 && rng.nextInt(160000) == 0) {
                                thunderStartSample = sampleIndex
                            }
                            val age = (sampleIndex - thunderStartSample).toDouble() / sampleRate
                            val rumble = if (age in 0.0..4.5) {
                                thunderLp = thunderLp * 0.992 + white * 0.008
                                val env = (1.0 - kotlin.math.exp(-2.8 * age)) * kotlin.math.exp(-0.75 * age)
                                thunderLp * 5.2 * env
                            } else 0.0
                            mixed += (rainLp * 0.68 + rumble) * vThunder * 0.72
                        }

                        if (vStream > 0f) {
                            val babble = 0.6 + 0.4 * sin(2.0 * PI * 3.1 * t) * sin(2.0 * PI * 1.3 * t)
                            streamLp = streamLp * 0.72 + (pink * 0.85 + white * 0.25) * 0.28
                            val shimmer = if (rng.nextInt(900) == 0) rng.nextDouble(-0.22, 0.22) else 0.0
                            mixed += (streamLp * babble * 0.78 + shimmer * 0.4) * vStream * 0.68
                        }

                        if (vChimes > 0f) {
                            if (sampleIndex - chimeStartSample > (sampleRate * 2.1).toLong() && rng.nextInt(40000) == 0) {
                                chimeStartSample = sampleIndex
                                chimeFreq = pianoScale[rng.nextInt(pianoScale.size)] * 2.0
                            }
                            val age = (sampleIndex - chimeStartSample).toDouble() / sampleRate
                            val chime = if (age in 0.0..2.8) {
                                val env = kotlin.math.exp(-2.2 * age)
                                (sin(2.0 * PI * chimeFreq * age) * 0.55 +
                                    sin(2.0 * PI * chimeFreq * 1.502 * age) * 0.22) * env * 0.16
                            } else 0.0
                            mixed += (chime + pink * 0.04) * vChimes * 0.85
                        }

                        if (vTrain > 0f) {
                            trainLp = trainLp * 0.965 + white * 0.035
                            val beatPos = t % 1.65
                            val clack = if (beatPos in 0.0..0.06 || beatPos in 0.18..0.24) {
                                kotlin.math.exp(-45.0 * (beatPos % 0.18)) * 0.28
                            } else 0.0
                            val rumble = sin(2.0 * PI * 54.0 * t) * 0.08
                            mixed += (trainLp * 2.2 + clack * pink + rumble) * vTrain * 0.68
                        }

                        if (vClock > 0f) {
                            val secFrac = t % 1.0
                            val tick = if (secFrac in 0.0..0.018) {
                                val f = if ((t.toInt() % 2) == 0) 1480.0 else 1180.0
                                kotlin.math.exp(-190.0 * secFrac) * sin(2.0 * PI * f * secFrac) * 0.24
                            } else 0.0
                            mixed += (tick + pink * 0.02) * vClock * 0.85
                        }

                        if (vHarp > 0f) {
                            val arpStep = (sampleRate * 0.95).toLong()
                            if (sampleIndex - harpStartSample >= arpStep) {
                                harpStartSample = sampleIndex
                                val idx = ((sampleIndex / arpStep) % pianoScale.size).toInt()
                                harpFreq = pianoScale[idx]
                            }
                            val age = (sampleIndex - harpStartSample).toDouble() / sampleRate
                            if (age in 0.0..2.2) {
                                val env = (1.0 - kotlin.math.exp(-75.0 * age)) * kotlin.math.exp(-2.4 * age)
                                val pluck = sin(2.0 * PI * harpFreq * age) * 0.62 +
                                    sin(2.0 * PI * harpFreq * 2.0 * age) * 0.20 +
                                    sin(2.0 * PI * harpFreq * 3.0 * age) * 0.06
                                mixed += pluck * env * vHarp * 0.36
                            }
                        }

                        if (vFlute > 0f) {
                            val step = sampleRate * 4L
                            if (sampleIndex - fluteNoteStartSample >= step) {
                                fluteNoteStartSample = sampleIndex
                                fluteFreq = pianoScale[rng.nextInt(5)]
                            }
                            val age = (sampleIndex - fluteNoteStartSample).toDouble() / sampleRate
                            val norm = (age / 4.0).coerceIn(0.0, 1.0)
                            val env = sin(PI * norm) * sin(PI * norm)
                            val vib = 1.0 + 0.006 * sin(2.0 * PI * 4.8 * t)
                            val tone = sin(2.0 * PI * fluteFreq * vib * t) * 0.26 +
                                sin(2.0 * PI * fluteFreq * 2.0 * vib * t) * 0.04 +
                                pink * 0.04
                            mixed += tone * env * vFlute * 0.58
                        }

                        if (vPink > 0f) {
                            mixed += pink * vPink * 0.42
                        }

                        if (vDeepBrown > 0f) {
                            deepBrown = (deepBrown + 0.012 * white).coerceIn(-1.0, 1.0)
                            deepBrown *= 0.9992
                            mixed += deepBrown * vDeepBrown * 1.1
                        }

                        if (vCello > 0f) {
                            // Slow bowed warm cello fifths drone shifting through D -> A -> G -> F#
                            val roots = doubleArrayOf(110.0, 146.83, 130.81, 123.47)
                            val dur = sampleRate * 8L
                            val rIdx = ((sampleIndex / dur) % roots.size).toInt()
                            val pos = (sampleIndex % dur).toDouble() / dur.toDouble()
                            val bowEnv = 0.35 + 0.65 * sin(PI * pos)
                            val root = roots[rIdx]
                            val vib = 1.0 + 0.004 * sin(2.0 * PI * 4.2 * t)
                            val cello = sin(2.0 * PI * root * vib * t) * 0.48 +
                                sin(2.0 * PI * root * 1.5 * vib * t) * 0.24 +
                                sin(2.0 * PI * root * 2.0 * vib * t) * 0.14 +
                                sin(2.0 * PI * root * 0.5 * vib * t) * 0.18
                            mixed += cello * bowEnv * vCello * 0.42
                        }

                        if (vMbox > 0f) {
                            val step = (sampleRate * 0.72).toLong()
                            if (sampleIndex - mboxStartSample >= step) {
                                mboxStartSample = sampleIndex
                                val pat = intArrayOf(0, 2, 4, 5, 4, 2, 1, 3, 5, 7, 5, 2)
                                val noteIdx = pat[((sampleIndex / step) % pat.size).toInt()]
                                mboxFreq = pianoScale[noteIdx] * 2.0
                            }
                            val age = (sampleIndex - mboxStartSample).toDouble() / sampleRate
                            if (age in 0.0..1.8) {
                                val env = (1.0 - kotlin.math.exp(-120.0 * age)) * kotlin.math.exp(-3.6 * age)
                                val tine = sin(2.0 * PI * mboxFreq * age) * 0.60 +
                                    sin(2.0 * PI * mboxFreq * 2.0 * age) * 0.20 +
                                    sin(2.0 * PI * mboxFreq * 3.01 * age) * 0.08
                                mixed += tine * env * vMbox * 0.26
                            }
                        }

                        if (vGuitar > 0f) {
                            val step = (sampleRate * 0.62).toLong()
                            if (sampleIndex - guitarStartSample >= step) {
                                guitarStartSample = sampleIndex
                                val gNotes = doubleArrayOf(196.0, 246.94, 293.66, 392.0, 220.0, 261.63, 329.63, 293.66)
                                guitarFreq = gNotes[((sampleIndex / step) % gNotes.size).toInt()]
                            }
                            val age = (sampleIndex - guitarStartSample).toDouble() / sampleRate
                            if (age in 0.0..1.9) {
                                val env = (1.0 - kotlin.math.exp(-95.0 * age)) * kotlin.math.exp(-2.8 * age)
                                val overtoneEnv = kotlin.math.exp(-7.5 * age)
                                val pluck = sin(2.0 * PI * guitarFreq * age) * 0.58 * env +
                                    sin(2.0 * PI * guitarFreq * 2.0 * age) * 0.26 * overtoneEnv +
                                    sin(2.0 * PI * guitarFreq * 3.0 * age) * 0.12 * overtoneEnv
                                mixed += pluck * vGuitar * 0.44
                            }
                        }

                        if (vEpiano > 0f) {
                            // Mellow Rhodes-style electric piano chords with gentle tremolo
                            val dur = sampleRate * 5L
                            val cIdx = ((sampleIndex / dur) % chords.size).toInt()
                            val pos = (sampleIndex % dur).toDouble() / dur.toDouble()
                            val swell = (1.0 - kotlin.math.exp(-8.0 * pos)) * (0.45 + 0.55 * sin(PI * pos))
                            val tremolo = 0.78 + 0.22 * sin(2.0 * PI * 3.1 * t)
                            val freqs = chords[cIdx]
                            var ep = 0.0
                            for (f in freqs) {
                                ep += sin(2.0 * PI * f * t) * 0.20 +
                                    sin(2.0 * PI * f * 2.0 * t) * 0.05 * kotlin.math.exp(-3.0 * pos)
                            }
                            mixed += ep * swell * tremolo * vEpiano * 0.56
                        }

                        if (vKalimba > 0f) {
                            val step = (sampleRate * 0.56).toLong()
                            if (sampleIndex - kalimbaStartSample >= step) {
                                kalimbaStartSample = sampleIndex
                                val kPat = intArrayOf(0, 3, 2, 4, 5, 2, 1, 4, 6, 4, 2, 0)
                                val idx = kPat[((sampleIndex / step) % kPat.size).toInt()]
                                kalimbaFreq = pianoScale[idx] * 1.5
                            }
                            val age = (sampleIndex - kalimbaStartSample).toDouble() / sampleRate
                            if (age in 0.0..1.4) {
                                val env = (1.0 - kotlin.math.exp(-150.0 * age)) * kotlin.math.exp(-4.2 * age)
                                val wood = sin(2.0 * PI * kalimbaFreq * age) * 0.68 +
                                    sin(2.0 * PI * kalimbaFreq * 2.02 * age) * 0.14 * kotlin.math.exp(-9.0 * age)
                                mixed += wood * env * vKalimba * 0.34
                            }
                        }

                        if (vSynth > 0f) {
                            // Airy detuned cosmic pad floating gently in fifths
                            val slow = 0.5 + 0.5 * sin(2.0 * PI * 0.06 * t)
                            val f1 = 130.81 // C3
                            val f2 = 196.00 // G3
                            val f3 = 261.63 // C4
                            val pad = sin(2.0 * PI * f1 * t) * 0.24 +
                                sin(2.0 * PI * (f1 * 1.004) * t) * 0.16 +
                                sin(2.0 * PI * f2 * t) * (0.14 + 0.08 * slow) +
                                sin(2.0 * PI * (f3 * 0.997) * t) * (0.06 + 0.08 * (1.0 - slow))
                            mixed += pad * vSynth * 0.44
                        }

                        if (vSnow > 0f) {
                            // Soft hush breeze + gentle rhythmic muffled snow footsteps
                            val stepPos = t % 0.85
                            val crunchEnv = if (stepPos in 0.0..0.24) {
                                sin(PI * (stepPos / 0.24)) * 0.72
                            } else 0.0
                            snowLp = snowLp * 0.68 + (pink * 0.65 + white * 0.35) * 0.32
                            mixed += (snowLp * crunchEnv * 0.92 + pink * 0.18) * vSnow * 0.62
                        }

                        if (vVinyl > 0f) {
                            // Warm vinyl surface hiss with subtle nostalgic pops
                            vinylLp = vinylLp * 0.90 + pink * 0.10
                            val pop = if (rng.nextInt(1900) == 0) {
                                rng.nextDouble(0.18, 0.58) * (if (rng.nextBoolean()) 1.0 else -1.0)
                            } else if (rng.nextInt(420) == 0) {
                                rng.nextDouble(-0.14, 0.14)
                            } else 0.0
                            mixed += (vinylLp * 0.46 + pop * 0.38) * vVinyl * 0.62
                        }

                        val clamped = (mixed * master).coerceIn(-0.92, 0.92)
                        buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }

                    track.write(buffer, 0, chunkSize)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Gracefully exit on emulator audio hardware limitations
            } finally {
                try {
                    track.stop()
                } catch (_: Exception) {
                }
                try {
                    track.release()
                } catch (_: Exception) {
                }
                if (audioTrack === track) audioTrack = null
            }
        }
    }

    private fun stopLoop() {
        playJob?.cancel()
        playJob = null
    }

    fun playCompletionChime() {
        scope.launch {
            val chimeRate = 22050
            val durationSamples = (chimeRate * 1.4).toInt()
            val samples = ShortArray(durationSamples)
            for (i in 0 until durationSamples) {
                val t = i.toDouble() / chimeRate
                val env = kotlin.math.exp(-2.8 * t)
                val tone = sin(2.0 * PI * 523.25 * t) * 0.55 +
                    sin(2.0 * PI * 659.25 * t) * 0.30 +
                    sin(2.0 * PI * 783.99 * t) * 0.20
                samples[i] = (tone * env * 0.45 * Short.MAX_VALUE).toInt().toShort()
            }
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(chimeRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Exception) {
                return@launch
            }
            try {
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(1500L)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            } finally {
                try {
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun release() {
        stopLoop()
    }
}
