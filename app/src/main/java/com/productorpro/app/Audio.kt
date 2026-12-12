package com.productorpro.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.io.ByteArrayOutputStream
import java.util.Random
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

const val SR = 44100

/** Instrumentos de la caja de ritmos. midi = nota de batería General MIDI. */
enum class Inst(val nombre: String, val midi: Int, val gain: Float) {
    K("Bombo", 36, 0.9f),
    B8("808", 35, 0.8f),
    S("Caja", 38, 0.6f),
    C("Clap", 39, 0.55f),
    H("Hi-hat", 42, 0.3f),
    O("Hat abierto", 46, 0.3f),
    R("Rim / aro", 37, 0.4f),
    T("Tambora / tom", 45, 0.6f),
    G("Güira / shaker", 73, 0.3f),
    B("Bongó", 60, 0.45f),
    Q("Conga", 63, 0.5f),
    W("Campana", 56, 0.35f),
    L("Clave", 75, 0.4f)
}

data class Patron(
    val id: String,
    val nombre: String,
    val bpm: Int,
    val swing: Int,
    val pasos: Int,
    val filas: List<Pair<Inst, String>>,
    val nota: String
)

/** Patrones de referencia. '.' nada, 'g' suave, 'x' normal, 'X' acentuado. */
object Ritmos {
    val todos = listOf(
        Patron("reggaeton", "Reguetón", 95, 50, 16, listOf(
            Inst.K to "X...x...X...x...",
            Inst.S to "...x..x....x..x.",
            Inst.H to "x.g.x.g.x.g.x.g.",
            Inst.T to "..............g."
        ), "El dembow: bombo en cada tiempo y caja en tresillo (pasos 4-7 y 12-15)."),
        Patron("dembow", "Dembow dominicano", 122, 50, 16, listOf(
            Inst.K to "X...x...X...x...",
            Inst.S to "...X..X....X..X.",
            Inst.H to "xgxgxgxgxgxgxgxg",
            Inst.B to "..x...x...x...x.",
            Inst.C to "....x.......x..."
        ), "Más rápido y agresivo que el reguetón, con percusión constante."),
        Patron("trap", "Trap", 140, 50, 16, listOf(
            Inst.B8 to "X.........x..x..",
            Inst.C to "........X.......",
            Inst.H to "XgxgXgxgXgxgXxxx",
            Inst.O to "......x........."
        ), "Sensación a mitad de tiempo: el clap cae en el paso 9 (tercer tiempo)."),
        Patron("boombap", "Boom bap", 90, 58, 16, listOf(
            Inst.K to "X......x..x.....",
            Inst.S to "....X.......X...",
            Inst.H to "x.x.x.x.x.x.x.x.",
            Inst.R to "...........g...."
        ), "Prueba a mover el swing: entre 54 y 62 % suena a caja de ritmos clásica."),
        Patron("rnb", "R&B lento", 72, 54, 16, listOf(
            Inst.K to "X......x..x.....",
            Inst.R to "....X.......X...",
            Inst.H to "x.g.x.g.x.g.x.gx",
            Inst.G to "..g...g...g...g."
        ), "Batería suave: rim en vez de caja y mucho espacio."),
        Patron("bachata", "Bachata", 128, 50, 16, listOf(
            Inst.G to "X.xxX.xxX.xxX.xx",
            Inst.B to "x.g.X.g.x.g.X.g.",
            Inst.T to "X.......x......."
        ), "Patrón simplificado: güira y bongó (martillo). El tom hace de bajo. Escucha grabaciones reales para captar los matices."),
        Patron("merengue", "Merengue", 150, 50, 16, listOf(
            Inst.T to "X.x.x.xXX.x.x.xX",
            Inst.G to "X.xxX.xxX.xxX.xx",
            Inst.K to "X...x...X...x..."
        ), "Patrón simplificado de tambora y güira. El merengue real tiene muchas variaciones."),
        Patron("salsa", "Salsa (clave 2-3)", 180, 50, 32, listOf(
            Inst.L to "....x...x.......x.....x.....x...",
            Inst.W to "X...x...X...x...X...x...X...x...",
            Inst.Q to "....g.........xx....g.........xx",
            Inst.K to "......x.....x.........x.....x..."
        ), "Dos compases. La clave 2-3 organiza todo; el bombo hace el tumbao del bajo (en el \"y\" del 2 y en el 4)."),
        Patron("afrobeats", "Afrobeats", 105, 54, 16, listOf(
            Inst.K to "X......x..x.....",
            Inst.R to "...x..x...x...x.",
            Inst.G to "xgxgxgxgxgxgxgxg",
            Inst.C to "....x.......x..."
        ), "Patrón simplificado: el bombo rebota y la percusión va sincopada."),
        Patron("house", "House", 124, 50, 16, listOf(
            Inst.K to "X...X...X...X...",
            Inst.C to "....X.......X...",
            Inst.O to "..x...x...x...x.",
            Inst.H to "g.g.g.g.g.g.g.g."
        ), "Four on the floor: bombo en cada tiempo, clap en 2 y 4, hat abierto a contratiempo."),
        Patron("pop", "Pop", 110, 50, 16, listOf(
            Inst.K to "X.....x.X.......",
            Inst.S to "....X.......X...",
            Inst.H to "x.x.x.x.x.x.x.x."
        ), "Un patrón pop básico. Desde aquí, añade variaciones cada 8 compases.")
    )

