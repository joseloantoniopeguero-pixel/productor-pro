package com.productorpro.app

val NOTAS = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
val SOLFEO = listOf("Do", "Do#", "Re", "Re#", "Mi", "Fa", "Fa#", "Sol", "Sol#", "La", "La#", "Si")

enum class Escala(val nombre: String, val intervalos: List<Int>, val descripcion: String) {
    MAYOR("Mayor", listOf(0, 2, 4, 5, 7, 9, 11), "Alegre y luminosa. Pop, bachata, merengue."),
    MENOR("Menor natural", listOf(0, 2, 3, 5, 7, 8, 10), "Melancólica. La base de mucho reguetón y trap."),
    ARMONICA("Menor armónica", listOf(0, 2, 3, 5, 7, 8, 11), "Menor con un V mayor: tensión clásica, muy usada en salsa y bolero."),
    DORICO("Dórico", listOf(0, 2, 3, 5, 7, 9, 10), "Menor con un toque brillante. R&B, funk, house."),
    FRIGIO("Frigio", listOf(0, 1, 3, 5, 7, 8, 10), "Oscuro y tenso, por su segundo grado a medio tono. Trap y sonidos \"españoles\".")
}

data class Acorde(val grado: String, val nombre: String, val notas: List<Int>)

data class Progresion(
    val id: String,
    val nombre: String,
    val escala: Escala,
    val grados: List<Int>,
    val septimas: Boolean,
    val nota: String
)

object Teoria {
    private val ROMANOS = listOf("I", "II", "III", "IV", "V", "VI", "VII")

    fun nombreNota(n: Int) = "${NOTAS[((n % 12) + 12) % 12]} (${SOLFEO[((n % 12) + 12) % 12]})"

    fun notasEscala(raiz: Int, e: Escala) = e.intervalos.map { (raiz + it) % 12 }

    /** Acorde construido sobre el grado [g] (0..6) de la escala, apilando terceras. */
    fun acorde(raiz: Int, e: Escala, g: Int, septima: Boolean): Acorde {
        val base = 60 + raiz - if (raiz > 6) 12 else 0
        val n = e.intervalos.size
        val indices = if (septima) listOf(g, g + 2, g + 4, g + 6) else listOf(g, g + 2, g + 4)
        val notas = indices.map { i -> base + e.intervalos[i % n] + 12 * (i / n) }
        val iv = notas.map { it - notas[0] }
        val tercera = iv[1]
        val quinta = iv[2]
        val raizNombre = NOTAS[(notas[0] % 12 + 12) % 12]
        val (sufijo, menorMin) = if (!septima) {
            when {
                tercera == 4 && quinta == 7 -> "" to false
                tercera == 3 && quinta == 7 -> "m" to true
                tercera == 3 && quinta == 6 -> "dim" to true
                tercera == 4 && quinta == 8 -> "aug" to false
                else -> "" to false
            }
        } else {
            val sep = iv[3]
            when {
                tercera == 4 && quinta == 7 && sep == 11 -> "maj7" to false
                tercera == 4 && quinta == 7 && sep == 10 -> "7" to false
                tercera == 3 && quinta == 7 && sep == 10 -> "m7" to true
                tercera == 3 && quinta == 6 && sep == 10 -> "m7b5" to true
                tercera == 3 && quinta == 7 && sep == 11 -> "m(maj7)" to true
                tercera == 3 && quinta == 6 && sep == 9 -> "dim7" to true
                else -> (if (tercera == 3) "m7" else "7") to (tercera == 3)
            }
        }
        var romano = ROMANOS[g]
        if (menorMin) romano = romano.lowercase()
        if (sufijo.startsWith("dim") || sufijo == "m7b5") romano += "°"
        if (sufijo == "aug") romano += "+"
        if (septima) romano += if (sufijo == "maj7") "maj7" else "7"
        return Acorde(romano, raizNombre + sufijo, notas)
    }

    fun diatonicos(raiz: Int, e: Escala, septimas: Boolean) = (0 until 7).map { acorde(raiz, e, it, septimas) }

    fun progresion(raiz: Int, p: Progresion) = p.grados.map { acorde(raiz, p.escala, it, p.septimas) }

    val progresiones = listOf(
        Progresion("reggaeton", "Reguetón / urbano", Escala.MENOR, listOf(0, 5, 2, 6), false,
            "i–VI–III–VII: la progresión más típica del urbano en menor."),
        Progresion("trap", "Trap oscuro (frigio)", Escala.FRIGIO, listOf(0, 1, 0, 6), false,
            "El segundo grado a medio tono de la tónica da la tensión oscura."),
        Progresion("hiphop", "Hip-hop / boom bap", Escala.MENOR, listOf(0, 5, 3, 0), false,
            "i–VI–iv–i: melancólica, ideal para samplear encima."),
        Progresion("rnb", "R&B (con séptimas)", Escala.MAYOR, listOf(1, 4, 0, 5), true,
            "ii7–V7–Imaj7–vi7: el clásico \"2-5-1\" con color de soul."),
        Progresion("bachata", "Bachata", Escala.MAYOR, listOf(0, 3, 4, 0), false,
            "I–IV–V–I: la base de mucha música tropical. La magia está en el requinto."),
        Progresion("tropical", "Merengue (tónica-dominante)", Escala.MAYOR, listOf(0, 4, 4, 0), false,
            "I–V–V–I: muchos merengues alternan tónica y dominante."),
        Progresion("salsa", "Salsa (menor)", Escala.ARMONICA, listOf(0, 3, 4, 0), false,
            "i–iv–V–i con la menor armónica: el V mayor tensa y resuelve."),
        Progresion("house", "House / electrónica", Escala.MENOR, listOf(0, 6, 5, 6), false,
            "i–VII–VI–VII: hipnótica, perfecta para repetir con sidechain."),
        Progresion("pop", "Pop", Escala.MAYOR, listOf(0, 4, 5, 3), false,
            "I–V–vi–IV: la progresión de cientos de éxitos.")
    )

    fun progresionPorId(id: String?) = progresiones.firstOrNull { it.id == id }
}
