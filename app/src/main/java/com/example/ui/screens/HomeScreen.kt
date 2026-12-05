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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.HomeData
import com.example.data.model.MateriData
import com.example.data.model.PdfConfig
import com.example.data.model.TotalRow
import com.example.data.model.TotalsData
import com.example.data.model.trackDisplayName
import com.example.ui.BottomTab
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.GradientHeader
import com.example.ui.components.SpringBounceCard
import com.example.ui.components.SpringButton
import com.example.ui.components.StaggeredItem
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatar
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
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    home: HomeData,
    photoDataUri: String?,
    materi: MateriData?,
    pdfConfig: PdfConfig,
    totalsData: TotalsData?,
    isRefreshing: Boolean,
    isLoadingTotals: Boolean,
    onRefresh: () -> Unit,
    onNavigateTab: (BottomTab) -> Unit,
    onStartTest: (String) -> Unit,
    onOpenAssessment: (TotalRow) -> Unit,
    onOpenPdfUrl: (String) -> Unit,
    onChangePin: () -> Unit,
    onLogout: () -> Unit,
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
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        UserAvatar(
                            nama = home.nama,
                            photoDataUri = photoDataUri,
                            size = 54.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halo, ${home.nama.ifBlank { home.nik }}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${home.jab} • ${trackDisplayName(home.track)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = "NIK ${home.nik}",
                                    backgroundColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                )
                                if (home.isAdmin) {
                                    StatusPill(
                                        text = "Admin",
                                        backgroundColor = StatusAmberSoft,
                                        contentColor = StatusAmber
                                    )
                                } else if (home.isSV) {
                                    StatusPill(
                                        text = "Supervisor",
                                        backgroundColor = StatusGreenSoft,
                                        contentColor = StatusGreen
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = onRefresh,
                                enabled = !isRefreshing,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("refresh_home_button")
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Muat ulang",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onChangePin,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("change_pin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "Ubah PIN",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Keluar",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (!home.isAdmin) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                AnimatedProgressRing(
                                    progress = overallProgress,
                                    size = 82.dp,
                                    strokeWidth = 8.dp
                                ) { pct ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Progres Belajar Anda",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Pre-Test: ${home.pre?.let { "$it%" } ?: "Belum"} • Modul: $doneCount/$totalModules",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "Post-Test: ${
                                            when {
                                                home.pass -> "Lulus (${home.post ?: 0}%)"
                                                home.post != null -> "Skor ${home.post}% (${home.att}x)"
                                                else -> "Belum dikerjakan"
                                            }
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (home.isAdmin) {
            // Admin Dashboard
            item {
                AdminDashboardSection(
                    totalsData = totalsData,
                    isLoading = isLoadingTotals,
                    onOpenTotal = { onNavigateTab(BottomTab.TOTAL) },
                    onOpenMateri = { onNavigateTab(BottomTab.MATERI) },
                    onOpenAssessment = onOpenAssessment
                )
            }
            item {
                SpringBounceCard(
                    onClick = { onNavigateTab(BottomTab.DASHBOARD) },
                    containerColor = BrandBlue,
                    border = null,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("admin_open_dashboard")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dashboard Lengkap",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Detail pre-test, materi, post-test & kalender penilaian",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        } else {
            // Next Action CTA
            item {
                StaggeredItem(index = 0) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        NextActionCard(
                            home = home,
                            doneCount = doneCount,
                            totalModules = totalModules,
                            allModulesDone = allModulesDone,
                            onStartTest = onStartTest,
                            onOpenMateri = { onNavigateTab(BottomTab.MATERI) },
                            onOpenRekapan = { onNavigateTab(BottomTab.REKAPAN) },
                            modifier = Modifier.widthIn(max = 600.dp)
                        )
                    }
                }
            }

            // Quick Menu
            item {
                StaggeredItem(index = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Menu Cepat",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            QuickMenuCard(
                                title = "Materi",
                                subtitle = if (home.preDone) "$doneCount/$totalModules selesai" else "Terkunci",
                                icon = Icons.Rounded.MenuBook,
                                tint = BrandBlue,
                                onClick = { onNavigateTab(BottomTab.MATERI) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_materi")
                            )
                            QuickMenuCard(
                                title = "Pre-Test",
                                subtitle = home.pre?.let { "Skor $it%" } ?: "Kerjakan",
                                icon = Icons.Rounded.Quiz,
                                tint = CategoryWonder,
                                onClick = { onStartTest("pre") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_pretest")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            QuickMenuCard(
                                title = "Post-Test",
                                subtitle = when {
                                    home.pass -> "Lulus (${home.post ?: 0}%)"
                                    allModulesDone -> "Siap dikerjakan"
                                    else -> "Selesaikan materi"
                                },
                                icon = Icons.Rounded.AssignmentTurnedIn,
                                tint = StatusGreen,
                                enabled = allModulesDone || home.pass || home.post != null,
                                onClick = { onStartTest("post") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_posttest")
                            )
                            QuickMenuCard(
                                title = if (home.isSV) "Total Tim" else "Rekapan",
                                subtitle = if (home.isSV) "Pantau & nilai" else "Ringkasan nilai",
                                icon = if (home.isSV) Icons.Rounded.Groups else Icons.Rounded.Assessment,
                                tint = BrandNavy,
                                onClick = {
                                    onNavigateTab(if (home.isSV) BottomTab.TOTAL else BottomTab.REKAPAN)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_secondary")
                            )
                        }
                    }
                }
            }

            // Class Categories
            item {
                StaggeredItem(index = 2) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp)
                    ) {
                        Text(
                            text = "Kategori Kelas",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            val categories = buildList {
                val inspireMods = trackModules.filter { it.pdf == "inspire" }
                add(
                    CategorySummary(
                        key = "inspire",
                        title = "INSPIRE Culture & Service",
                        description = "Nilai inti AHI, 15 perilaku, & standar greeting.",
                        done = inspireMods.count { it.id in doneSet },
                        total = inspireMods.size,
                        accent = CategoryInspire,
                        icon = Icons.Rounded.AutoAwesome,
                        pdfUrl = pdfConfig.linkForKey("inspire")
                    )
                )
                if (home.isCashier) {
                    val kasirMods = trackModules.filter { it.pdf == "kasir" }
                    add(
                        CategorySummary(
                            key = "kasir",
                            title = "5 Steps Cashiering",
                            description = "Standar transaksi kasir, proteksi, member & closing.",
                            done = kasirMods.count { it.id in doneSet },
                            total = kasirMods.size,
                            accent = CategoryKasir,
                            icon = Icons.Rounded.PointOfSale,
                            pdfUrl = pdfConfig.linkForKey("kasir")
                        )
                    )
                } else {
                    val wonderMods = trackModules.filter { it.pdf == "wonder" }
                    add(
                        CategorySummary(
                            key = "wonder",
                            title = "WONDERful Selling",
                            description = "6 langkah penjualan inspiratif untuk Advisor & SV.",
                            done = wonderMods.count { it.id in doneSet },
                            total = wonderMods.size,
                            accent = CategoryWonder,
                            icon = Icons.Rounded.Storefront,
                            pdfUrl = pdfConfig.linkForKey("wonder")
                        )
                    )
                }
            }

            itemsIndexed(categories, key = { _, item -> item.key }) { idx, cat ->
                StaggeredItem(index = idx + 3) {
                    CategoryClassCard(
                        category = cat,
                        onOpenMateri = { onNavigateTab(BottomTab.MATERI) },
                        onOpenPdf = cat.pdfUrl?.let { url -> { onOpenPdfUrl(url) } },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

private data class CategorySummary(
    val key: String,
    val title: String,
    val description: String,
    val done: Int,
    val total: Int,
    val accent: Color,
    val icon: ImageVector,
    val pdfUrl: String?
)

@Composable
private fun NextActionCard(
    home: HomeData,
    doneCount: Int,
    totalModules: Int,
    allModulesDone: Boolean,
    onStartTest: (String) -> Unit,
    onOpenMateri: () -> Unit,
    onOpenRekapan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (badge, title, desc, buttonText, action) = when {
        !home.preDone -> ActionSpec(
            badge = "Langkah 1",
            title = "Mulai Pre-Test",
            desc = "Selesaikan Pre-Test terlebih dahulu untuk membuka semua modul materi.",
            buttonText = "Kerjakan Pre-Test",
            onClick = { onStartTest("pre") }
        )
        !allModulesDone -> ActionSpec(
            badge = "Langkah 2",
            title = "Lanjutkan Pembelajaran",
            desc = "Sudah $doneCount dari $totalModules modul selesai. Selesaikan semuanya untuk membuka Post-Test.",
            buttonText = "Buka Materi",
            onClick = onOpenMateri
        )
        !home.pass -> ActionSpec(
            badge = "Langkah 3",
            title = if (home.att > 0) "Ulangi Post-Test" else "Siap Post-Test!",
            desc = "Semua modul sudah selesai. Raih skor lulus pada Post-Test sekarang.",
            buttonText = "Kerjakan Post-Test",
            onClick = { onStartTest("post") }
        )
        else -> ActionSpec(
            badge = "Tuntas",
            title = "Selamat, Anda Lulus!",
            desc = "Semua tahapan belajar telah selesai. Lihat detail nilai & penilaian harian di Rekapan.",
            buttonText = "Lihat Rekapan",
            onClick = onOpenRekapan
        )
    }

    SpringBounceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusPill(
                    text = badge,
                    backgroundColor = if (home.pass) StatusGreenSoft else BrandBlueSoft,
                    contentColor = if (home.pass) StatusGreen else BrandBlue
                )
                if (home.cnt > 0 && home.avg != null) {
                    Text(
                        text = "Nilai harian: ${home.avg.roundToInt()}% (${home.cnt}x)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            SpringButton(
                onClick = action,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("next_action_button")
            ) {
                Text(buttonText)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class ActionSpec(
    val badge: String,
    val title: String,
    val desc: String,
    val buttonText: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpringBounceCard(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = if (enabled) 0.12f else 0.06f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) tint else TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) TextPrimary else TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryClassCard(
    category: CategorySummary,
    onOpenMateri: () -> Unit,
    onOpenPdf: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val progress = if (category.total > 0) category.done.toFloat() / category.total.toFloat() else 0f
    SpringBounceCard(
        onClick = onOpenMateri,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = category.accent.copy(alpha = 0.12f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            tint = category.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${category.done}/${category.total} modul selesai",
                    style = MaterialTheme.typography.labelMedium,
                    color = category.accent
                )
                if (onOpenPdf != null) {
                    Surface(
                        onClick = onOpenPdf,
                        color = BrandBlueSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "Buka PDF",
                                tint = BrandBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "PDF Materi",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedProgressBar(
                progress = progress,
                fillColor = category.accent,
                trackColor = category.accent.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AdminDashboardSection(
    totalsData: TotalsData?,
    isLoading: Boolean,
    onOpenTotal: () -> Unit,
    onOpenMateri: () -> Unit,
    onOpenAssessment: (TotalRow) -> Unit
) {
    val rows = totalsData?.rows.orEmpty()
    val totalTeam = rows.size
    val passedCount = rows.count { it.pass }
    val assessedCount = rows.count { it.assessed }
    val pendingRows = rows.filter { !it.assessed }.take(5)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        StaggeredItem(index = 0) {
            Text(
                text = "Dashboard Tim",
                style = MaterialTheme.typography.titleLarge,
                color = BrandNavy,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = totalsData?.date?.let { "Ringkasan tim tanggal $it" }
                    ?: "Pantau progres pembelajaran & penilaian harian tim.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (isLoading && totalsData == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp)
            ) {
                CircularProgressIndicator(color = BrandBlue)
            }
        } else {
            StaggeredItem(index = 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminMetricCard(
                        label = "Anggota Tim",
                        value = "$totalTeam",
                        tint = BrandBlue,
                        icon = Icons.Rounded.Groups,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        label = "Lulus Post-Test",
                        value = "$passedCount",
                        tint = StatusGreen,
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        label = "Dinilai Hari Ini",
                        value = "$assessedCount",
                        tint = StatusAmber,
                        icon = Icons.Rounded.FactCheck,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            StaggeredItem(index = 2) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SpringBounceCard(
                        onClick = onOpenTotal,
                        containerColor = BrandBlue,
                        border = null,
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_open_total")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Buka Total Tim",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Nilai & reset PIN",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    QuickMenuCard(
                        title = "Lihat Materi",
                        subtitle = "Referensi modul",
                        icon = Icons.Rounded.MenuBook,
                        tint = BrandNavy,
                        onClick = onOpenMateri,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (pendingRows.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Belum Dinilai Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandNavy,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                pendingRows.forEachIndexed { idx, row ->
                    StaggeredItem(index = idx + 3) {
                        SpringBounceCard(
                            onClick = { onOpenAssessment(row) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.nama,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${row.jab} • ${trackDisplayName(row.track)} • Modul ${row.mods}/${row.req}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                StatusPill(
                                    text = "Nilai",
                                    backgroundColor = BrandBlueSoft,
                                    contentColor = BrandBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    tint: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    SpringBounceCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
