package com.example.tthnggic.data

import android.content.Context
import com.example.tthnggic.model.AppData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class JsonStore(private val context: Context) {

    // Internal storage file, fully offline
    private val file: File = File(context.filesDir, "attendance_data.json")

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    @Synchronized
    fun read(): AppData {
        if (!file.exists()) return AppData()
        val text = file.readText()
        if (text.isBlank()) return AppData()
        return json.decodeFromString(AppData.serializer(), text)
    }

    @Synchronized
    fun write(data: AppData) {
        val text = json.encodeToString(data)
        file.writeText(text)
    }
}