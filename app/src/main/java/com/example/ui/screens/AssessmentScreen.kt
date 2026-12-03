package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MateriData
import com.example.data.model.TotalRow
import com.example.data.model.trackDisplayName
import com.example.ui.components.GradientHeader
import com.example.ui.components.SpringBounceCard
import com.example.ui.components.SpringButton
import com.example.ui.components.SpringOutlinedButton
import com.example.ui.components.StaggeredItem
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DailyAssessmentScreen(
    row: TotalRow,
    date: String,
    photoDataUri: String?,
    materi: MateriData?,
    isSaving: Boolean,
    isResettingPin: Boolean,
    onSave: (Map<String, String>, String) -> Unit,
    onResetPin: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val checklistItems = remember(row.track, materi) {
        materi?.checklistForTrack(row.track).orEmpty()
    }
    val answers = remember(row.nik, date) { mutableStateMapOf<String, String>() }
    var catatan by remember(row.nik, date) { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }

    val yesCount = answers.values.count { it == "y" }
    val noCount = answers.values.count { it == "n" }
    val applicable = yesCount + noCount
    val previewScore = if (applicable > 0) ((yesCount * 100.0) / applicable).toInt() else null
    val allAnswered = checklistItems.isNotEmpty() && answers.size >= checklistItems.size

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset PIN Karyawan") },
            text = {
                Text("Yakin ingin mereset PIN untuk ${row.nama} (NIK ${row.nik})? Karyawan akan diminta membuat PIN baru saat masuk berikutnya.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetPin()
                    }
                ) {
                    Text("Reset PIN", color = StatusRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        GradientHeader(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("assessment_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Penilaian Harian",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = date,
                        backgroundColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    UserAvatar(
                        nama = row.nama,
                        photoDataUri = photoDataUri,
                        size = 48.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = row.nama,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "NIK ${row.nik} • ${row.jab} • ${trackDisplayName(row.track)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (previewScore != null) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "$previewScore%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (previewScore >= 80) StatusGreen else BrandNavy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Checklist Standar (${answers.size}/${checklistItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    TextButton(
                        onClick = {
                            checklistItems.indices.forEach { idx ->
                                answers[idx.toString()] = "y"
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Semua Ya")
                    }
                }
            }

            itemsIndexed(checklistItems) { idx, itemText ->
                val key = idx.toString()
                val selected = answers[key]
                StaggeredItem(index = idx) {
                    SpringBounceCard(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${idx + 1}. $itemText",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ChecklistChoiceChip(
                                    label = "Ya",
                                    selected = selected == "y",
                                    selectedBg = StatusGreenSoft,
                                    selectedColor = StatusGreen,
                                    onClick = { answers[key] = "y" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("chk_${idx}_y")
                                )
                                ChecklistChoiceChip(
                                    label = "Tidak",
                                    selected = selected == "n",
                                    selectedBg = StatusRedSoft,
                                    selectedColor = StatusRed,
                                    onClick = { answers[key] = "n" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("chk_${idx}_n")
                                )
                                ChecklistChoiceChip(
                                    label = "N/A",
                                    selected = selected == "na",
                                    selectedBg = BrandBlueSoft,
                                    selectedColor = BrandBlue,
                                    onClick = { answers[key] = "na" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("chk_${idx}_na")
                                )
                            }
                        }
                    }
                }
            }

            item {
                SpringBounceCard(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Catatan Supervisor / Admin",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = catatan,
                            onValueChange = { catatan = it },
                            placeholder = { Text("Tulis apresiasi atau poin perbaikan...") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("assessment_notes_input")
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                SpringButton(
                    onClick = { onSave(answers.toMap(), catatan) },
                    enabled = allAnswered && !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_assessment_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Menyimpan Penilaian...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (allAnswered) "Simpan Penilaian"
                            else "Lengkapi Checklist (${answers.size}/${checklistItems.size})"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                SpringOutlinedButton(
                    onClick = { showResetDialog = true },
                    enabled = !isResettingPin,
                    borderColor = StatusRed,
                    contentColor = StatusRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_employee_pin_button")
                ) {
                    if (isResettingPin) {
                        CircularProgressIndicator(
                            color = StatusRed,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mereset PIN...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.LockReset,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset PIN ${row.nama}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistChoiceChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else Color.White,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else BorderSubtle
        ),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) selectedColor else TextSecondary
            )
        }
    }
}
