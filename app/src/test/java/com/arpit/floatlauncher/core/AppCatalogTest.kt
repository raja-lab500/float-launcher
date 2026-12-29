package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCatalogTest {
    private val apps = listOf(
        AppEntry("Zed", "com.z", "A"),
        AppEntry("alpha", "com.a", "B"),
        AppEntry("Beta", "com.b", "C"),
    )

    @Test fun emptyQueryKeepsAll() {
        assertEquals(3, AppCatalog.filter(apps, "   ").size)
    }

    @Test fun filterIgnoresCaseAndSpaces() {
        assertEquals(listOf("alpha"), AppCatalog.filter(apps, "  ALP ").map { it.label })
    }

    @Test fun filterMatchesPackageName() {
        assertEquals(listOf("Beta"), AppCatalog.filter(apps, "com.b").map { it.label })
    }

    @Test fun arrangePutsFavouritesFirst() {
        assertEquals(listOf("Zed", "alpha", "Beta"), AppCatalog.arrange(apps, setOf("com.z")).map { it.label })
    }

    @Test fun arrangeSortsAlphabeticallyIgnoringCase() {
        assertEquals(listOf("alpha", "Beta", "Zed"), AppCatalog.arrange(apps, emptySet()).map { it.label })
    }

    @Test fun visibleCombinesFilterAndOrder() {
        assertEquals(listOf("alpha", "Beta"), AppCatalog.visible(apps, emptySet(), "a").map { it.label })
    }
}
