package com.example.data.local

import android.content.Context
import com.example.data.model.MateriData
import com.example.data.model.MateriModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MateriRepository(private val context: Context) {
    @Volatile
    private var cachedMateri: MateriData? = null

    suspend fun getMateri(): MateriData = withContext(Dispatchers.IO) {
        cachedMateri?.let { return@withContext it }

        val jsonText = context.assets.open("materi.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)

        val modulesArray = root.optJSONArray("modules") ?: JSONArray()
        val modules = buildList {
            for (i in 0 until modulesArray.length()) {
                val obj = modulesArray.optJSONObject(i) ?: continue
                add(
                    MateriModule(
                        id = obj.optInt("id"),
                        t = obj.optString("t"),
                        r = obj.optString("r", "a"),
                        pdf = obj.optString("pdf"),
                        b = obj.optString("b")
                    )
                )
            }
        }

        val checklistObj = root.optJSONObject("checklist") ?: JSONObject()
        val sList = jsonArrayToStrings(checklistObj.optJSONArray("s"))
        val cList = jsonArrayToStrings(checklistObj.optJSONArray("c"))

        MateriData(
            modules = modules,
            checklistS = sList,
            checklistC = cList
        ).also { cachedMateri = it }
    }

    private fun jsonArrayToStrings(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val value = array.optString(i)
                if (value.isNotBlank()) add(value)
            }
        }
    }
}
