package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TestQuestion
import com.example.data.model.TestResult
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AnimatedScoreText
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GradientHeader
import com.example.ui.components.SpringBounceCard
import com.example.ui.components.SpringButton
import com.example.ui.components.SpringOutlinedButton
import com.example.ui.components.StaggeredItem
import com.example.ui.components.StatusPill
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
fun TestRunnerScreen(
    kind: String,
    questions: List<TestQuestion>,
    answers: Map<String, Int>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSelectOption: (String, Int) -> Unit,
    onRetry: () -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val title = if (kind == "post") "Post-Test" else "Pre-Test"
    val answeredCount = answers.size
    val totalCount = questions.size
    val progress = if (totalCount > 0) answeredCount.toFloat() / totalCount.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        GradientHeader(
            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("test_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (totalCount > 0) {
                            Text(
                                text = "$answeredCount dari $totalCount soal terjawab",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
                if (totalCount > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedProgressBar(
                        progress = progress,
                        height = 7.dp,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        fillColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp)
                    )
                }
            }
        }

        when {
            isLoading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = BrandBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Memuat soal $title...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            !errorMessage.isNullOrBlank() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    SpringBounceCard(shape = RoundedCornerShape(22.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = StatusRed,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            SpringButton(onClick = onRetry) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Muat Ulang Soal")
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(questions, key = { _, q -> q.id }) { qIdx, question ->
                        val selectedIdx = answers[question.id]
                        StaggeredItem(index = qIdx) {
                            SpringBounceCard(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        StatusPill(
                                            text = "Soal ${qIdx + 1}",
                                            backgroundColor = BrandBlueSoft,
                                            contentColor = BrandBlue
                                        )
                                        if (selectedIdx != null) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Terjawab",
                                                tint = StatusGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = question.q,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        question.o.forEach { opt ->
                                            val isSelected = selectedIdx == opt.i
                                            SpringBounceCard(
                                                onClick = { onSelectOption(question.id, opt.i) },
                                                shape = RoundedCornerShape(14.dp),
                                                containerColor = if (isSelected) BrandBlueSoft else Color.White,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) BrandBlue else BorderSubtle
                                                ),
                                                elevation = 0.dp
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (isSelected) BrandBlue else BorderSubtle.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = ('A' + opt.i).toString(),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isSelected) Color.White else TextSecondary
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(
                                                        text = opt.t,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isSelected) BrandNavy else TextPrimary,
                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        SpringButton(
                            onClick = onSubmit,
                            enabled = !isSubmitting && questions.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("submit_test_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Mengirim Jawaban...")
                            } else {
                                Text("Kirim Jawaban ($answeredCount/$totalCount)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TestReviewScreen(
    kind: String,
    result: TestResult,
    onRetryPost: () -> Unit,
    onOpenMateri: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler(onBack = onBackHome)
    val title = if (kind == "post") "Hasil Post-Test" else "Hasil Pre-Test"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = if (result.pass) "LULUS" else if (kind == "pre") "SELESAI" else "BELUM LULUS",
                                    backgroundColor = if (result.pass || kind == "pre") StatusGreenSoft else StatusRedSoft,
                                    contentColor = if (result.pass || kind == "pre") StatusGreen else StatusRed
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                AnimatedScoreText(
                                    targetScore = result.score,
                                    suffix = "%",
                                    color = if (result.pass || kind == "pre") StatusGreen else StatusRed
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Benar ${result.right} dari ${result.total} soal",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (result.pass) StatusGreenSoft else BrandBlueSoft,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (result.pass) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (result.pass) StatusGreen else BrandBlue,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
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
                    Text(
                        text = "Pembahasan Jawaban",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                }

                itemsIndexed(result.review) { index, item ->
                    val correct = item.isCorrect
                    StaggeredItem(index = index) {
                        SpringBounceCard(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                1.dp,
                                if (correct) StatusGreen.copy(alpha = 0.3f) else StatusRed.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = if (correct) "Benar" else "Salah",
                                        tint = if (correct) StatusGreen else StatusRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Soal ${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (correct) StatusGreen else StatusRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.q,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Jawaban Anda: ${item.jawab.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (correct) StatusGreen else StatusRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!correct) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Kunci Jawaban: ${item.benar}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    if (kind == "pre") {
                        SpringButton(
                            onClick = onOpenMateri,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Buka Materi Sekarang")
                        }
                    } else if (!result.pass) {
                        SpringButton(
                            onClick = onRetryPost,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ulangi Post-Test")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SpringOutlinedButton(
                        onClick = onBackHome,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kembali ke Beranda")
                    }
                }
            }
        }

        // Confetti on passing!
        ConfettiOverlay(trigger = result.pass)
    }
}
