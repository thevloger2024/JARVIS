package com.example.data.catalog

import android.content.Context
import com.example.data.model.LanguagePackCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class LanguagePackRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadCatalog(): LanguagePackCatalog = withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open("language-packs.json").bufferedReader().use { reader ->
                json.decodeFromString<LanguagePackCatalog>(reader.readText())
            }
        }.getOrElse { LanguagePackCatalog() }
    }
}
