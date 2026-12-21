package com.solartracker.pro.data

import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WeatherCacheTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun legacyAndInterruptedWrites() {
        val dir = folder.root
        val cache = WeatherCache(dir, "ensemble")
        File(dir, "ensemble.meta").writeText("52;21;100")
        File(dir, "ensemble.json").writeText("old")
        File(dir, "ensemble.model").writeText("icon")
        assertEquals(listOf("52", "21", "100", "icon") to "old", cache.read())
        cache.write("51;22;120;ecmwf", "new\ndata")
        File(dir, "ensemble-part.tmp").writeText("53;20;130;icon\npartial")
        assertTrue(runCatching { cache.write("invalid", "") }.isFailure)
        assertEquals(listOf("51", "22", "120", "ecmwf") to "new\ndata", cache.read())
        cache.write("52;21;140;icon", "latest")
        assertEquals("latest", cache.read().second)
    }
}
