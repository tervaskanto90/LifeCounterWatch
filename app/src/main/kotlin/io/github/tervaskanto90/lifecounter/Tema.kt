package io.github.tervaskanto90.lifecounter

import androidx.compose.ui.graphics.Color

private val COLOR_CIAN = Color(0xFF4DD0E1)
private val COLOR_NARANJA = Color(0xFFFFB74D)
private val COLOR_ROSA = Color(0xFFF48FB1)
private val COLOR_VIOLETA = Color(0xFFB39DDB)
private val COLOR_DORADO = Color(0xFFFFD54F)
private val COLOR_AZUL = Color(0xFF64B5F6)

/**
 * Un juego de colores, que también distingue los mazos. El nombre queda guardado en el historial:
 * no cambiarlo. Los comandantes nunca repiten el color propio.
 */
enum class Tema(val mio: Color, val rival: Color, val fondoDeBoton: Color, val comandantes: List<Color>) {
    Cian(COLOR_CIAN, COLOR_NARANJA, Color(0xFF143A40), listOf(COLOR_NARANJA, COLOR_ROSA, COLOR_VIOLETA)),
    Violeta(COLOR_VIOLETA, COLOR_NARANJA, Color(0xFF302547), listOf(COLOR_NARANJA, COLOR_ROSA, COLOR_CIAN)),
    Rosa(COLOR_ROSA, COLOR_CIAN, Color(0xFF45202E), listOf(COLOR_NARANJA, COLOR_CIAN, COLOR_VIOLETA)),
    Dorado(COLOR_DORADO, COLOR_VIOLETA, Color(0xFF40340F), listOf(COLOR_CIAN, COLOR_ROSA, COLOR_VIOLETA)),
    Azul(COLOR_AZUL, COLOR_NARANJA, Color(0xFF16304A), listOf(COLOR_NARANJA, COLOR_ROSA, COLOR_VIOLETA)),
}
