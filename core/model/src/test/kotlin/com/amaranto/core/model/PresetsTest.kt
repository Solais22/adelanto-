package com.amaranto.core.model

import com.amaranto.core.model.page.MarginPreset
import com.amaranto.core.model.page.Margins
import com.amaranto.core.model.page.Measures
import com.amaranto.core.model.page.PageSetup
import com.amaranto.core.model.page.PageSize
import com.amaranto.core.model.page.PaperPreset
import com.amaranto.core.model.style.FontSizes
import com.amaranto.core.model.text.DateTexts
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PresetsTest {

    @Test
    fun `las medidas se leen y escriben en centimetros`() {
        assertEquals(1440, Measures.twipsFromCm(2.54))
        assertEquals("2,54", Measures.cmText(1440))
        assertEquals("1,27", Measures.cmText(720))
        assertEquals("21", Measures.cmText(11906))
        assertEquals("0", Measures.cmText(0))
        assertEquals(1440, Measures.parseCm(" 2,54 "))
        assertEquals(1440, Measures.parseCm("2.54"))
        assertNull(Measures.parseCm(""))
        assertNull(Measures.parseCm("-1"))
        assertNull(Measures.parseCm("100"))
        assertNull(Measures.parseCm("NaN"))
        assertNull(Measures.parseCm("dos"))
    }

    @Test
    fun `escribir una medida y volver a leerla casi no la cambia`() {
        for (twips in 0..31680 step 97) {
            val again = Measures.parseCm(Measures.cmText(twips))!!
            // Dos decimales de centímetro son unos tres twips.
            assertTrue(kotlin.math.abs(again - twips) <= 3, "$twips → $again")
        }
    }

    @Test
    fun `los tamanos de papel miden lo que dicen`() {
        assertEquals("21,59 × 27,94 cm", PaperPreset.LETTER.dimensions)
        assertEquals("21,59 × 35,56 cm", PaperPreset.LEGAL.dimensions)
        assertEquals("29,7 × 42 cm", PaperPreset.A3.dimensions)
        assertEquals("21 × 29,7 cm", PaperPreset.A4.dimensions)
        assertEquals("14,8 × 21 cm", PaperPreset.A5.dimensions)
        assertEquals("25,7 × 36,4 cm", PaperPreset.JIS_B4.dimensions)
        assertEquals(PaperPreset.A4, PaperPreset.of(PageSize.A4))
        assertNull(PaperPreset.of(PageSize(5000, 5000)))
    }

    @Test
    fun `todos los margenes prefijados caben en todos los papeles`() {
        for (paper in PaperPreset.entries) {
            for (margins in MarginPreset.entries) {
                PageSetup(paper.size, margins = margins.margins)
            }
        }
        assertEquals(MarginPreset.NARROW, MarginPreset.of(Margins(720, 720, 720, 720)))
        assertNull(MarginPreset.of(Margins(1, 2, 3, 4)))
    }

    @Test
    fun `el tamano de letra sube y baja por la lista`() {
        assertEquals(24, FontSizes.step(22, 1))
        assertEquals(20, FontSizes.step(22, -1))
        assertEquals(22, FontSizes.step(21, 1))
        assertEquals(164, FontSizes.step(144, 1))
        assertEquals(144, FontSizes.step(164, -1))
        assertEquals(144, FontSizes.step(150, -1))
        assertEquals(14, FontSizes.step(16, -1))
        assertEquals(2, FontSizes.step(2, -1))
        assertEquals(3276, FontSizes.step(3270, 1))
        assertEquals("11", FontSizes.text(22))
        assertEquals("10,5", FontSizes.text(21))
    }

    @Test
    fun `la fecha se ofrece escrita en espanol`() {
        val options = DateTexts.options(LocalDateTime.of(2026, 11, 29, 9, 5))
        assertEquals("29/11/2026", options[0])
        assertEquals("29 de noviembre de 2026", options[1])
        assertEquals("domingo, 29 de noviembre de 2026", options[2])
        assertEquals("2026-11-29", options[4])
        assertEquals("09:05", options[5])
    }
}
