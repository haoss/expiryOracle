package com.expiryoracle.app.presentation.result

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class LabelContentTest {

    private val locales = listOf("values", "values-ru", "values-uk")
    private val arrays = listOf("label_compositions", "label_storage", "label_best_before")

    private fun items(locale: String, name: String): List<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/$locale/strings.xml"))
        val nodes = document.getElementsByTagName("string-array")
        val array = (0 until nodes.length)
            .map { nodes.item(it) as Element }
            .single { it.getAttribute("name") == name }
        val entries = array.getElementsByTagName("item")
        return (0 until entries.length).map { entries.item(it).textContent }
    }

    @Test
    fun everyLocaleHasTwentyDistinctTextsPerSection() {
        for (locale in locales) {
            for (name in arrays) {
                val texts = items(locale, name)
                assertTrue("$locale $name", texts.size >= 20)
                assertEquals("$locale $name", texts.size, texts.toSet().size)
            }
        }
    }

    @Test
    fun bestBeforeNeverReadsAsDateOrNumberOfYears() {
        val years = Regex("\\d|\\b(years?|лет|года?|років|рік|роки)\\b", RegexOption.IGNORE_CASE)
        for (locale in locales) {
            items(locale, "label_best_before").forEach {
                assertFalse("$locale: $it", years.containsMatchIn(it))
            }
        }
    }

    @Test
    fun russianAndUkrainianTermsContinueTheBestBeforeHeading() {
        // The heading ends with "до", so a term cannot open with a conjunction.
        for (locale in listOf("values-ru", "values-uk")) {
            items(locale, "label_best_before").forEach {
                assertFalse("$locale: $it", it.startsWith("пока ") || it.startsWith("доки "))
            }
        }
    }

    @Test
    fun variantIsStableForSeedAndWithinBounds() {
        repeat(200) { seed ->
            val variant = labelVariantOf(seed, 20, 20, 20)
            assertEquals(variant, labelVariantOf(seed, 20, 20, 20))
            assertTrue(variant.composition in 0..19)
            assertTrue(variant.storage in 0..19)
            assertTrue(variant.bestBefore in 0..19)
        }
    }
}
