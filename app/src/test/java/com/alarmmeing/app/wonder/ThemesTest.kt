package com.alarmmeing.app.ui.wonder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemesTest {
    @Test fun thirtyUniqueThemes() {
        val ids = Themes.all.map { it.id }
        assertEquals(30, ids.size)
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun everyThemeIsComplete() {
        Themes.all.forEach { th ->
            assertEquals(th.id, 4, th.glyphs.size)
            assertTrue(th.id, th.quotes.isNotEmpty())
            assertTrue(th.id, th.name.isNotBlank())
            assertEquals(th, Themes.byId(th.id))
        }
    }
}
