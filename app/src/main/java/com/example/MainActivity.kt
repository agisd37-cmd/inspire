package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.HomeData
import com.example.ui.AppScreen
import com.example.ui.BottomTab
import com.example.ui.ByteMindViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ChangePinScreen
import com.example.ui.screens.DailyAssessmentScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MateriScreen
import com.example.ui.screens.ModuleDetailScreen
import com.example.ui.screens.RekapanScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TestReviewScreen
import com.example.ui.screens.TestRunnerScreen
import com.example.ui.screens.TotalScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.ByteMindTheme
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ByteMindTheme {
                ByteMindApp()
            }
        }
    }
}

@Composable
fun ByteMindApp(
    viewModel: ByteMindViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Show splash video every time the app is opened (on launch and when reopened from background)
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var splashRunId by rememberSaveable { mutableIntStateOf(0) }
    var wentToBackground by remember { mutableStateOf(false) }
    var suppressNextResumeSplash by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wentToBackground = true
                }
                Lifecycle.Event.ON_START -> {
                    if (wentToBackground) {
                        wentToBackground = false
                        if (suppressNextResumeSplash) {
                            suppressNextResumeSplash = false
                        } else {
                            splashRunId += 1
                            showSplash = true
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun openExternalUrl(url: String) {
        runCatching {
            suppressNextResumeSplash = true
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    val currentScreen = state.screen
    val home = state.home
    val showBottomBar = !showSplash && currentScreen is AppScreen.MainTabs && home != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BrandNavyDeep, BrandNavy, BrandBlue)
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
    ) {
        Scaffold(
            containerColor = SurfaceBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar && home != null) {
                    val activeTab = (currentScreen as AppScreen.MainTabs).tab
                    ByteMindBottomBar(
                        home = home,
                        activeTab = activeTab,
                        onSelect = { tab ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectTab(tab)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(250)) { width -> width / 8 } +
                            fadeIn(animationSpec = tween(230))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(210)) { width -> -width / 10 } +
                                fadeOut(animationSpec = tween(170)))
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.Splash -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                            )
                        }

                        AppScreen.Login -> {
                            LoginScreen(
                                initialNik = state.savedNik,
                                isLoading = state.isLoading,
                                errorMessage = state.errorMessage,
                                onLogin = viewModel::login,
                                onDismissError = viewModel::clearError
                            )
                        }

                        is AppScreen.ForceChangePin -> {
                            if (!screen.isMandatory) {
                                BackHandler { viewModel.navigateBackToTab(BottomTab.BERANDA) }
                            }
                            ChangePinScreen(
                                nik = home?.nik.orEmpty(),
                                nama = home?.nama.orEmpty(),
                                isMandatory = screen.isMandatory,
                                isSubmitting = state.isChangingPin,
                                errorMessage = state.changePinError,
                                onSubmit = viewModel::changePin,
                                onCancel = { viewModel.navigateBackToTab(BottomTab.BERANDA) }
                            )
                        }

                        is AppScreen.MainTabs -> {
                            if (screen.tab != BottomTab.BERANDA) {
                                BackHandler { viewModel.selectTab(BottomTab.BERANDA) }
                            }
                            if (home != null) {
                                when (screen.tab) {
                                    BottomTab.BERANDA -> {
                                        HomeScreen(
                                            home = home,
                                            photoDataUri = state.photoDataUri,
                                            materi = state.materi,
                                            pdfConfig = state.pdfConfig,
                                            totalsData = state.totalsData,
                                            isRefreshing = state.isRefreshingHome,
                                            isLoadingTotals = state.isLoadingTotals,
                                            onRefresh = viewModel::refreshHome,
                                            onNavigateTab = viewModel::selectTab,
                                            onStartTest = viewModel::startTest,
                                            onOpenAssessment = viewModel::openAssessment,
                                            onOpenPdfUrl = ::openExternalUrl,
                                            onChangePin = viewModel::openChangePinScreen,
                                            onLogout = viewModel::logout
                                        )
                                    }

                                    BottomTab.MATERI -> {
                                        MateriScreen(
                                            home = home,
                                            materi = state.materi,
                                            pdfConfig = state.pdfConfig,
                                            togglingModuleId = state.togglingModuleId,
                                            onOpenModule = viewModel::openModuleDetail,
                                            onToggleModule = viewModel::toggleModule,
                                            onStartTest = viewModel::startTest,
                                            onOpenPdfUrl = ::openExternalUrl
                                        )
                                    }

                                    BottomTab.REKAPAN -> {
                                        RekapanScreen(
                                            home = home,
                                            materi = state.materi,
                                            onStartTest = viewModel::startTest,
                                            onOpenMateri = { viewModel.selectTab(BottomTab.MATERI) }
                                        )
                                    }

                                    BottomTab.TOTAL -> {
                                        TotalScreen(
                                            selectedDate = state.selectedDate,
                                            totalsData = state.totalsData,
                                            isLoading = state.isLoadingTotals,
                                            errorMessage = state.totalsError,
                                            onSelectDate = { date -> viewModel.loadTotals(date) },
                                            onRefresh = { viewModel.loadTotals(state.selectedDate) },
                                            onOpenAssessment = viewModel::openAssessment
                                        )
                                    }

                                    BottomTab.DASHBOARD -> {
                                        AdminDashboardScreen(
                                            rows = state.dashRows,
                                            materi = state.materi,
                                            isLoading = state.isLoadingDash,
                                            errorMessage = state.dashError,
                                            onRefresh = viewModel::loadDashboard
                                        )
                                    }
                                }
                            }
                        }

                        is AppScreen.ModuleDetail -> {
                            val relevantModules = remember(home?.track, home?.isAdmin, state.materi) {
                                val m = state.materi
                                when {
                                    m == null -> emptyList()
                                    home?.isAdmin == true -> m.modules
                                    home != null -> m.modulesForTrack(home.track)
                                    else -> m.modules
                                }
                            }
                            val currentIndex = relevantModules.indexOfFirst { it.id == screen.module.id }
                            val nextModule = relevantModules.getOrNull(currentIndex + 1)
                            val isDone = home?.done?.contains(screen.module.id) == true

                            ModuleDetailScreen(
                                module = screen.module,
                                isDone = isDone,
                                isAdmin = home?.isAdmin == true,
                                isToggling = state.togglingModuleId == screen.module.id,
                                pdfUrl = state.pdfConfig.linkForKey(screen.module.pdf),
                                nextModule = nextModule,
                                onBack = { viewModel.navigateBackToTab(BottomTab.MATERI) },
                                onToggleDone = { on -> viewModel.toggleModule(screen.module.id, on) },
                                onOpenPdfUrl = ::openExternalUrl,
                                onOpenNextModule = viewModel::openModuleDetail
                            )
                        }

                        is AppScreen.TestRunner -> {
                            TestRunnerScreen(
                                kind = screen.kind,
                                questions = state.testQuestions,
                                answers = state.testAnswers,
                                isLoading = state.isLoadingTest,
                                isSubmitting = state.isSubmittingTest,
                                errorMessage = state.testError,
                                onSelectOption = viewModel::selectTestOption,
                                onRetry = { viewModel.startTest(screen.kind) },
                                onSubmit = { viewModel.submitCurrentTest(screen.kind) },
                                onBack = { viewModel.navigateBackToTab(BottomTab.BERANDA) }
                            )
                        }

                        is AppScreen.TestReview -> {
                            TestReviewScreen(
                                kind = screen.kind,
                                result = screen.result,
                                onRetryPost = { viewModel.startTest("post") },
                                onOpenMateri = { viewModel.selectTab(BottomTab.MATERI) },
                                onBackHome = { viewModel.navigateBackToTab(BottomTab.BERANDA) }
                            )
                        }

                        is AppScreen.DailyAssessment -> {
                            DailyAssessmentScreen(
                                row = screen.row,
                                date = screen.date,
                                photoDataUri = state.photoCache[screen.row.nik],
                                materi = state.materi,
                                isSaving = state.isSavingAssessment,
                                isResettingPin = state.isResettingPinNik == screen.row.nik,
                                onSave = { answers, catatan ->
                                    viewModel.saveDailyAssessment(
                                        nik = screen.row.nik,
                                        date = screen.date,
                                        answers = answers,
                                        catatan = catatan
                                    )
                                },
                                onResetPin = { viewModel.resetEmployeePin(screen.row.nik) },
                                onBack = { viewModel.navigateBackToTab(BottomTab.TOTAL) }
                            )
                        }
                    }
                }
            }
        }

        if (showSplash) {
            key(splashRunId) {
                SplashScreen(
                    onFinished = {
                        viewModel.onSplashFinished()
                        showSplash = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ByteMindBottomBar(
    home: HomeData,
    activeTab: BottomTab,
    onSelect: (BottomTab) -> Unit
) {
    val tabs = buildList {
        add(BottomTab.BERANDA)
        add(BottomTab.MATERI)
        if (!home.isAdmin) {
            add(BottomTab.REKAPAN)
        }
        if (home.isSV || home.isAdmin) {
            add(BottomTab.TOTAL)
        }
        if (home.isAdmin) {
            add(BottomTab.DASHBOARD)
        }
    }

    NavigationBar(
        containerColor = SurfaceCard
    ) {
        tabs.forEach { tab ->
            val selected = tab == activeTab
            val (selectedIcon, unselectedIcon) = when (tab) {
                BottomTab.BERANDA -> Icons.Rounded.Home to Icons.Outlined.Home
                BottomTab.MATERI -> Icons.Rounded.MenuBook to Icons.Outlined.MenuBook
                BottomTab.REKAPAN -> Icons.Rounded.Assessment to Icons.Outlined.Assessment
                BottomTab.TOTAL -> Icons.Rounded.Groups to Icons.Outlined.Groups
                BottomTab.DASHBOARD -> Icons.Rounded.BarChart to Icons.Outlined.BarChart
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandBlue,
                    selectedTextColor = BrandNavy,
                    indicatorColor = BrandBlueSoft,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
            )
        }
    }
}
