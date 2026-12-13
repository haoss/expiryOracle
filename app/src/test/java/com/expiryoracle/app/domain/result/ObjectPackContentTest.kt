package com.expiryoracle.app.domain.result

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

class ObjectPackContentTest {

    @Test
    fun onlyKettleIsAFreeDemoPack() {
        assertEquals(
            listOf(ObjectPack.NONE, ObjectPack.KETTLE),
            ObjectPack.entries.filter { it.isFree }
        )
    }

    @Test
    fun everyPackHasEightDistinctPairsInEveryLocale() {
        for (locale in listOf("values", "values-ru", "values-uk")) {
            val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(File("src/main/res/$locale/strings.xml"))
            val nodes = document.getElementsByTagName("string-array")
            val arrays = (0 until nodes.length)
                .map { nodes.item(it) as Element }
                .associateBy { it.getAttribute("name") }

            for (pack in ObjectPack.entries - ObjectPack.NONE) {
                for (kind in listOf("explanations", "conclusions")) {
                    val name = "pack_${pack.name.lowercase()}_$kind"
                    val items = arrays.getValue(name).getElementsByTagName("item")
                    val texts = (0 until items.length).map { items.item(it).textContent }
                    assertEquals("$locale $name", 8, texts.size)
                    assertEquals("$locale $name", 8, texts.toSet().size)
                }
            }
        }
    }
}
