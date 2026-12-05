package com.example.data.remote

import com.example.data.model.DashPenilaian
import com.example.data.model.DashRow
import com.example.data.model.HomeData
import com.example.data.model.PdfConfig
import com.example.data.model.TestOption
import com.example.data.model.TestQuestion
import com.example.data.model.TestResult
import com.example.data.model.TestReviewItem
import com.example.data.model.TotalRow
import com.example.data.model.TotalsData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class SessionExpiredException(message: String) : Exception(message)
class ApiException(message: String) : Exception(message)

class ByteMindApiClient {
    companion object {
        private const val API_URL =
            "https://script.google.com/macros/s/AKfycbzicQCDODGDcu-zznWLlNONPOrPMzur726lVToKmM-4hvQI_0zjo8JrMS_D-73Q-L1DPg/exec"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private suspend fun callRaw(fn: String, args: List<Any?>): Any? = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("fn", fn)
            put("args", JSONArray().apply {
                args.forEach { arg ->
                    when (arg) {
                        null -> put(JSONObject.NULL)
                        is Map<*, *> -> {
                            val obj = JSONObject()
                            arg.forEach { (k, v) ->
                                obj.put(k.toString(), v ?: JSONObject.NULL)
                            }
                            put(obj)
                        }
                        else -> put(arg)
                    }
                }
            })
        }

