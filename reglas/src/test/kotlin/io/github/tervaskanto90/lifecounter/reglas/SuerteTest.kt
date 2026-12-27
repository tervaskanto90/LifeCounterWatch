package io.github.tervaskanto90.lifecounter.reglas

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class SuerteTest {
    @Test
    fun `salen todas las caras y ninguna otra`() {
        val azar = Random(1)
        for (suerte in Suerte.entries) {
            assertEquals((1..suerte.caras).toSet(), List(2000) { suerte.tirar(azar) }.toSet())
        }
    }
}
