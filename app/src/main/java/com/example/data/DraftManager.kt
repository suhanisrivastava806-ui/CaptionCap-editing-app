package com.example.data

import android.content.Context
import com.example.model.LocalDraft
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DraftManager {
    private const val FILE_NAME = "local_drafts.json"

    fun loadDrafts(context: Context): List<LocalDraft> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        return try {
            val raw = file.readText()
            val arr = JSONArray(raw)
            val list = mutableListOf<LocalDraft>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    LocalDraft(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        durationMs = obj.optLong("durationMs", 9800L),
                        cueCount = obj.optInt("cueCount", 0),
                        styleId = obj.optString("styleId", "style_featured_7"),
                        effectId = obj.optString("effectId", "fx_none"),
                        videoUriString = obj.optString("videoUriString", "").ifBlank { null },
                        vfxMode = obj.optString("vfxMode", "").ifBlank { null },
                        updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis()),
                        isTrashed = obj.optBoolean("isTrashed", false)
                    )
                )
            }
            list.sortedByDescending { it.updatedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveDrafts(context: Context, drafts: List<LocalDraft>) {
        try {
            val arr = JSONArray()
            drafts.forEach { d ->
                arr.put(
                    JSONObject().apply {
                        put("id", d.id)
                        put("title", d.title)
                        put("durationMs", d.durationMs)
                        put("cueCount", d.cueCount)
                        put("styleId", d.styleId)
                        put("effectId", d.effectId)
                        put("videoUriString", d.videoUriString ?: "")
                        put("vfxMode", d.vfxMode ?: "")
                        put("updatedAtMs", d.updatedAtMs)
                        put("isTrashed", d.isTrashed)
                    }
                )
            }
            File(context.filesDir, FILE_NAME).writeText(arr.toString())
        } catch (_: Exception) {
        }
    }
}
