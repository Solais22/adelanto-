package com.amaranto.data.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReleaseParserTest {

    private val json = """{"url":"x","tag_name":"v0.10.1","draft":false,"prerelease":false,
        "author":{"login":"a"},"body":"<!-- titulo: Amaranto -->\n## 📄 Plantillas\n- **Plantillas** con contenido. Más texto\n- Otra novedad\r\n\n## 🚧 Todavía no\n- Esto no\n",
        "assets":[{"name":"x.zip","browser_download_url":"https://github.com/a/b/x.zip"},
        {"name":"Amaranto-0.10.1.apk","browser_download_url":"https://github.com/a/b/releases/download/v0.10.1/Amaranto-0.10.1.apk"}]}"""

    @Test
    fun leeVersionApkYNovedades() {
        val offer = ReleaseParser.parse(json)!!
        assertEquals("0.10.1", offer.version)
        assertTrue(offer.apkUrl.endsWith("Amaranto-0.10.1.apk"))
        assertEquals(listOf("Plantillas con contenido", "Otra novedad"), offer.changes)
    }

    @Test
    fun sinApkOBorradorNoOfreceNada() {
        assertNull(ReleaseParser.parse("""{"tag_name":"v1.0.0","draft":false,"assets":[]}"""))
        assertNull(ReleaseParser.parse("""{"tag_name":"v1.0.0","draft":true,"assets":[{"browser_download_url":"https://a/b.apk"}]}"""))
        assertNull(ReleaseParser.parse("""{"tag_name":"nada","assets":[{"browser_download_url":"https://a/b.apk"}]}"""))
        assertNull(ReleaseParser.parse("""{"tag_name":"v1.0.0","assets":[{"browser_download_url":"http://a/b.apk"}]}"""))
        assertNull(ReleaseParser.parse("no es json"))
    }

    @Test
    fun comparaVersionesPorNumero() {
        assertTrue(ReleaseParser.isNewer("0.10.0", "0.9.0"))
        assertTrue(ReleaseParser.isNewer("v1.0", "0.9.9"))
        assertTrue(ReleaseParser.isNewer("0.9.1", "0.9"))
        assertFalse(ReleaseParser.isNewer("0.9.0", "0.9.0"))
        assertFalse(ReleaseParser.isNewer("0.8.0", "0.9.0"))
        assertFalse(ReleaseParser.isNewer("abc", "0.9.0"))
        assertFalse(ReleaseParser.isNewer("0.9.0", "abc"))
    }

    @Test
    fun recortaLasNovedadesLargas() {
        val long = "x".repeat(200)
        val offer = ReleaseParser.parse(
            """{"tag_name":"v2.0.0","body":"## Novedades\n- $long\n- a\n- b\n- c\n- d\n","assets":[{"browser_download_url":"https://a/b.apk"}]}""",
        )!!
        assertEquals(4, offer.changes.size)
        assertEquals(90, offer.changes.first().length)
    }
}