    fun porId(id: String?) = todos.firstOrNull { it.id == id }

    fun velocidad(c: Char): Float = when (c) {
        'X' -> 1f
        'x' -> 0.75f
        'g' -> 0.35f
        else -> 0f
    }

    /** Ciclo al tocar una celda: vacío → normal → acento → suave → vacío. */
    fun siguiente(c: Char): Char = when (c) {
        '.' -> 'x'
        'x' -> 'X'
        'X' -> 'g'
        else -> '.'
    }
}

// ------------------------------------------------------------------ síntesis

object Sinte {
    private val cache = HashMap<Inst, FloatArray>()
    private val rnd = Random(7)

    fun muestra(i: Inst): FloatArray = synchronized(cache) { cache.getOrPut(i) { generar(i) } }

    private fun buffer(seg: Double) = FloatArray((seg * SR).toInt())

    private fun ruido(): Float = rnd.nextFloat() * 2f - 1f

    private fun generar(i: Inst): FloatArray = when (i) {
        Inst.K -> tonoConCaida(0.35, 50.0, 110.0, 30.0, 9.0, click = 0.3f)
        Inst.B8 -> tonoConCaida(1.1, 46.0, 45.0, 25.0, 2.4, click = 0.15f, saturar = 1.6f)
        Inst.T -> tonoConCaida(0.3, 115.0, 45.0, 20.0, 11.0, ruidoMix = 0.15f)
        Inst.B -> tonoConCaida(0.16, 420.0, 40.0, 30.0, 26.0, ruidoMix = 0.1f)
        Inst.Q -> tonoConCaida(0.28, 290.0, 30.0, 25.0, 13.0, ruidoMix = 0.08f)
        Inst.S -> {
            val b = buffer(0.25); var prev = 0f
            for (n in b.indices) {
                val t = n.toDouble() / SR
                val nz = ruido(); val hp = nz - prev; prev = nz
                b[n] = (0.45 * sin(2 * PI * 185 * t) * exp(-t * 22) + 0.7 * hp * exp(-t * 17)).toFloat()
            }
            b
        }
        Inst.C -> {
            val b = buffer(0.3); var prev = 0f
            for (n in b.indices) {
                val t = n.toDouble() / SR
                val nz = ruido(); val bp = nz - prev; prev = nz * 0.6f
                // tres palmadas muy seguidas y una cola
                val env = listOf(0.0, 0.011, 0.022).sumOf { s -> if (t >= s) exp(-(t - s) * 180) else 0.0 } + 0.6 * (if (t > 0.022) exp(-(t - 0.022) * 14) else 0.0)
                b[n] = (bp * env * 0.8).toFloat()
            }
            b
        }
        Inst.H -> hat(0.08, 65.0)
        Inst.O -> hat(0.4, 8.0)
        Inst.G -> {
            val b = buffer(0.1); var prev = 0f
            for (n in b.indices) {
                val t = n.toDouble() / SR
                val nz = ruido(); val hp = nz - prev; prev = nz
                val env = if (t < 0.025) t / 0.025 else exp(-(t - 0.025) * 45)
                val estrias = 0.6 + 0.4 * sin(2 * PI * 140 * t)
                b[n] = (hp * env * estrias).toFloat()
            }
            b
        }
        Inst.R -> {
            val b = buffer(0.07)
            for (n in b.indices) {
                val t = n.toDouble() / SR
                b[n] = ((0.6 * sin(2 * PI * 1650 * t) + 0.5 * sin(2 * PI * 420 * t)) * exp(-t * 75) + (if (n < 40) ruido() * 0.4 else 0.0)).toFloat()
            }
            b
        }
        Inst.W -> {
            val b = buffer(0.3)
            for (n in b.indices) {
                val t = n.toDouble() / SR
                val s = sin(2 * PI * 562 * t) + 0.8 * sin(2 * PI * 845 * t) + 0.3 * sin(2 * PI * 1690 * t)
                b[n] = (s * 0.4 * exp(-t * 11)).toFloat()
            }
            b
        }
        Inst.L -> {
            val b = buffer(0.08)
            for (n in b.indices) {
                val t = n.toDouble() / SR
                b[n] = (sin(2 * PI * 2500 * t) * exp(-t * 50)).toFloat()
            }
            b
        }
    }

