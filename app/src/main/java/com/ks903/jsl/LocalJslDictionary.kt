package com.ks903.jsl

import android.content.Context
import org.json.JSONObject

data class JslDictionaryEntry(
    val phrase: String,
    val gloss: String,
    val videoAsset: String,
    val source: String,
    val license: String
)

/** Loads only bundled, local dictionary data. No network access is used. */
class LocalJslDictionary(context: Context) {
    private val entries: List<JslDictionaryEntry> = run {
        val json = context.assets.open("dictionary/jsl_dictionary.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)
        val array = root.getJSONArray("entries")
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val video = item.optString("video_asset")
                if (!video.startsWith("signs/") || video.contains("..")) continue
                add(
                    JslDictionaryEntry(
                        phrase = item.getString("phrase").trim(),
                        gloss = item.optString("gloss", ""),
                        videoAsset = video,
                        source = item.optString("source", ""),
                        license = item.optString("license", "")
                    )
                )
            }
        }
    }

    fun findExact(phrase: String): JslDictionaryEntry? {
        val key = phrase.trim()
        if (key.isEmpty()) return null
        return entries.firstOrNull { it.phrase == key }
    }
}
