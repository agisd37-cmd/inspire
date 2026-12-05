package com.example.data.model

data class HomeData(
    val nik: String,
    val nama: String,
    val jab: String,
    val track: String,
    val must: Boolean,
    val isSV: Boolean,
    val isAdmin: Boolean,
    val pre: Int?,
    val done: List<Int>,
    val post: Int?,
    val pass: Boolean,
    val att: Int,
    val avg: Double?,
    val cnt: Int
) {
    val trackCode: String
        get() = normalizeTrack(track)

    val isAdvisorOrSv: Boolean
        get() = trackCode == "s"

    val isCashier: Boolean
        get() = trackCode == "c"

    val preDone: Boolean
        get() = pre != null
}

fun normalizeTrack(track: String): String {
    val t = track.trim().lowercase()
    return when {
        t == "c" || t.contains("cashier") || t.contains("kasir") -> "c"
        else -> "s"
    }
}

fun trackDisplayName(track: String): String {
    return when (normalizeTrack(track)) {
        "c" -> "Cashier"
        else -> "Advisor / Supervisor"
    }
}

data class MateriModule(
    val id: Int,
    val t: String,
    val r: String,
    val pdf: String,
    val b: String
)

data class MateriData(
    val modules: List<MateriModule>,
    val checklistS: List<String>,
    val checklistC: List<String>
) {
    fun modulesForTrack(track: String): List<MateriModule> {
        val code = normalizeTrack(track)
        return modules.filter { it.r == "a" || it.r == code }
    }

    fun checklistForTrack(track: String): List<String> {
        return if (normalizeTrack(track) == "c") checklistC else checklistS
    }
}

data class TestOption(
    val i: Int,
    val t: String
)

data class TestQuestion(
    val id: String,
    val q: String,
    val o: List<TestOption>
)

data class TestReviewItem(
    val q: String,
    val benar: String,
    val jawab: String
) {
    val isCorrect: Boolean
        get() = jawab.trim().equals(benar.trim(), ignoreCase = true)
}

data class TestResult(
    val score: Int,
    val right: Int,
    val total: Int,
    val pass: Boolean,
    val review: List<TestReviewItem>
)

data class TotalRow(
    val nik: String,
    val nama: String,
    val jab: String,
    val track: String,
    val pre: Int?,
    val mods: Int,
    val req: Int,
    val post: Int?,
    val pass: Boolean,
    val att: Int,
    val assessed: Boolean,
    val score: Double?,
    val by: String?,
    val byNik: String?,
    val avg: Double?,
    val cnt: Int
)

data class TotalsData(
    val date: String,
    val rows: List<TotalRow>
)

data class PdfConfig(
    val inspire: String? = null,
    val wonder: String? = null,
    val kasir: String? = null
) {
    fun linkForKey(key: String): String? {
        return when (key.lowercase()) {
            "inspire" -> inspire?.takeIf { it.isNotBlank() }
            "wonder" -> wonder?.takeIf { it.isNotBlank() }
            "kasir" -> kasir?.takeIf { it.isNotBlank() }
            else -> null
        }
    }
}

/* ---------- Dashboard Admin ---------- */
data class DashPenilaian(
    val date: String,          // yyyy-MM-dd
    val score: Int,
    val by: String,
    val detail: Map<Int, String>, // index checklist -> "y" / "n" / "na"
    val note: String
)

data class DashRow(
    val nik: String,
    val nama: String,
    val jab: String,
    val track: String,
    val pre: Int?,
    val preAt: String,
    val done: List<Int>,
    val req: List<Int>,
    val post: Int?,
    val postAt: String,
    val att: Int,
    val pass: Boolean,
    val pen: List<DashPenilaian>
) {
    val avgPen: Int?
        get() = if (pen.isEmpty()) null else Math.round(pen.sumOf { it.score }.toDouble() / pen.size).toInt()
}
