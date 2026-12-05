package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DashPenilaian
import com.example.data.model.DashRow
import com.example.data.model.MateriData
import com.example.ui.components.GradientHeader
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.todayDateString
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Warna nilai: Hijau >= 85 (batas lulus), Kuning 70–84, Merah < 70
private const val GOOD = 85
private const val MID = 70

private enum class DashSection(val label: String) {
    PRE("Pre-test"),
    MATERI("Materi"),
    POST("Post-test"),
    NILAI("Penilaian Harian")
}

private val BULAN = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)
private val HARI = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

private fun scoreColors(s: Int?): Pair<Color, Color> = when {
    s == null -> SurfaceMuted to TextSecondary
    s >= GOOD -> StatusGreenSoft to StatusGreen
    s >= MID -> StatusAmberSoft to StatusAmber
    else -> StatusRedSoft to StatusRed
}

private fun avgOf(list: List<Int>): Int? =
    if (list.isEmpty()) null else Math.round(list.sum().toDouble() / list.size).toInt()

private fun fmtDate(d: String): String {
    if (d.length < 10) return d
    val y = d.substring(0, 4)
    val m = d.substring(5, 7).toIntOrNull() ?: return d
    val day = d.substring(8, 10).toIntOrNull() ?: return d
    if (m !in 1..12) return d
    val time = if (d.length > 11) " " + d.substring(11) else ""
    return "$day ${BULAN[m - 1].take(3)} $y$time"
}

