package com.amaranto.core.docx

import java.io.ByteArrayInputStream
import java.io.IOException
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.helpers.DefaultHandler

/** El archivo no es un documento de Word que se pueda abrir. El mensaje es para la persona. */
class DocxException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Un elemento XML. [name] y los atributos usan siempre los prefijos habituales de Word ("w:p",
 * "r:embed"), sean cuales sean los del archivo.
 */
internal class XmlNode(val name: String, val attributes: Map<String, String>) {
    val children = ArrayList<XmlNode>(0)
    private var buffer: StringBuilder? = null
    val text: String get() = buffer?.toString().orEmpty()

    fun append(chars: CharArray, start: Int, length: Int) {
        (buffer ?: StringBuilder().also { buffer = it }).append(chars, start, length)
    }

    operator fun get(attribute: String): String? = attributes[attribute]

    fun child(name: String): XmlNode? = children.firstOrNull { it.name == name }

    fun all(name: String): List<XmlNode> = children.filter { it.name == name }

    /** El `w:val` del hijo [name], o null si no existe. */
    fun value(name: String): String? = child(name)?.get("w:val")

    /** El primer descendiente llamado [name]. */
    fun find(name: String): XmlNode? {
        for (child in children) {
            if (child.name == name) return child
            child.find(name)?.let { return it }
        }
        return null
    }
}

/**
 * Lee un XML a un árbol. Se rechazan las declaraciones `DOCTYPE` (Word nunca las usa y sirven
 * para ataques) y los árboles desmesurados.
 */
internal object Xml {

    private const val MaxDepth = 120
    private const val MaxNodes = 1_500_000

    private val Prefixes: Map<String, String> = buildMap {
        fun both(prefix: String, transitional: String, strict: String) {
            put("http://schemas.openxmlformats.org/$transitional", prefix)
            put("http://purl.oclc.org/ooxml/$strict", prefix)
        }
        both("w", "wordprocessingml/2006/main", "wordprocessingml/main")
        both("r", "officeDocument/2006/relationships", "officeDocument/relationships")
        both("a", "drawingml/2006/main", "drawingml/main")
        both("wp", "drawingml/2006/wordprocessingDrawing", "drawingml/wordprocessingDrawing")
        both("pic", "drawingml/2006/picture", "drawingml/picture")
        both("m", "officeDocument/2006/math", "officeDocument/math")
        put("http://schemas.openxmlformats.org/markup-compatibility/2006", "mc")
        put("http://schemas.microsoft.com/office/word/2010/wordml", "w14")
        put("http://schemas.microsoft.com/office/word/2012/wordml", "w15")
        put("http://schemas.microsoft.com/office/word/2010/wordprocessingShape", "wps")
        put("urn:schemas-microsoft-com:vml", "v")
        put("http://purl.org/dc/elements/1.1/", "dc")
    }

    fun parse(bytes: ByteArray): XmlNode {
        if (declaresDoctype(bytes)) throw DocxException("El archivo contiene XML no permitido")
        val handler = TreeHandler()
        try {
            val factory = SAXParserFactory.newInstance()
            factory.isNamespaceAware = true
            factory.newSAXParser().parse(ByteArrayInputStream(bytes), handler)
        } catch (error: SAXException) {
            throw damaged(error)
        } catch (error: DocxException) {
            throw error
        } catch (error: IOException) {
            // Por ejemplo, una parte que declara una codificación que no existe.
            throw damaged(error)
        }
        return handler.root ?: throw DocxException("El archivo está dañado: hay una parte vacía")
    }

    private fun damaged(cause: Exception) =
        DocxException("El archivo está dañado: una de sus partes no se puede leer", cause)

    /** Busca "<!DOCTYPE" también en UTF-16, donde las letras van separadas por ceros. */
    private fun declaresDoctype(bytes: ByteArray): Boolean {
        val needle = "<!DOCTYPE"
        var matched = 0
        for (byte in bytes) {
            if (byte.toInt() == 0) continue
            matched = when {
                byte.toInt() == needle[matched].code -> matched + 1
                byte.toInt() == needle[0].code -> 1
                else -> 0
            }
            if (matched == needle.length) return true
        }
        return false
    }

    private class TreeHandler : DefaultHandler() {
        var root: XmlNode? = null
        private val open = ArrayList<XmlNode>()
        private var count = 0

        override fun startElement(uri: String, localName: String, qName: String, attributes: Attributes) {
            if (open.size >= MaxDepth || ++count > MaxNodes) {
                throw DocxException("El documento es demasiado grande o complejo")
            }
            val values = HashMap<String, String>(attributes.length)
            for (index in 0 until attributes.length) {
                val space = attributes.getURI(index)
                values[qualified(space, attributes.getLocalName(index))] = attributes.getValue(index)
            }
            val node = XmlNode(qualified(uri, localName), values)
            val parent = open.lastOrNull()
            if (parent == null) root = node else parent.children.add(node)
            open.add(node)
        }

        override fun endElement(uri: String, localName: String, qName: String) {
            open.removeAt(open.lastIndex)
        }

        override fun characters(chars: CharArray, start: Int, length: Int) {
            open.lastOrNull()?.append(chars, start, length)
        }

        // Nada se descarga de fuera del archivo.
        override fun resolveEntity(publicId: String?, systemId: String?): InputSource =
            InputSource(ByteArrayInputStream(ByteArray(0)))

        private fun qualified(uri: String, localName: String): String {
            if (uri.isEmpty()) return localName
            // Los espacios desconocidos no deben confundirse con los de Word.
            return (Prefixes[uri] ?: "?") + ":" + localName
        }
    }
}