    private fun tonoConCaida(
        seg: Double, base: Double, extra: Double, caidaTono: Double, caidaAmp: Double,
        click: Float = 0f, ruidoMix: Float = 0f, saturar: Float = 0f
    ): FloatArray {
        val b = buffer(seg)
        var fase = 0.0
        for (n in b.indices) {
            val t = n.toDouble() / SR
            val f = base + extra * exp(-t * caidaTono)
            fase += 2 * PI * f / SR
            var v = sin(fase) * exp(-t * caidaAmp)
            if (click > 0 && n < 60) v += ruido() * click * (1 - n / 60.0)
            if (ruidoMix > 0) v += ruido() * ruidoMix * exp(-t * 40)
            if (saturar > 0) v = tanh(v * saturar) / tanh(saturar.toDouble())
            b[n] = v.toFloat()
        }
        return b
    }

    private fun hat(seg: Double, caida: Double): FloatArray {
        val b = buffer(seg)
        var p1 = 0f; var p2 = 0f
        for (n in b.indices) {
            val t = n.toDouble() / SR
            val nz = ruido()
            val hp = nz - 2 * p1 + p2 // paso alto de segundo orden muy simple
            p2 = p1; p1 = nz
            b[n] = (hp * 0.5 * exp(-t * caida)).toFloat()
        }
        return b
    }

    /** Duración en segundos de un paso de semicorchea. */
    fun segPaso(bpm: Int) = 60.0 / bpm / 4

    /** Renderiza un compás (o dos) en bucle perfecto: las colas que sobran entran al principio. */
    fun renderBucle(filas: List<Pair<Inst, String>>, pasos: Int, bpm: Int, swing: Int): ShortArray {
        val paso = segPaso(bpm)
        val total = (paso * pasos * SR).toInt()
        val mix = FloatArray(total)
        for ((inst, s) in filas) {
            val m = muestra(inst)
            for (k in 0 until pasos) {
                val vel = Ritmos.velocidad(s.getOrElse(k) { '.' })
                if (vel == 0f) continue
                var inicio = k * paso
                if (k % 2 == 1) inicio += (swing - 50) / 50.0 * paso
                val off = (inicio * SR).toInt()
                val g = vel * inst.gain
                for (j in m.indices) {
                    val idx = (off + j) % total
                    mix[idx] += m[j] * g
                }
            }
        }
        return aPcm(mix)
    }

    fun nota(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    /** Sonido de piano eléctrico sencillo para acordes. Cada acorde dura [seg] segundos. */
    fun renderAcordes(acordes: List<List<Int>>, seg: Double): ShortArray {
        val porAcorde = (seg * SR).toInt()
        val mix = FloatArray(porAcorde * acordes.size + (0.8 * SR).toInt())
        acordes.forEachIndexed { a, notas ->
            val todas = notas + listOf(notas.first() - 12) // bajo una octava abajo
            for (midi in todas) {
                val f = nota(midi)
                val amp = if (midi == notas.first() - 12) 0.35 else 0.22
                val dur = porAcorde + (0.8 * SR).toInt()
                for (n in 0 until dur) {
                    val t = n.toDouble() / SR
                    val ataque = if (t < 0.01) t / 0.01 else 1.0
                    val v = (sin(2 * PI * f * t) + 0.45 * sin(4 * PI * f * t) * exp(-t * 3) + 0.2 * sin(6 * PI * f * t) * exp(-t * 5)) *
                        exp(-t * 1.6) * ataque * amp
                    val idx = a * porAcorde + n
                    if (idx < mix.size) mix[idx] += v.toFloat()
                }
            }
        }
        return aPcm(mix)
    }

    private fun aPcm(mix: FloatArray): ShortArray {
        var pico = 0f
        for (v in mix) if (kotlin.math.abs(v) > pico) pico = kotlin.math.abs(v)
        val escala = if (pico > 1f) 1f / pico else 1f
        return ShortArray(mix.size) { (tanh((mix[it] * escala * 1.1).toDouble()) * 0.89 * Short.MAX_VALUE).toInt().toShort() }
    }
}

/** Reproduce PCM con AudioTrack estático, en bucle o una sola vez. */
class Reproductor {
    private var track: AudioTrack? = null
    var frames = 0
        private set

