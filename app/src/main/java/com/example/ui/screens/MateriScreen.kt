package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HomeData
import com.example.data.model.MateriData
import com.example.data.model.MateriModule
import com.example.data.model.PdfConfig
import com.example.ui.components.AnimatedProgressBar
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
import com.example.ui.theme.CategoryInspire
import com.example.ui.theme.CategoryKasir
import com.example.ui.theme.CategoryWonder
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenSoft
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MateriScreen(
    home: HomeData,
    materi: MateriData?,
    pdfConfig: PdfConfig,
    togglingModuleId: Int?,
    onOpenModule: (MateriModule) -> Unit,
    onToggleModule: (Int, Boolean) -> Unit,
    onStartTest: (String) -> Unit,
    onOpenPdfUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allRelevantModules = remember(home.track, home.isAdmin, materi) {
        if (materi == null) emptyList()
        else if (home.isAdmin) materi.modules
        else materi.modulesForTrack(home.track)
    }

    val isLocked = !home.preDone && !home.isAdmin
    val doneSet = home.done.toSet()
    val doneCount = allRelevantModules.count { it.id in doneSet }
    val totalCount = allRelevantModules.size
    val allDone = totalCount > 0 && doneCount >= totalCount

    val filterOptions = remember(home.track, home.isAdmin) {
        buildList {
            add("all" to "Semua")
            add("inspire" to "INSPIRE")
            if (home.isAdmin || home.isAdvisorOrSv) add("wonder" to "WONDER")
            if (home.isAdmin || home.isCashier) add("kasir" to "Cashiering")
        }
    }
    var selectedFilter by remember { mutableStateOf("all") }

    val filteredModules = remember(allRelevantModules, selectedFilter) {
        if (selectedFilter == "all") allRelevantModules
        else allRelevantModules.filter { it.pdf == selectedFilter }
    }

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
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "Materi Pembelajaran",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (home.isAdmin) {
                            "Seluruh modul pelatihan tim toko (${allRelevantModules.size} modul)"
                        } else {
                            "Selesaikan $doneCount dari $totalCount modul untuk membuka Post-Test"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (!home.isAdmin && totalCount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AnimatedProgressBar(
                            progress = doneCount.toFloat() / totalCount.toFloat(),
                            height = 8.dp,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            fillColor = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (isLocked) {
            item {
                StaggeredItem(index = 0) {
                    SpringBounceCard(
                        containerColor = StatusAmberSoft,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Terkunci",
                                    tint = StatusAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Materi Masih Terkunci",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kerjakan Pre-Test terlebih dahulu agar seluruh modul pembelajaran terbuka.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            SpringButton(
                                onClick = { onStartTest("pre") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unlock_pretest_button")
                            ) {
                                Text("Mulai Pre-Test Sekarang")
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips + PDF links
        item {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterOptions, key = { it.first }) { (key, label) ->
                        val selected = selectedFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                val activePdfUrl = when (selectedFilter) {
                    "all" -> null
                    else -> pdfConfig.linkForKey(selectedFilter)
                }
                if (activePdfUrl != null && !isLocked) {
                    SpringBounceCard(
                        onClick = { onOpenPdfUrl(activePdfUrl) },
                        containerColor = BrandBlueSoft,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "PDF",
                                tint = BrandBlue
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Buka Dokumen PDF ${selectedFilter.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(filteredModules, key = { _, m -> m.id }) { index, module ->
            val isDone = module.id in doneSet
            val isToggling = togglingModuleId == module.id
            val categoryColor = when (module.pdf) {
                "wonder" -> CategoryWonder
                "kasir" -> CategoryKasir
                else -> CategoryInspire
            }
            val categoryLabel = when (module.pdf) {
                "wonder" -> "WONDER"
                "kasir" -> "5 Steps Kasir"
                else -> "INSPIRE"
            }

            StaggeredItem(index = index) {
                SpringBounceCard(
                    onClick = {
                        if (isLocked) onStartTest("pre") else onOpenModule(module)
                    },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .alpha(if (isLocked) 0.65f else 1f)
                        .testTag("module_card_${module.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isLocked -> BorderSubtle
                                isDone -> StatusGreenSoft
                                else -> categoryColor.copy(alpha = 0.14f)
                            },
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    isLocked -> Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Terkunci",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    isDone -> Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selesai",
                                        tint = StatusGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    else -> Text(
                                        text = "${module.id}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = categoryColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(
                                    text = categoryLabel,
                                    backgroundColor = categoryColor.copy(alpha = 0.12f),
                                    contentColor = categoryColor
                                )
                                if (isDone) {
                                    StatusPill(
                                        text = "Selesai",
                                        backgroundColor = StatusGreenSoft,
                                        contentColor = StatusGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = module.t,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = module.b.replace("\n", " "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!isLocked && !home.isAdmin) {
                            IconButton(
                                onClick = { onToggleModule(module.id, !isDone) },
                                enabled = !isToggling,
                                modifier = Modifier.testTag("toggle_module_${module.id}")
                            ) {
                                if (isToggling) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = BrandBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (isDone) "Batalkan selesai" else "Tandai selesai",
                                        tint = if (isDone) StatusGreen else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isLocked && !home.isAdmin && allDone) {
            item {
                SpringBounceCard(
                    containerColor = StatusGreenSoft,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AssignmentTurnedIn,
                                contentDescription = null,
                                tint = StatusGreen
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (home.pass) "Semua Materi & Post-Test Lulus!" else "Semua Materi Selesai!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (home.pass) {
                                "Anda telah lulus Post-Test dengan skor ${home.post ?: 0}%."
                            } else {
                                "Post-Test kini sudah terbuka. Kerjakan sekarang untuk menyelesaikan pembelajaran."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        if (!home.pass) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SpringButton(
                                onClick = { onStartTest("post") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Kerjakan Post-Test")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleDetailScreen(
    module: MateriModule,
    isDone: Boolean,
    isAdmin: Boolean,
    isToggling: Boolean,
    pdfUrl: String?,
    nextModule: MateriModule?,
    onBack: () -> Unit,
    onToggleDone: (Boolean) -> Unit,
    onOpenPdfUrl: (String) -> Unit,
    onOpenNextModule: (MateriModule) -> Unit
) {
    BackHandler(onBack = onBack)

    val categoryColor = when (module.pdf) {
        "wonder" -> CategoryWonder
        "kasir" -> CategoryKasir
        else -> CategoryInspire
    }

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
                    .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("module_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Modul ${module.id}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (pdfUrl != null) {
                        Surface(
                            onClick = { onOpenPdfUrl(pdfUrl) },
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = "Buka PDF",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PDF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = module.t,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SpringBounceCard(shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(
                            text = module.pdf.uppercase(),
                            backgroundColor = categoryColor.copy(alpha = 0.12f),
                            contentColor = categoryColor
                        )
                        if (isDone) {
                            StatusPill(
                                text = "Sudah Dibaca",
                                backgroundColor = StatusGreenSoft,
                                contentColor = StatusGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = module.b,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!isAdmin) {
                SpringButton(
                    onClick = { onToggleDone(!isDone) },
                    enabled = !isToggling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_toggle_done_button")
                ) {
                    if (isToggling) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Menyimpan...")
                    } else {
                        Icon(
                            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isDone) "Sudah Selesai (Ketuk untuk Batalkan)" else "Tandai Modul Selesai")
                    }
                }
            }

            if (nextModule != null) {
                Spacer(modifier = Modifier.height(10.dp))
                SpringOutlinedButton(
                    onClick = { onOpenNextModule(nextModule) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Lanjut: ${nextModule.t}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