        val request = Request.Builder()
            .url(API_URL)
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        val responseText = try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw ApiException("Gagal terhubung ke server (HTTP ${response.code}).")
                }
                bodyStr
            }
        } catch (e: IOException) {
            throw ApiException("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
        }

        if (responseText.isBlank()) {
            throw ApiException("Server mengembalikan respons kosong.")
        }

        val trimmed = responseText.trimStart()
        if (trimmed.startsWith("<")) {
            if (responseText.contains("doPost", ignoreCase = true)) {
                throw ApiException("Server Apps Script belum memiliki fungsi doPost(e) atau versi terbarunya belum di-deploy.")
            }
            throw ApiException("Server mengembalikan halaman HTML (bukan JSON). Periksa deployment Apps Script Anda.")
        }

        val json = try {
            JSONObject(responseText)
        } catch (e: Exception) {
            throw ApiException("Format respons server tidak valid.")
        }

        val ok = json.optBoolean("ok", false)
        if (!ok) {
            val errorMsg = json.optString("error").ifBlank { "Terjadi kesalahan pada server." }
            if (errorMsg.contains("SESI", ignoreCase = true)) {
                throw SessionExpiredException(errorMsg)
            }
            throw ApiException(errorMsg)
        }

        if (json.isNull("data")) null else json.opt("data")
    }

    suspend fun login(nik: String, pin: String): String {
        val data = callRaw("login", listOf(nik.trim(), pin.trim())) as? JSONObject
            ?: throw ApiException("Data login tidak ditemukan.")
        val token = data.optString("token")
        if (token.isBlank()) {
            throw ApiException("Token sesi tidak diterima dari server.")
        }
        return token
    }

    suspend fun changePin(token: String, pin: String) {
        callRaw("changePin", listOf(token, pin.trim()))
    }

    suspend fun resetPin(token: String, nik: String): String? {
        val data = callRaw("resetPin", listOf(token, nik.trim()))
        return when (data) {
            is String -> data.takeIf { it.isNotBlank() }
            is JSONObject -> data.optString("pin").takeIf { it.isNotBlank() }
                ?: data.optString("message").takeIf { it.isNotBlank() }
            else -> null
        }
    }

    suspend fun getHome(token: String): HomeData {
        val obj = callRaw("getHome", listOf(token)) as? JSONObject
            ?: throw ApiException("Data beranda tidak tersedia.")
        return HomeData(
            nik = obj.optString("nik"),
            nama = obj.optString("nama"),
            jab = obj.optString("jab"),
            track = obj.optString("track"),
            must = obj.optBoolean("must", false),
            isSV = obj.optBoolean("isSV", false),
            isAdmin = obj.optBoolean("isAdmin", false),
            pre = parseNullableInt(obj.opt("pre")),
            done = parseIntList(obj.optJSONArray("done")),
            post = parseNullableInt(obj.opt("post")),
            pass = obj.optBoolean("pass", false),
            att = obj.optInt("att", 0),
            avg = parseNullableDouble(obj.opt("avg")),
            cnt = obj.optInt("cnt", 0)
        )
    }

    suspend fun toggleModule(token: String, id: Int, on: Boolean): List<Int> {
        val data = callRaw("toggleModule", listOf(token, id, on))
        return when (data) {
            is JSONArray -> parseIntList(data)
            is JSONObject -> parseIntList(data.optJSONArray("done"))
            else -> emptyList()
        }
    }

    suspend fun getTest(token: String, kind: String): List<TestQuestion> {
        val array = callRaw("getTest", listOf(token, kind)) as? JSONArray
            ?: throw ApiException("Daftar soal tidak tersedia.")
        return buildList {
            for (idx in 0 until array.length()) {
                val qObj = array.optJSONObject(idx) ?: continue
                val idRaw = qObj.opt("id")
                val idStr = if (idRaw == null || idRaw == JSONObject.NULL) (idx + 1).toString() else idRaw.toString()
                val optionsArr = qObj.optJSONArray("o") ?: JSONArray()
                val options = buildList {
                    for (j in 0 until optionsArr.length()) {
                        val optObj = optionsArr.optJSONObject(j) ?: continue
                        add(
                            TestOption(
                                i = optObj.optInt("i", j),
                                t = optObj.optString("t")
                            )
                        )
                    }
                }
                add(
                    TestQuestion(
                        id = idStr,
                        q = qObj.optString("q"),
                        o = options
                    )
                )
            }
        }
    }

    suspend fun submitTest(token: String, kind: String, answers: Map<String, Int>): TestResult {
        val obj = callRaw("submitTest", listOf(token, kind, answers)) as? JSONObject
            ?: throw ApiException("Hasil tes tidak diterima dari server.")
        val reviewArr = obj.optJSONArray("review") ?: JSONArray()
        val review = buildList {
            for (idx in 0 until reviewArr.length()) {
                val item = reviewArr.optJSONObject(idx) ?: continue
                add(
                    TestReviewItem(
                        q = item.optString("q"),
                        benar = item.optString("benar"),
                        jawab = item.optString("jawab")
                    )
                )
            }
        }
        return TestResult(
            score = parseNullableInt(obj.opt("score")) ?: 0,
            right = obj.optInt("right", 0),
            total = obj.optInt("total", review.size),
            pass = obj.optBoolean("pass", false),
            review = review
        )
    }

    suspend fun totals(token: String, date: String): TotalsData {
        val obj = callRaw("totals", listOf(token, date)) as? JSONObject
            ?: throw ApiException("Data total tidak tersedia.")
        val rowsArr = obj.optJSONArray("rows") ?: JSONArray()
        val rows = buildList {
            for (idx in 0 until rowsArr.length()) {
                val r = rowsArr.optJSONObject(idx) ?: continue
                add(
                    TotalRow(
                        nik = r.optString("nik"),
                        nama = r.optString("nama"),
                        jab = r.optString("jab"),
                        track = r.optString("track"),
                        pre = parseNullableInt(r.opt("pre")),
                        mods = r.optInt("mods", 0),
                        req = r.optInt("req", 0),
                        post = parseNullableInt(r.opt("post")),
                        pass = r.optBoolean("pass", false),
                        att = r.optInt("att", 0),
                        assessed = r.optBoolean("assessed", false),
                        score = parseNullableDouble(r.opt("score")),
                        by = r.optString("by").takeIf { it.isNotBlank() && it != "null" },
                        byNik = r.optString("byNik").takeIf { it.isNotBlank() && it != "null" },
                        avg = parseNullableDouble(r.opt("avg")),
                        cnt = r.optInt("cnt", 0)
                    )
                )
            }
        }
        return TotalsData(
            date = obj.optString("date", date),
            rows = rows
        )
    }

    suspend fun saveAssessment(
        token: String,
        nik: String,
        date: String,
        answers: Map<String, String>,
        catatan: String
    ): Double {
        val data = callRaw("saveAssessment", listOf(token, nik, date, answers, catatan.trim()))
        return parseNullableDouble(data)
            ?: (data as? JSONObject)?.let { parseNullableDouble(it.opt("score")) ?: parseNullableDouble(it.opt("skor")) }
            ?: 0.0
    }

    suspend fun photo(token: String, nik: String): String? {
        val data = callRaw("photo", listOf(token, nik))
        return when (data) {
            is String -> data.takeIf { it.isNotBlank() && it != "null" }
            is JSONObject -> data.optString("url").takeIf { it.isNotBlank() }
                ?: data.optString("data").takeIf { it.isNotBlank() }
            else -> null
        }
    }

    suspend fun getConfig(token: String): PdfConfig {
        val data = callRaw("getConfig", listOf(token)) as? JSONObject ?: return PdfConfig()
        return PdfConfig(
            inspire = data.optString("inspire").takeIf { it.isNotBlank() && it != "null" },
            wonder = data.optString("wonder").takeIf { it.isNotBlank() && it != "null" },
            kasir = data.optString("kasir").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    suspend fun dashboard(token: String): List<DashRow> {
        val arr = callRaw("dashboard", listOf(token)) as? JSONArray
            ?: throw ApiException("Data dashboard tidak tersedia. Pastikan Apps Script versi terbaru sudah di-deploy.")
        return buildList {
            for (idx in 0 until arr.length()) {
                val r = arr.optJSONObject(idx) ?: continue
                val penArr = r.optJSONArray("pen") ?: JSONArray()
                val pen = buildList {
                    for (j in 0 until penArr.length()) {
                        val p = penArr.optJSONObject(j) ?: continue
                        val detail = mutableMapOf<Int, String>()
                        runCatching {
                            val d = JSONObject(p.optString("det").ifBlank { "{}" })
                            val keys = d.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                val i = k.toIntOrNull() ?: continue
                                detail[i] = d.optString(k)
                            }
                        }
                        add(
                            DashPenilaian(
                                date = p.optString("d"),
                                score = parseNullableInt(p.opt("s")) ?: 0,
                                by = p.optString("by"),
                                detail = detail,
                                note = p.optString("note")
                            )
                        )
                    }
                }
                add(
                    DashRow(
                        nik = r.optString("nik"),
                        nama = r.optString("nama"),
                        jab = r.optString("jab"),
                        track = r.optString("track"),
                        pre = parseNullableInt(r.opt("pre")),
                        preAt = r.optString("preAt"),
                        done = parseIntList(r.optJSONArray("done")),
                        req = parseIntList(r.optJSONArray("req")),
                        post = parseNullableInt(r.opt("post")),
                        postAt = r.optString("postAt"),
                        att = r.optInt("att", 0),
                        pass = r.optBoolean("pass", false),
                        pen = pen
                    )
                )
            }
        }
    }

    private fun parseNullableInt(raw: Any?): Int? {
        if (raw == null || raw == JSONObject.NULL) return null
        return when (raw) {
            is Number -> raw.toInt().takeIf { it >= 0 }
            is Boolean -> if (raw) 100 else null
            is String -> raw.trim().takeIf { it.isNotEmpty() && it != "null" && it != "-" }
                ?.toDoubleOrNull()?.toInt()?.takeIf { it >= 0 }
            else -> null
        }
    }

    private fun parseNullableDouble(raw: Any?): Double? {
        if (raw == null || raw == JSONObject.NULL) return null
        return when (raw) {
            is Number -> raw.toDouble().takeIf { !it.isNaN() && it >= 0.0 }
            is String -> raw.trim().takeIf { it.isNotEmpty() && it != "null" && it != "-" }
                ?.toDoubleOrNull()?.takeIf { !it.isNaN() && it >= 0.0 }
            else -> null
        }
    }

    private fun parseIntList(array: JSONArray?): List<Int> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val raw = array.opt(i)
                val value = when (raw) {
                    is Number -> raw.toInt()
                    is String -> raw.trim().toIntOrNull()
                    else -> null
                }
                if (value != null) add(value)
            }
        }
    }
}
