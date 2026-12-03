package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HomeData
import com.example.data.model.MateriData
import com.example.data.model.trackDisplayName
import com.example.ui.BottomTab
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.AnimatedScoreText
import com.example.ui.components.GradientHeader
import com.example.ui.components.SpringBounceCard
import com.example.ui.components.SpringButton
import com.example.ui.components.StaggeredItem
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.CategoryWonder
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedSoft
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun RekapanScreen(
    home: HomeData,
    materi: MateriData?,
    onStartTest: (String) -> Unit,
    onOpenMateri: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trackModules = materi?.modulesForTrack(home.track).orEmpty()
    val doneSet = home.done.toSet()
    val doneCount = trackModules.count { it.id in doneSet }
    val totalModules = trackModules.size
    val allModulesDone = totalModules > 0 && doneCount >= totalModules

    val totalSteps = 2 + totalModules
    val completedSteps = (if (home.preDone) 1 else 0) + doneCount + (if (home.pass) 1 else 0)
    val overallProgress = if (totalSteps > 0) completedSteps.toFloat() / totalSteps.toFloat() else 0f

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "Rekapan Saya",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${home.nama} • ${trackDisplayName(home.track)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            AnimatedProgressRing(
                                progress = overallProgress,
                                size = 78.dp,
                                strokeWidth = 8.dp
                            ) { pct ->
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Ketuntasan Kelas",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (home.pass) "Lulus Post-Test & aktif dinilai" else "Selesaikan semua tahapan kelas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            StaggeredItem(index = 0) {
                RekapDetailCard(
                    title = "Pre-Test",
                    icon = Icons.Rounded.Quiz,
                    tint = CategoryWonder,
                    badgeText = if (home.preDone) "Selesai" else "Belum",
                    badgeBg = if (home.preDone) StatusGreenSoft else StatusAmberSoft,
                    badgeColor = if (home.preDone) StatusGreen else StatusAmber,
                    score = home.pre,
                    description = if (home.preDone) {
                        "Skor awal sebelum mempelajari modul."
                    } else {
                        "Kerjakan Pre-Test untuk membuka modul materi."
                    },
                    actionLabel = if (!home.preDone) "Kerjakan Pre-Test" else null,
                    onAction = { onStartTest("pre") },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }

        item {
            StaggeredItem(index = 1) {
                SpringBounceCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandBlueSoft,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = BrandBlue
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Modul Pembelajaran",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandNavy
                                    )
                                    Text(
                                        text = "$doneCount dari $totalModules modul selesai",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            StatusPill(
                                text = if (allModulesDone) "Tuntas" else "Proses",
                                backgroundColor = if (allModulesDone) StatusGreenSoft else BrandBlueSoft,
                                contentColor = if (allModulesDone) StatusGreen else BrandBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedProgressBar(
                            progress = if (totalModules > 0) doneCount.toFloat() / totalModules.toFloat() else 0f,
                            fillColor = if (allModulesDone) StatusGreen else BrandBlue,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!allModulesDone) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SpringButton(
                                onClick = onOpenMateri,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Lanjutkan Materi")
                            }
                        }
                    }
                }
            }
        }

        item {
            StaggeredItem(index = 2) {
                RekapDetailCard(
                    title = "Post-Test",
                    icon = Icons.Rounded.AssignmentTurnedIn,
                    tint = if (home.pass) StatusGreen else BrandBlue,
                    badgeText = when {
                        home.pass -> "Lulus"
                        home.post != null -> "Belum Lulus"
                        allModulesDone -> "Terbuka"
                        else -> "Terkunci"
                    },
                    badgeBg = when {
                        home.pass -> StatusGreenSoft
                        home.post != null -> StatusRedSoft
                        allModulesDone -> BrandBlueSoft
                        else -> StatusAmberSoft
                    },
                    badgeColor = when {
                        home.pass -> StatusGreen
                        home.post != null -> StatusRed
                        allModulesDone -> BrandBlue
                        else -> StatusAmber
                    },
                    score = home.post,
                    description = when {
                        home.pass -> "Selamat! Lulus dalam ${home.att.coerceAtLeast(1)}x percobaan."
                        home.post != null -> "Percobaan ke-${home.att}. Pelajari kembali modul lalu coba lagi."
                        allModulesDone -> "Semua modul selesai. Anda siap mengikuti Post-Test."
                        else -> "Selesaikan seluruh modul materi untuk membuka Post-Test."
                    },
                    actionLabel = if (!home.pass && allModulesDone) {
                        if (home.att > 0) "Ulangi Post-Test" else "Kerjakan Post-Test"
                    } else null,
                    onAction = { onStartTest("post") },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }

        item {
            StaggeredItem(index = 3) {
                val avgRounded = home.avg?.roundToInt()
                RekapDetailCard(
                    title = "Penilaian Harian (Observasi)",
                    icon = Icons.Rounded.FactCheck,
                    tint = StatusAmber,
                    badgeText = if (home.cnt > 0) "${home.cnt}x Dinilai" else "Belum Ada",
                    badgeBg = if (home.cnt > 0) StatusGreenSoft else StatusAmberSoft,
                    badgeColor = if (home.cnt > 0) StatusGreen else StatusAmber,
                    score = avgRounded,
                    description = if (home.cnt > 0) {
                        "Rata-rata skor observasi standar layanan oleh Supervisor/Admin."
                    } else {
                        "Penilaian harian oleh Supervisor atau Admin akan tampil di sini."
                    },
                    actionLabel = null,
                    onAction = {},
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun RekapDetailCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    score: Int?,
    description: String,
    actionLabel: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpringBounceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tint.copy(alpha = 0.12f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                }
                StatusPill(
                    text = badgeText,
                    backgroundColor = badgeBg,
                    contentColor = badgeColor
                )
            }

            if (score != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedScoreText(
                        targetScore = score,
                        suffix = "%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrandNavy
                    )
                    Text(
                        text = "Skor",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (actionLabel != null) {
                Spacer(modifier = Modifier.height(12.dp))
                SpringButton(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
