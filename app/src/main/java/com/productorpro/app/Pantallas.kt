package com.productorpro.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// ------------------------------------------------------------------ TIPS

@Composable
fun PantallaTips(irRitmo: (String) -> Unit) {
    var genero by remember { mutableStateOf<Genero?>(null) }
    var nivel by remember { mutableStateOf<Nivel?>(null) }
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    var buscar by remember { mutableStateOf("") }
    var soloFav by remember { mutableStateOf(false) }
    val abiertos = remember { mutableStateListOf<Int>() }
    val delDia = Tips.tipDelDia()

    val lista = Tips.todos.filter { t ->
        (genero == null || t.generos.isEmpty() || genero in t.generos) &&
            (nivel == null || t.nivel == nivel) &&
            (categoria == null || t.categoria == categoria) &&
            (!soloFav || t.id.toString() in Prefs.favoritos) &&
            (buscar.isBlank() || t.titulo.contains(buscar, true) || t.texto.contains(buscar, true))
    }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Cabecera("Productor Pro", "${Tips.todos.size} tips de producción musical")
            Column(Modifier.padding(horizontal = 16.dp)) {
                Tarjeta(color = Panel2, onClick = { if (delDia.id in abiertos) abiertos.remove(delDia.id) else abiertos.add(delDia.id) }) {
                    Text("✨ TIP DEL DÍA", color = Cian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(delDia.titulo, color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(delDia.texto, color = Suave, fontSize = 14.sp, maxLines = if (delDia.id in abiertos) 20 else 2)
                }
                OutlinedTextField(
                    value = buscar, onValueChange = { buscar = it },
                    placeholder = { Text("🔍 Buscar (ej. 808, voz, swing)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )
            }
            FilaChips {
                Chip("★ Favoritos", soloFav, Ambar) { soloFav = !soloFav }
                Chip("Todos los géneros", genero == null) { genero = null }
                Genero.values().forEach { g -> Chip(g.etiqueta, genero == g) { genero = if (genero == g) null else g } }
            }
            FilaChips {
                Chip("Todos los niveles", nivel == null, Cian) { nivel = null }
                Nivel.values().forEach { n -> Chip(n.etiqueta, nivel == n, colorNivel(n)) { nivel = if (nivel == n) null else n } }
            }
            FilaChips {
                Chip("Todas", categoria == null, Cian) { categoria = null }
                Categoria.values().forEach { c -> Chip("${c.icono} ${c.etiqueta}", categoria == c, Cian) { categoria = if (categoria == c) null else c } }
            }
            Text("${lista.size} tips", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }
        items(lista, key = { it.id }) { t ->
            val abierto = t.id in abiertos
            Box(Modifier.padding(horizontal = 16.dp)) {
                Tarjeta(onClick = { if (abierto) abiertos.remove(t.id) else abiertos.add(t.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.categoria.icono, fontSize = 20.sp)
                        Text(t.titulo, color = Texto, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 8.dp))
                        Text(
                            if (t.id.toString() in Prefs.favoritos) "★" else "☆", color = Ambar, fontSize = 22.sp,
                            modifier = Modifier.clickable { Prefs.alternarFavorito(t.id) }.padding(start = 8.dp)
                        )
                    }
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Etiqueta(t.nivel.etiqueta, colorNivel(t.nivel))
                        if (t.generos.isEmpty()) Etiqueta("Todos los géneros", Suave)
                        else t.generos.forEach { Etiqueta(it.etiqueta, Violeta) }
                    }
                    if (abierto) {
                        Text(t.texto, color = Texto, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 10.dp))
                        if (t.pruebalo.isNotBlank()) {
                            Box(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel2).padding(12.dp)) {
                                Column {
                                    Text("🧪 PRUÉBALO", color = Cian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(t.pruebalo, color = Texto, fontSize = 14.sp)
                                }
                            }
                        }
                        t.ritmo?.let { r -> Boton("🥁 Escuchar el ritmo", Modifier.padding(top = 10.dp).fillMaxWidth()) { irRitmo(r) } }
                    } else {
                        Text(t.texto, color = Suave, fontSize = 13.sp, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        item { Espacio(20) }
    }
}

// ------------------------------------------------------------------ GÉNEROS

@Composable
fun PantallaGeneros(irRitmo: (String) -> Unit, irProg: (String) -> Unit) {
    var filtro by remember { mutableStateOf<Genero?>(null) }
    var abierto by remember { mutableStateOf<String?>(null) }
    val lista = Fichas.todas.filter { filtro == null || it.genero == filtro }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Cabecera("Guía de géneros", "Tempos típicos, elementos y claves de mezcla")
            FilaChips {
                Chip("Todos", filtro == null) { filtro = null }
                Genero.values().forEach { g -> Chip(g.etiqueta, filtro == g) { filtro = if (filtro == g) null else g } }
            }
        }
        items(lista, key = { it.nombre }) { f ->
            val ab = abierto == f.nombre
            Box(Modifier.padding(horizontal = 16.dp)) {
                Tarjeta(onClick = { abierto = if (ab) null else f.nombre }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(f.nombre, color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("${f.bpm} · ${f.tonalidad}", color = Cian, fontSize = 13.sp)
                        }
                        Text(if (ab) "▲" else "▼", color = Suave)
                    }
                    if (ab) {
                        Text("ELEMENTOS CLAVE", color = Violeta, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        f.elementos.forEach { Text("• $it", color = Texto, fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp)) }
                        Text("EN LA MEZCLA", color = Violeta, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        f.mezcla.forEach { Text("• $it", color = Texto, fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp)) }
                        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            f.ritmo?.let { r -> Boton("🥁 Ritmo", Modifier.weight(1f)) { irRitmo(r) } }
                            f.progresion?.let { p -> Boton("🎹 Acordes", Modifier.weight(1f), Cian) { irProg(p) } }
                        }
                        Text("Los tempos son rangos habituales, no reglas: cada canción decide.", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
        item { Espacio(20) }
    }
}

// ------------------------------------------------------------------ RITMOS

@Composable
fun PantallaRitmos(sel: String, onSel: (String) -> Unit) {
    val ctx = LocalContext.current
    val base = Ritmos.porId(sel) ?: Ritmos.todos[0]
    var filas by remember(base.id) { mutableStateOf(base.filas) }
    var bpm by remember(base.id) { mutableIntStateOf(base.bpm) }
    var bpmUi by remember(base.id) { mutableFloatStateOf(base.bpm.toFloat()) }
    var swing by remember(base.id) { mutableIntStateOf(base.swing) }
    var swingUi by remember(base.id) { mutableFloatStateOf(base.swing.toFloat()) }
    val rep = remember { Reproductor() }
    var sonando by remember { mutableStateOf(false) }
    var paso by remember { mutableIntStateOf(-1) }

    fun reproducir() {
        val pos = rep.posicion()
        val frac = if (pos >= 0 && rep.frames > 0) pos.toDouble() / rep.frames else 0.0
        val pcm = Sinte.renderBucle(filas, base.pasos, bpm, swing)
        rep.tocar(pcm, true, (frac * pcm.size).toInt())
        sonando = true
    }

    DisposableEffect(Unit) { onDispose { rep.detener() } }
    LaunchedEffect(base.id) { rep.detener(); sonando = false }
    LaunchedEffect(filas, bpm, swing) { if (sonando) reproducir() }
    LaunchedEffect(sonando) {
        while (sonando) {
            val p = rep.posicion()
            paso = if (p < 0 || rep.frames == 0) -1 else (p.toLong() * base.pasos / rep.frames).toInt()
            delay(25)
        }
        paso = -1
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("Caja de ritmos", "Escucha, edita y exporta a MIDI")
        FilaChips { Ritmos.todos.forEach { p -> Chip(p.nombre, p.id == base.id) { onSel(p.id) } } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(base.nota, color = Suave, fontSize = 13.sp, modifier = Modifier.padding(vertical = 6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Boton(if (sonando) "■ Parar" else "▶ Reproducir", Modifier.weight(1f), if (sonando) Rosa else Violeta) {
                    if (sonando) { rep.detener(); sonando = false } else reproducir()
                }
                BotonSec("↺") { filas = base.filas; bpm = base.bpm; bpmUi = base.bpm.toFloat(); swing = base.swing; swingUi = base.swing.toFloat() }
                BotonSec("MIDI") { compartirMidi(ctx, Midi.patron(filas, base.pasos, bpm, swing), "${base.id}_${bpm}bpm") }
            }
            Text("Tempo: ${bpmUi.roundToInt()} BPM", color = Texto, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
            Slider(
                value = bpmUi, onValueChange = { bpmUi = it }, valueRange = 60f..200f,
                onValueChangeFinished = { bpm = bpmUi.roundToInt() },
                colors = SliderDefaults.colors(thumbColor = Violeta, activeTrackColor = Violeta)
            )
            Text("Swing: ${swingUi.roundToInt()} %", color = Texto, fontWeight = FontWeight.SemiBold)
            Slider(
                value = swingUi, onValueChange = { swingUi = it }, valueRange = 50f..75f,
                onValueChangeFinished = { swing = swingUi.roundToInt() },
                colors = SliderDefaults.colors(thumbColor = Cian, activeTrackColor = Cian)
            )
            Text("Toca una casilla: vacía → normal → acento → suave", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        }
        // Cuadrícula
        val anchoCelda = if (base.pasos > 16) 22.dp else 0.dp
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Column(Modifier.width(86.dp)) {
                filas.forEach { (inst, _) ->
                    Box(Modifier.height(34.dp), contentAlignment = Alignment.CenterStart) {
                        Text(inst.nombre, color = Texto, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
            val scroll = if (base.pasos > 16) Modifier.horizontalScroll(rememberScrollState()) else Modifier
            Column(Modifier.weight(1f).then(scroll)) {
                filas.forEachIndexed { fi, (inst, s) ->
                    Row(Modifier.height(34.dp), verticalAlignment = Alignment.CenterVertically) {
                        for (k in 0 until base.pasos) {
                            val c = s.getOrElse(k) { '.' }
                            val v = Ritmos.velocidad(c)
                            val fondo = when {
                                v > 0f -> Violeta.copy(alpha = 0.3f + 0.7f * v)
                                (k / 4) % 2 == 0 -> Panel2
                                else -> Panel
                            }
                            val mod = if (anchoCelda.value > 0) Modifier.width(anchoCelda) else Modifier.weight(1f)
                            Box(
                                mod.height(30.dp).padding(1.5.dp).clip(RoundedCornerShape(5.dp)).background(fondo)
                                    .then(if (k == paso) Modifier.border(2.dp, Cian, RoundedCornerShape(5.dp)) else Modifier)
                                    .clickable {
                                        val nueva = StringBuilder(s.padEnd(base.pasos, '.'))
                                        nueva.setCharAt(k, Ritmos.siguiente(c))
                                        filas = filas.mapIndexed { i, par -> if (i == fi) inst to nueva.toString() else par }
                                    }
                            )
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(16.dp)) {
            Text(
                "Los sonidos son sintéticos y los patrones son una base para aprender. Exporta a MIDI y ponles tus propios sonidos en tu DAW (FL Studio, Ableton, Logic…).",
                color = Suave, fontSize = 12.sp
            )
        }
    }
}

// ------------------------------------------------------------------ ARMONÍA

@Composable
fun PantallaArmonia(progSel: String, onProg: (String) -> Unit) {
    val ctx = LocalContext.current
    val prog = Teoria.progresionPorId(progSel) ?: Teoria.progresiones[0]
    var raiz by remember { mutableIntStateOf(9) }
    var escala by remember(prog.id) { mutableStateOf(prog.escala) }
    var septimas by remember(prog.id) { mutableStateOf(prog.septimas) }
    val rep = remember { Reproductor() }
    DisposableEffect(Unit) { onDispose { rep.detener() } }

    val diat = Teoria.diatonicos(raiz, escala, septimas)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("Armonía", "Escalas, acordes y progresiones por género")
        Text("Tonalidad", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        FilaChips { NOTAS.forEachIndexed { i, n -> Chip(n, raiz == i, Cian) { raiz = i } } }
        Text("Escala", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        FilaChips {
            Escala.values().forEach { e -> Chip(e.nombre, escala == e) { escala = e } }
            Chip(if (septimas) "Con 7as ✓" else "Con 7as", septimas, Ambar) { septimas = !septimas }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(escala.descripcion, color = Suave, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
            Text(
                "Notas: " + Teoria.notasEscala(raiz, escala).joinToString(" · ") { NOTAS[it] },
                color = Texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 4.dp)
            )
            Text("Toca un acorde para escucharlo", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            diat.forEach { a ->
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(Panel2)
                        .clickable { rep.tocar(Sinte.renderAcordes(listOf(a.notas), 1.4), false) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(a.grado, color = Cian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(a.nombre, color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Progresiones por género", color = Texto, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 14.dp))
        Text("Se tocan en la tonalidad que elijas arriba", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        Column(Modifier.padding(horizontal = 16.dp)) {
            Teoria.progresiones.forEach { p ->
                val acordes = Teoria.progresion(raiz, p)
                val activa = p.id == prog.id
                Tarjeta(color = if (activa) Panel2 else Panel, onClick = { onProg(p.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, color = if (activa) Violeta else Texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${p.escala.nombre} · " + acordes.joinToString(" – ") { it.grado }, color = Cian, fontSize = 12.sp)
                        }
                    }
                    Text(acordes.joinToString("   ") { it.nombre }, color = Texto, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                    Text(p.nota, color = Suave, fontSize = 13.sp)
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Boton("▶ Escuchar", Modifier.weight(1f)) { onProg(p.id); rep.tocar(Sinte.renderAcordes(acordes.map { it.notas }, 1.2), false) }
                        BotonSec("MIDI") { compartirMidi(ctx, Midi.acordes(acordes.map { it.notas }, 90), "${p.id}_${NOTAS[raiz].replace("#", "s")}") }
                    }
                }
            }
        }
        Espacio(20)
    }
}

// ------------------------------------------------------------------ HERRAMIENTAS

private val CHECKLISTS = listOf(
    Triple("mix", "🎚️ Antes de mezclar", listOf(
        "Sesión ordenada, con colores y pistas con nombre",
        "Tomas de voz editadas (respiraciones fuertes, ruidos)",
        "Afinación y tiempos revisados",
        "Ninguna pista llega cerca de 0 dB",
        "Canción de referencia importada"
    )),
    Triple("mas", "💿 Antes de exportar el master", listOf(
        "Escuchada en al menos 3 sistemas (audífonos, móvil, carro)",
        "Comparada con la referencia al mismo volumen",
        "Loudness medido en LUFS",
        "Pico real (true peak) en -1 dBTP o menos",
        "Sin clics ni cortes al principio y al final",
        "Exportado en WAV de 24 bits"
    )),
    Triple("ent", "🤝 Antes de entregar a un artista", listOf(
        "Split sheet (reparto) firmado",
        "Licencia o condiciones por escrito",
        "Versiones: master, instrumental y acapella",
        "Pistas separadas (stems) si se acordó",
        "Créditos y metadatos correctos",
        "Copia de seguridad del proyecto"
    ))
)

@Composable
fun PantallaHerramientas() {
    var bpmTxt by remember { mutableStateOf("95") }
    val toques = remember { mutableStateListOf<Long>() }
    val bpm = bpmTxt.toDoubleOrNull()?.takeIf { it in 20.0..400.0 } ?: 95.0
    val negra = 60000.0 / bpm

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("Herramientas", "BPM, delays, reverb y listas de verificación")
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = bpmTxt, onValueChange = { bpmTxt = it.filter { c -> c.isDigit() || c == '.' }.take(6) },
                    label = { Text("BPM") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(120.dp)
                )
                Box(
                    Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(14.dp)).background(Violeta).clickable {
                        val ahora = System.currentTimeMillis()
                        if (toques.isNotEmpty() && ahora - toques.last() > 2000) toques.clear()
                        toques.add(ahora)
                        if (toques.size > 8) toques.removeAt(0)
                        if (toques.size >= 2) {
                            val medio = (toques.last() - toques.first()).toDouble() / (toques.size - 1)
                            bpmTxt = (60000.0 / medio).roundToInt().toString()
                        }
                    },
                    contentAlignment = Alignment.Center
                ) { Text("👆 TAP TEMPO", color = Fondo, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
            Text("Toca al ritmo de la canción al menos 4 veces.", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

            Text("⏱️ Tiempos de delay a ${fmt(bpm)} BPM", color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                listOf("Figura", "Normal", "Puntillo", "Tresillo").forEachIndexed { i, h ->
                    Text(h, color = Cian, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(if (i == 0) 1.4f else 1f))
                }
            }
            listOf("Redonda (1/1)" to 4.0, "Blanca (1/2)" to 2.0, "Negra (1/4)" to 1.0, "Corchea (1/8)" to 0.5, "Semicorchea (1/16)" to 0.25, "Fusa (1/32)" to 0.125).forEach { (n, f) ->
                val ms = negra * f
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text(n, color = Texto, fontSize = 13.sp, modifier = Modifier.weight(1.4f))
                    Text("${fmt(ms)} ms", color = Texto, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("${fmt(ms * 1.5)} ms", color = Texto, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("${fmt(ms * 2 / 3)} ms", color = Texto, fontSize = 13.sp, modifier = Modifier.weight(1f))
                }
            }
            Text("Para un LFO o trémolo sincronizado: negra = ${fmt(1000 / negra, 2)} Hz · corchea = ${fmt(2000 / negra, 2)} Hz", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

            Tarjeta(color = Panel2) {
                Text("🌫️ Reverb al tempo", color = Texto, fontWeight = FontWeight.Bold)
                val pre = negra / 16
                Text("Pre-delay (1/64): ${fmt(pre)} ms", color = Texto, fontSize = 14.sp)
                Text("Cola corta (negra − pre-delay): ${fmt(negra - pre)} ms", color = Texto, fontSize = 14.sp)
                Text("Cola larga (blanca − pre-delay): ${fmt(negra * 2 - pre)} ms", color = Texto, fontSize = 14.sp)
                Text("Una reverb que se apaga antes del siguiente golpe deja la mezcla limpia y con ritmo.", color = Suave, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }

            CHECKLISTS.forEach { (id, titulo, items) ->
                val hechos = items.indices.count { "$id$it" in Prefs.marcados }
                Row(Modifier.padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(titulo, color = Texto, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("$hechos/${items.size}", color = if (hechos == items.size) Verde else Suave, fontWeight = FontWeight.Bold)
                    Text("  ↺", color = Suave, fontSize = 18.sp, modifier = Modifier.clickable { Prefs.limpiarChecks(id) })
                }
                items.forEachIndexed { i, txt ->
                    val k = "$id$i"
                    val ok = k in Prefs.marcados
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { Prefs.alternarCheck(k) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(if (ok) Verde else Panel2),
                            contentAlignment = Alignment.Center
                        ) { if (ok) Text("✓", color = Fondo, fontWeight = FontWeight.Bold) }
                        Text(txt, color = if (ok) Suave else Texto, fontSize = 14.sp, modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }
            Espacio(24)
        }
    }
}

fun fmt(v: Double, dec: Int = 1): String =
    if (dec == 1) "%.1f".format(v).removeSuffix(".0").removeSuffix(",0") else "%.${dec}f".format(v)

@Suppress("unused")
private val sinUso = Color.Transparent