private fun subtitleOf(r: DashRow, extra: String? = null): String =
    "${r.jab} · ${r.nik}" + if (extra.isNullOrBlank()) "" else " · $extra"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    rows: List<DashRow>?,
    materi: MateriData?,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var section by remember { mutableStateOf(DashSection.PRE) }
    var selectedNik by remember { mutableStateOf<String?>(null) }
    var viewYear by remember { mutableIntStateOf(0) }
    var viewMonth by remember { mutableIntStateOf(1) }
    var selectedDay by remember { mutableStateOf<String?>(null) }
    var filterDate by remember { mutableStateOf(todayDateString()) }
    var expanded by remember { mutableStateOf(setOf<String>()) }
    var showDatePicker by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedNik != null) {
        selectedNik = null
        selectedDay = null
    }

    if (showDatePicker) {
        val initialMillis = remember(filterDate) {
            runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(filterDate)?.time
            }.getOrNull()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        filterDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }.format(Date(millis))
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    val all = rows.orEmpty()
    val selectedRow = selectedNik?.let { n -> all.firstOrNull { it.nik == n } }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBackground)
    ) {
        item {
            GradientHeader(
                modifier = Modifier.clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dashboard Admin",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (rows == null) "Memuat data karyawan…" else "${all.size} karyawan · Radio Dalam",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = Color.White)
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                items(DashSection.entries.toList()) { s ->
                    FilterChip(
                        selected = section == s,
                        onClick = {
                            section = s
                            selectedNik = null
                            selectedDay = null
                        },
                        label = { Text(s.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Legend()
        }

        when {
            rows == null && errorMessage != null -> item { ErrorCard(errorMessage, onRefresh) }
            rows == null -> item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                ) { CircularProgressIndicator(color = BrandBlue) }
            }
            else -> {
                if (errorMessage != null) item { ErrorCard(errorMessage, onRefresh) }
                when (section) {
                    DashSection.PRE -> preContent(all)
                    DashSection.MATERI -> materiContent(all, materi, expanded) { nik ->
                        expanded = if (nik in expanded) expanded - nik else expanded + nik
                    }
                    DashSection.POST -> postContent(all)
                    DashSection.NILAI -> if (selectedRow != null) {
                        calendarContent(
                            r = selectedRow,
                            materi = materi,
                            year = viewYear,
                            month = viewMonth,
                            selectedDay = selectedDay,
                            onBack = { selectedNik = null; selectedDay = null },
                            onShiftMonth = { delta ->
                                var m = viewMonth + delta
                                var y = viewYear
                                if (m < 1) { m = 12; y-- }
                                if (m > 12) { m = 1; y++ }
                                viewMonth = m
                                viewYear = y
                                selectedDay = null
                            },
                            onSelectDay = { selectedDay = it }
                        )
                    } else {
                        nilaiListContent(
                            all = all,
                            date = filterDate,
                            onPickDate = { showDatePicker = true },
                            onOpen = { r ->
                                val sameMonth = r.pen.any { it.date.take(7) == filterDate.take(7) }
                                val ym = if (sameMonth || r.pen.isEmpty()) filterDate.take(7) else r.pen.last().date.take(7)
                                viewYear = ym.take(4).toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
                                viewMonth = ym.drop(5).toIntOrNull() ?: 1
                                selectedDay = if (r.pen.any { it.date == filterDate }) filterDate else null
                                selectedNik = r.nik
                            }
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------- Bagian-bagian isi ------------------------- */

private fun LazyListScope.preContent(all: List<DashRow>) {
    val done = all.filter { it.pre != null }.sortedByDescending { it.pre }
    val notYet = all.filter { it.pre == null }
    item { SummaryCard("Sudah", done.size, all.size, done.mapNotNull { it.pre }) }
    item {
        GroupCard("Sudah pre-test", done.size, StatusGreen) {
            done.forEachIndexed { i, r ->
                PersonRow(r.nama, subtitleOf(r, fmtDate(r.preAt)), divider = i > 0) { ScoreBadge(r.pre) }
            }
        }
    }
    item {
        GroupCard("Belum pre-test", notYet.size, StatusRed) {
            notYet.forEachIndexed { i, r ->
                PersonRow(r.nama, subtitleOf(r), divider = i > 0) { TextBadge("Belum") }
            }
        }
    }
}

private fun LazyListScope.materiContent(
    all: List<DashRow>,
    materi: MateriData?,
    expanded: Set<String>,
    onToggle: (String) -> Unit
) {
    fun ratio(r: DashRow) = if (r.req.isEmpty()) 0f else r.done.size.toFloat() / r.req.size
    val full = all.filter { r -> r.req.isNotEmpty() && ratio(r) >= 1f }
    val part = all.filter { r -> r.done.isNotEmpty() && ratio(r) < 1f }.sortedByDescending { ratio(it) }
    val zero = all.filter { r -> r.done.isEmpty() && !(r.req.isNotEmpty() && ratio(r) >= 1f) }

    item {
        DashCard {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("${full.size}", "Selesai semua", StatusGreenSoft, StatusGreen, Modifier.weight(1f))
                StatTile("${part.size}", "Sebagian", StatusAmberSoft, StatusAmber, Modifier.weight(1f))
                StatTile("${zero.size}", "Belum mulai", StatusRedSoft, StatusRed, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Ketuk nama untuk melihat materi mana yang sudah ✓ dan belum ✗.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }

    val groups = listOf(
        Triple("Selesai semua materi", full, StatusGreen),
        Triple("Sebagian", part, StatusAmber),
        Triple("Belum mulai", zero, StatusRed)
    )
    groups.forEach { (title, list, color) ->
        item {
            GroupCard(title, list.size, color) {
                list.forEachIndexed { i, r ->
                    val p = ratio(r)
                    val open = r.nik in expanded
                    PersonRow(
                        r.nama,
                        subtitleOf(r, if (open) "▲ tutup" else "▼ lihat detail"),
                        divider = i > 0,
                        onClick = { onToggle(r.nik) }
                    ) {
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(84.dp)) {
                            Text(
                                "${r.done.size}/${r.req.size}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            ProgressBar(
                                p,
                                when {
                                    p >= 1f -> StatusGreen
                                    p >= 0.5f -> StatusAmber
                                    else -> StatusRed
                                }
                            )
                        }
                    }
                    if (open) {
                        Surface(
                            color = SurfaceMuted,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                if (r.pre == null) {
                                    Text(
                                        "Belum pre-test, materi belum terbuka.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                r.req.forEach { id ->
                                    val d = id in r.done
                                    val title = materi?.modules?.firstOrNull { it.id == id }?.t ?: "Modul $id"
                                    Text(
                                        (if (d) "✓ " else "✗ ") + title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (d) StatusGreen else StatusRed,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.postContent(all: List<DashRow>) {
    val done = all.filter { it.post != null }.sortedByDescending { it.post }
    val notYet = all.filter { it.post == null }
    item {
        SummaryCard(
            "Sudah", done.size, all.size, done.mapNotNull { it.post },
            footer = "Lulus: ${all.count { it.pass }} orang · batas lulus $GOOD"
        )
    }
    item {
        GroupCard("Sudah post-test", done.size, StatusGreen) {
            done.forEachIndexed { i, r ->
                val delta = if (r.pre != null && r.post != null) r.post - r.pre else null
                PersonRow(
                    r.nama,
                    subtitleOf(r, (if (r.pass) "Lulus" else "Belum lulus") + " · ${r.att}x percobaan · " + fmtDate(r.postAt)),
                    divider = i > 0
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        ScoreBadge(r.post)
                        Text(
                            "Pre ${r.pre ?: "–"}" + (delta?.let { " (${if (it >= 0) "+" else ""}$it)" } ?: ""),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
    item {
        GroupCard("Belum post-test", notYet.size, StatusRed) {
            notYet.forEachIndexed { i, r ->
                val why = if (r.pre == null) "Belum pre-test" else "Materi ${r.done.size}/${r.req.size}"
                PersonRow(r.nama, subtitleOf(r, why), divider = i > 0) { TextBadge("Belum") }
            }
        }
    }
}

private fun LazyListScope.nilaiListContent(
    all: List<DashRow>,
    date: String,
    onPickDate: () -> Unit,
    onOpen: (DashRow) -> Unit
) {
    val onDate: (DashRow) -> DashPenilaian? = { r -> r.pen.firstOrNull { it.date == date } }
    val sorted = all.sortedByDescending { it.avgPen ?: -1 }
    val todayScores = all.mapNotNull { onDate(it)?.score }

    item {
        DashCard {
            Surface(
                color = BrandBlueSoft,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickDate)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BrandBlue)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Tanggal dilihat", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(fmtDate(date), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = BrandNavy)
                    }
                    Text("Ganti", color = BrandBlue, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))
            ScoreTiles("Dinilai", todayScores.size, all.size, todayScores)
            Spacer(Modifier.height(8.dp))
            Text(
                "Ketuk nama karyawan untuk membuka kalender penilaian hariannya.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
    item {
        DashCard {
            Row(Modifier.fillMaxWidth()) {
                Text("Karyawan · rata-rata semua hari", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(1f))
                Text("Tgl ${fmtDate(date)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            sorted.forEachIndexed { i, r ->
                val avg = r.avgPen
                val p = onDate(r)
                PersonRow(
                    r.nama,
                    subtitleOf(r, if (avg == null) "Belum pernah dinilai" else "Rata-rata $avg% · ${r.pen.size}x dinilai"),
                    divider = true,
                    onClick = { onOpen(r) }
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        if (p != null) ScoreBadge(p.score, "%") else TextBadge("–")
                        Text("Kalender ›", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.calendarContent(
    r: DashRow,
    materi: MateriData?,
    year: Int,
    month: Int,
    selectedDay: String?,
    onBack: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSelectDay: (String) -> Unit
) {
    val byDate = r.pen.associateBy { it.date }
    val ym = "%04d-%02d".format(Locale.US, year, month)
    val inMonth = r.pen.filter { it.date.take(7) == ym }
    val today = todayDateString()

    val cal = Calendar.getInstance().apply {
        clear()
        set(year, month - 1, 1)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val offset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Senin = 0
    val cells: List<Int?> = buildList {
        repeat(offset) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }

    item {
        TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 8.dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Kembali ke daftar")
        }
    }
    item {
        DashCard {
            PersonRow(r.nama, subtitleOf(r), divider = false) {
                Column(horizontalAlignment = Alignment.End) {
                    ScoreBadge(r.avgPen, "%")
                    Text("rata-rata · ${r.pen.size}x", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { onShiftMonth(-1) }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Bulan sebelumnya") }
                Text(
                    "${BULAN[month - 1]} $year",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onShiftMonth(1) }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Bulan berikutnya") }
            }
            Row(Modifier.fillMaxWidth()) {
                HARI.forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            cells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            val key = "$ym-%02d".format(Locale.US, day)
                            val p = byDate[key]
                            val (bg, fg) = if (p != null) scoreColors(p.score) else SurfaceMuted to TextSecondary
                            val shape = RoundedCornerShape(8.dp)
                            var mod = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(shape)
                                .background(bg)
                            if (key == selectedDay) mod = mod.border(2.dp, BrandBlue, shape)
                            else if (key == today) mod = mod.border(1.dp, BrandBlue.copy(alpha = 0.5f), shape)
                            if (p != null) mod = mod.clickable { onSelectDay(key) }
                            Box(contentAlignment = Alignment.Center, modifier = mod) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$day", style = MaterialTheme.typography.labelSmall, color = fg)
                                    if (p != null) {
                                        Text("${p.score}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = fg)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Bulan ini: ${inMonth.size}x dinilai" +
                    (avgOf(inMonth.map { it.score })?.let { " · rata-rata $it%" } ?: "") +
                    ". Ketuk tanggal berwarna untuk detail.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }

    val sel = selectedDay?.let { byDate[it] }
    if (sel != null) {
        item {
            DashCard {
                PersonRow(fmtDate(sel.date), "Penilai: ${sel.by.ifBlank { "-" }}", divider = false) { ScoreBadge(sel.score, "%") }
                val checklist = materi?.checklistForTrack(r.track).orEmpty()
                val count = maxOf(checklist.size, (sel.detail.keys.maxOrNull() ?: -1) + 1)
                for (i in 0 until count) {
                    val (label, color) = when (sel.detail[i]) {
                        "y" -> "Ya" to StatusGreen
                        "n" -> "Tidak" to StatusRed
                        "na" -> "N/A" to TextSecondary
                        else -> "–" to TextSecondary
                    }
                    HorizontalDivider(color = BorderSubtle)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(
                            "${i + 1}. " + (checklist.getOrNull(i) ?: "Langkah ${i + 1}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
                    }
                }
                if (sel.note.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Catatan:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(sel.note, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }
        }
    }

    if (inMonth.isNotEmpty()) {
        item {
            GroupCard("Riwayat ${BULAN[month - 1]} $year", inMonth.size, BrandNavy) {
                inMonth.forEachIndexed { i, p ->
                    PersonRow(fmtDate(p.date), "Penilai: ${p.by.ifBlank { "-" }}", divider = i > 0, onClick = { onSelectDay(p.date) }) {
                        ScoreBadge(p.score, "%")
                    }
                }
            }
        }
    }
}

/* ------------------------- Komponen kecil ------------------------- */

@Composable
private fun Legend() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text("Warna:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Pill("≥$GOOD Bagus", StatusGreenSoft, StatusGreen)
        Pill("$MID–${GOOD - 1} Sedang", StatusAmberSoft, StatusAmber)
        Pill("<$MID Kurang", StatusRedSoft, StatusRed)
    }
}

@Composable
private fun Pill(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun DashCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun GroupCard(title: String, count: Int, color: Color, content: @Composable ColumnScope.() -> Unit) {
    DashCard {
        Text("$title ($count)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        if (count == 0) {
            Text("–", color = TextSecondary, modifier = Modifier.padding(top = 6.dp))
        } else {
            content()
        }
    }
}

@Composable
private fun PersonRow(
    title: String,
    subtitle: String,
    divider: Boolean,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    if (divider) HorizontalDivider(color = BorderSubtle)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.width(8.dp))
        trailing()
    }
}

@Composable
private fun ScoreBadge(score: Int?, suffix: String = "") {
    val (bg, fg) = scoreColors(score)
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            if (score == null) "–" else "$score$suffix",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = fg,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = 44.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun TextBadge(text: String) {
    Surface(color = SurfaceMuted, shape = RoundedCornerShape(8.dp)) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ProgressBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceMuted)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(6.dp)
                .background(color)
        )
    }
}

@Composable
private fun StatTile(value: String, label: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScoreTiles(doneLabel: String, done: Int, total: Int, scores: List<Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        StatTile("$done/$total", doneLabel, SurfaceMuted, TextPrimary, Modifier.weight(1f))
        StatTile(avgOf(scores)?.toString() ?: "–", "Rata-rata", SurfaceMuted, TextPrimary, Modifier.weight(1f))
        StatTile("${scores.count { it >= GOOD }}", "Bagus", StatusGreenSoft, StatusGreen, Modifier.weight(1f))
        StatTile("${scores.count { it in MID until GOOD }}", "Sedang", StatusAmberSoft, StatusAmber, Modifier.weight(1f))
        StatTile("${scores.count { it < MID }}", "Kurang", StatusRedSoft, StatusRed, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryCard(doneLabel: String, done: Int, total: Int, scores: List<Int>, footer: String? = null) {
    DashCard {
        ScoreTiles(doneLabel, done, total, scores)
        if (footer != null) {
            Spacer(Modifier.height(8.dp))
            Text(footer, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    DashCard {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = StatusRed)
        TextButton(onClick = onRetry) { Text("Coba lagi") }
    }
}
