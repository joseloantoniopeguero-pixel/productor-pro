package com.productorpro.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File

val Fondo = Color(0xFF0F1115)
val Panel = Color(0xFF161A21)
val Panel2 = Color(0xFF1E232C)
val Violeta = Color(0xFFA78BFA)
val Cian = Color(0xFF22D3EE)
val Texto = Color(0xFFE5E7EB)
val Suave = Color(0xFF9CA3AF)
val Rosa = Color(0xFFF472B6)
val Verde = Color(0xFF34D399)
val Ambar = Color(0xFFFBBF24)

/** Favoritos y checklists guardados en el teléfono. */
object Prefs {
    private lateinit var ctx: Context
    var favoritos by mutableStateOf(setOf<String>())
        private set
    var marcados by mutableStateOf(setOf<String>())
        private set

    fun init(c: Context) {
        ctx = c.applicationContext
        val p = ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        favoritos = p.getStringSet("fav", emptySet())!!.toSet()
        marcados = p.getStringSet("checks", emptySet())!!.toSet()
    }

    private fun guardar() {
        ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE).edit()
            .putStringSet("fav", favoritos).putStringSet("checks", marcados).apply()
    }

    fun alternarFavorito(id: Int) {
        val k = id.toString()
        favoritos = if (k in favoritos) favoritos - k else favoritos + k
        guardar()
    }

    fun alternarCheck(k: String) {
        marcados = if (k in marcados) marcados - k else marcados + k
        guardar()
    }

    fun limpiarChecks(prefijo: String) {
        marcados = marcados.filterNot { it.startsWith(prefijo) }.toSet()
        guardar()
    }
}

fun compartirMidi(ctx: Context, datos: ByteArray, nombre: String) {
    val dir = File(ctx.cacheDir, "midi").apply { mkdirs() }
    val f = File(dir, "$nombre.mid")
    f.writeBytes(datos)
    val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "audio/midi"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(i, "Guardar o enviar MIDI"))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Violeta, secondary = Cian, background = Fondo, surface = Panel)) {
                App()
            }
        }
    }
}

@Composable
fun App() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var ritmoSel by rememberSaveable { mutableStateOf("reggaeton") }
    var progSel by rememberSaveable { mutableStateOf("reggaeton") }
    val irRitmo: (String) -> Unit = { ritmoSel = it; tab = 2 }
    val irProg: (String) -> Unit = { progSel = it; tab = 3 }

    Column(Modifier.fillMaxSize().background(Fondo).systemBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> PantallaTips(irRitmo)
                1 -> PantallaGeneros(irRitmo, irProg)
                2 -> PantallaRitmos(ritmoSel) { ritmoSel = it }
                3 -> PantallaArmonia(progSel) { progSel = it }
                else -> PantallaHerramientas()
            }
        }
        NavigationBar(containerColor = Panel) {
            listOf("💡" to "Tips", "🎧" to "Géneros", "🥁" to "Ritmos", "🎹" to "Armonía", "🛠️" to "Herram.").forEachIndexed { i, (ic, l) ->
                NavigationBarItem(
                    selected = tab == i, onClick = { tab = i },
                    icon = { Text(ic, fontSize = 20.sp) },
                    label = { Text(l, fontSize = 11.sp, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedTextColor = Violeta, unselectedTextColor = Suave, indicatorColor = Panel2
                    )
                )
            }
        }
    }
}

// ------------------------------------------------------------------ componentes

@Composable
fun Cabecera(titulo: String, sub: String = "") {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
        Text(titulo, color = Texto, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (sub.isNotBlank()) Text(sub, color = Suave, fontSize = 13.sp)
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, color: Color = Panel, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 5.dp).let { if (onClick != null) it.clickable { onClick() } else it },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) { Column(Modifier.padding(14.dp)) { content() } }
}

@Composable
fun Chip(texto: String, sel: Boolean, color: Color = Violeta, onClick: () -> Unit) {
    Text(
        texto, fontSize = 13.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
        color = if (sel) Fondo else Texto,
        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(if (sel) color else Panel2)
            .clickable { onClick() }.padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
fun FilaChips(content: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) { content() }
}

@Composable
fun Etiqueta(texto: String, color: Color) {
    Text(
        texto, fontSize = 11.sp, color = color, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 7.dp, vertical = 2.dp)
    )
}

@Composable
fun Boton(texto: String, modifier: Modifier = Modifier, color: Color = Violeta, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(color).clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { Text(texto, color = Fondo, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
fun BotonSec(texto: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(Panel2).clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { Text(texto, color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
}

fun colorNivel(n: Nivel) = when (n) { Nivel.P -> Verde; Nivel.I -> Ambar; Nivel.A -> Rosa }

@Composable
fun Espacio(h: Int = 8) = Box(Modifier.height(h.dp))
