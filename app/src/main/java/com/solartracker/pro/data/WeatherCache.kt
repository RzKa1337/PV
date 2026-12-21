package com.solartracker.pro.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/** A single rename publishes both the weather document and its location, timestamp and model. */
internal class WeatherCache(private val dir: File, private val name: String) {
    private val file = File(dir, "$name.cache")

    fun write(metadata: String, json: String) {
        require('\n' !in metadata && '\r' !in metadata && json.isNotBlank())
        val tmp = File.createTempFile("$name-", ".tmp", dir)
        try {
            tmp.bufferedWriter().use {
                it.write(metadata)
                it.newLine()
                it.write(json)
            }
            Files.move(tmp.toPath(), file.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        } finally {
            tmp.delete()
        }
    }

    fun read(): Pair<List<String>, String> {
        if (file.isFile) return file.bufferedReader().use {
            val header = requireNotNull(it.readLine())
            header.split(';') to it.readText().also { text -> require(text.isNotBlank()) }
        }
        // Keep existing installations usable offline until their next refresh.
        val header = File(dir, "$name.meta").readText().trim().split(';')
        val model = File(dir, "$name.model").takeIf { it.isFile }?.readText()?.trim()
        return (header + listOfNotNull(model)) to File(dir, "$name.json").readText()
    }
}