    fun tocar(pcm: ShortArray, bucle: Boolean, desde: Int = 0) {
        detener()
        if (pcm.isEmpty()) return
        val t = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(SR).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        t.write(pcm, 0, pcm.size)
        frames = pcm.size
        if (bucle) t.setLoopPoints(0, pcm.size, -1)
        if (desde in 1 until pcm.size) t.setPlaybackHeadPosition(desde)
        t.play()
        track = t
    }

    /** Posición actual dentro del buffer, o -1 si no suena. */
    fun posicion(): Int {
        val t = track ?: return -1
        if (t.playState != AudioTrack.PLAYSTATE_PLAYING || frames == 0) return -1
        return t.playbackHeadPosition % frames
    }

    fun sonando() = track?.playState == AudioTrack.PLAYSTATE_PLAYING

    fun detener() {
        track?.let { try { it.stop() } catch (_: Exception) {}; it.release() }
        track = null
    }
}

// ------------------------------------------------------------------ MIDI

/** Escribe archivos MIDI estándar (formato 0) para importar en cualquier DAW. */
object Midi {
    private const val PPQ = 96
    private const val SEMI = PPQ / 4

    private class Ev(val tick: Int, val orden: Int, val datos: ByteArray)

    private fun vlq(valor: Int): ByteArray {
        var v = valor
        val bytes = ArrayList<Byte>()
        bytes.add((v and 0x7F).toByte())
        v = v shr 7
        while (v > 0) {
            bytes.add(0, ((v and 0x7F) or 0x80).toByte())
            v = v shr 7
        }
        return bytes.toByteArray()
    }

    private fun archivo(eventos: List<Ev>, bpm: Int): ByteArray {
        val trk = ByteArrayOutputStream()
        val usq = 60_000_000 / bpm
        trk.write(byteArrayOf(0, 0xFF.toByte(), 0x51, 0x03, (usq shr 16).toByte(), (usq shr 8).toByte(), usq.toByte()))
        var ultimo = 0
        for (e in eventos.sortedWith(compareBy({ it.tick }, { it.orden }))) {
            trk.write(vlq(e.tick - ultimo)); trk.write(e.datos); ultimo = e.tick
        }
        trk.write(byteArrayOf(0, 0xFF.toByte(), 0x2F, 0))
        val cuerpo = trk.toByteArray()
        val out = ByteArrayOutputStream()
        out.write("MThd".toByteArray()); out.write(byteArrayOf(0, 0, 0, 6, 0, 0, 0, 1, (PPQ shr 8).toByte(), PPQ.toByte()))
        out.write("MTrk".toByteArray())
        val n = cuerpo.size
        out.write(byteArrayOf((n shr 24).toByte(), (n shr 16).toByte(), (n shr 8).toByte(), n.toByte()))
        out.write(cuerpo)
        return out.toByteArray()
    }

    fun patron(filas: List<Pair<Inst, String>>, pasos: Int, bpm: Int, swing: Int, repeticiones: Int = 4): ByteArray {
        val ev = ArrayList<Ev>()
        for (r in 0 until repeticiones) for ((inst, s) in filas) for (k in 0 until pasos) {
            val c = s.getOrElse(k) { '.' }
            val vel = when (c) { 'X' -> 120; 'x' -> 95; 'g' -> 50; else -> 0 }
            if (vel == 0) continue
            var tick = (r * pasos + k) * SEMI
            if (k % 2 == 1) tick += ((swing - 50) / 50.0 * SEMI).toInt()
            ev += Ev(tick, 1, byteArrayOf(0x99.toByte(), inst.midi.toByte(), vel.toByte()))
            ev += Ev(tick + SEMI / 2, 0, byteArrayOf(0x89.toByte(), inst.midi.toByte(), 0))
        }
        return archivo(ev, bpm)
    }

    fun acordes(acordes: List<List<Int>>, bpm: Int, repeticiones: Int = 2): ByteArray {
        val ev = ArrayList<Ev>()
        val compas = PPQ * 4
        var i = 0
        repeat(repeticiones) {
            for (notas in acordes) {
                val ini = i * compas
                for (m in notas) {
                    ev += Ev(ini, 1, byteArrayOf(0x90.toByte(), m.toByte(), 90))
                    ev += Ev(ini + compas - 1, 0, byteArrayOf(0x80.toByte(), m.toByte(), 0))
                }
                i++
            }
        }
        return archivo(ev, bpm)
    }
}
