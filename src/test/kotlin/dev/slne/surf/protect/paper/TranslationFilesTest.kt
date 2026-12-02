package dev.slne.surf.protect.paper

import dev.slne.surf.core.i18n.TranslationFiles
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslationFilesTest {
    @Test
    fun `translation files are valid`() {
        assertEquals(emptyList<String>(), TranslationFiles.problems(listOf("protect"), javaClass.classLoader))
    }
}
