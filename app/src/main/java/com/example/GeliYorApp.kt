package com.example

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.ui.GeliYorBottomBar
import com.example.core.ui.MainNavTab
import com.example.core.ui.MysticalBackground
import com.example.data.local.CatalogDiskCache
import com.example.data.local.OnboardingPreferences
import com.example.data.model.FortuneMode
import com.example.data.repository.CatalogRepository
import com.example.data.repository.UserFortuneRepository
import com.example.data.model.FortuneRecord
import com.example.data.repository.WebViewLaunchRequest
import com.example.UiState
import com.example.features.account.AccountScreen
import com.example.features.account.SiteAccountViewModel
import com.example.features.coffee.CoffeeFortuneScreen
import com.example.features.contact.ContactScreen
import com.example.features.courses.CoursesScreen
import com.example.features.fortunes.FortunesHubScreen
import com.example.features.fortunes.InteractiveTarotScreen
import com.example.features.hafez.HafezFortuneScreen
import com.example.features.home.HomeScreen
import com.example.features.learning.LearningHubScreen
import com.example.features.lenormand.LenormandExperienceScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.oracle.OracleExperienceScreen
import com.example.features.splash.SplashScreen
import com.example.features.store.StoreScreen
import com.example.features.tarot.TarotExperienceScreen
import com.example.features.tools.AbjadCalculatorScreen
import com.example.features.tools.SaadNahsScreen
import com.example.features.webview.WebViewScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class LaunchStage {
    SPLASH,
    ONBOARDING,
    READY,
}

@Composable
fun GeliYorApp(initialTargetTab: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPreferences(context) }

    var launchStage by rememberSaveable { mutableStateOf(LaunchStage.SPLASH) }
    var replayingOnboarding by rememberSaveable { mutableStateOf(false) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    when {
        launchStage == LaunchStage.SPLASH -> {
            SplashScreen(
                onFinished = {
                    scope.launch {
                        val prefs = onboardingPrefs.preferencesFlow.first()
                        launchStage = if (prefs.onboardingCompleted) LaunchStage.READY else LaunchStage.ONBOARDING
                    }
                }
            )
        }
        launchStage == LaunchStage.ONBOARDING || replayingOnboarding -> {
            OnboardingScreen(
                onComplete = {
                    scope.launch {
                        onboardingPrefs.setOnboardingCompleted(true)
                        replayingOnboarding = false
                        launchStage = LaunchStage.READY
                    }
                }
            )
        }
        else -> {
            val uid = currentUser?.uid
            val sessionKey = uid ?: "guest"
            key(sessionKey) {
                GeliYorMainShell(
                    sessionKey = sessionKey,
                    currentUserId = uid,
                    displayName = currentUser?.displayName ?: "کاربر گلیور",
                    email = currentUser?.email,
                    initialTargetTab = initialTargetTab,
                    onReplayOnboarding = { replayingOnboarding = true },
                )
            }
        }
    }
}

@Composable
private fun GeliYorMainShell(
    sessionKey: String,
    currentUserId: String?,
    displayName: String,
    email: String?,
    initialTargetTab: String?,
    onReplayOnboarding: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = if (!currentUserId.isNullOrBlank()) {
                    val dbId = app.getString(R.string.firestore_database_id)
                    UserFortuneRepository(FirebaseFirestore.getInstance(dbId))
                } else {
                    null
                }
                MainViewModel(
                    repository = repo,
                    catalogRepository = CatalogRepository(
                        appContext = app,
                        diskCache = CatalogDiskCache(app),
                    ),
                    onboardingPreferences = OnboardingPreferences(app),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email,
                )
            }
        },
    )

    val siteAccountViewModel: SiteAccountViewModel = viewModel(
        key = "site_account_$sessionKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                SiteAccountViewModel.create(app)
            }
        },
    )

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val fortunesState by viewModel.fortunesState.collectAsStateWithLifecycle()
    val coursesState by viewModel.coursesState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val dailyCard by viewModel.dailyCard.collectAsStateWithLifecycle()
    val isDailyRevealed by viewModel.dailyRevealed.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val siteAccountState by siteAccountViewModel.accountState.collectAsStateWithLifecycle()
    val siteLoginUiState by siteAccountViewModel.loginUiState.collectAsStateWithLifecycle()
    val siteUiFeedback by siteAccountViewModel.uiFeedback.collectAsStateWithLifecycle()
    var pendingWebPostBody by remember { mutableStateOf<ByteArray?>(null) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    LaunchedEffect(siteUiFeedback) {
        val msg = siteUiFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        siteAccountViewModel.clearFeedback()
    }

    LaunchedEffect(initialTargetTab) {
        if (initialTargetTab == "daily") {
            navController.navigate("tarot/daily/${FortuneMode.DAILY.key}") {
                launchSingleTop = true
            }
        }
    }

    fun navigateToTab(tab: MainNavTab) {
        navController.navigate(tab.route) {
            popUpTo(MainNavTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openFortuneFlow(categoryId: String, mode: FortuneMode) {
        when (categoryId) {
            "coffee" -> navController.navigate("coffee")
            "hafez" -> navController.navigate("hafez")
            "lenormand" -> navController.navigate("lenormand/${mode.key}?tab=0")
            "oracle" -> navController.navigate("oracle/${mode.key}?tab=0")
            "pasoor" -> navController.navigate("pasoor/${mode.key}")
            else -> navController.navigate("tarot/$categoryId/${mode.key}?tab=0")
        }
    }

    fun openGalleryFlow(deckCategory: String) {
        when (deckCategory) {
            "lenormand" -> navController.navigate("lenormand/${FortuneMode.THREE_CARD.key}?tab=1")
            "oracle" -> navController.navigate("oracle/${FortuneMode.LOVE.key}?tab=1")
            else -> navController.navigate("tarot/tarot/${FortuneMode.INTERACTIVE.key}?tab=1")
        }
    }

    fun openWebPage(url: String, title: String) {
        pendingWebPostBody = null
        val encodedUrl = Uri.encode(url)
        val encodedTitle = Uri.encode(title)
        navController.navigate("webview?url=$encodedUrl&title=$encodedTitle")
    }

    fun openSiteCourseOrPortalWithSso(url: String, title: String, courseId: String = "") {
        siteAccountViewModel.prepareWebLaunch(url, title, courseId) { req ->
            when (req) {
                is WebViewLaunchRequest.GetUrl -> openWebPage(req.url, req.title)
                is WebViewLaunchRequest.PostSso -> {
                    pendingWebPostBody = req.postBodyBytes
                    val encodedUrl = Uri.encode(req.consumeUrl)
                    val encodedTitle = Uri.encode(req.title)
                    navController.navigate("webview?url=$encodedUrl&title=$encodedTitle")
                }
            }
        }
    }

    fun openLearningHub(deckId: String? = null, initialTab: Int = 0) {
        val targetDeck = deckId?.takeIf { it.isNotBlank() } ?: "tarot"
        navController.navigate("learning?deck=$targetDeck&tab=$initialTab")
    }

    val showBottomBar = currentRoute in MainNavTab.entries.map { it.route }

    MysticalBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    GeliYorBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = ::navigateToTab,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding().coerceAtMost(0.dp)),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = MainNavTab.HOME.route,
                ) {
                    composable(MainNavTab.HOME.route) {
                        HomeScreen(
                            dailyCard = dailyCard,
                            isDailyRevealed = isDailyRevealed,
                            coursesState = coursesState,
                            productsState = productsState,
                            onRevealDailyCard = { viewModel.revealDailyCard() },
                            onSaveDailyReading = { reading -> viewModel.saveFortune(reading) },
                            onOpenFortuneFlow = ::openFortuneFlow,
                            onOpenGallery = ::openGalleryFlow,
                            onOpenAllCourses = { navigateToTab(MainNavTab.COURSES) },
                            onOpenCourseWeb = { course -> openWebPage(course.webUrl, course.title) },
                            onOpenAllStore = { navigateToTab(MainNavTab.STORE) },
                            onOpenProductWeb = { product -> openWebPage(product.checkoutUrl, product.title) },
                            onOpenFlashcards = { deckId -> openLearningHub(deckId, initialTab = 0) },
                            onOpenAbjadTool = { navController.navigate("abjad") },
                            onOpenSaadNahsTool = { navController.navigate("saad_nahs") },
                            onOpenContact = { navController.navigate("contact") },
                            onOpenNotifications = { navigateToTab(MainNavTab.ACCOUNT) },
                            onOpenAccount = { navigateToTab(MainNavTab.ACCOUNT) },
                        )
                    }

                    composable(MainNavTab.FORTUNES.route) {
                        FortunesHubScreen(
                            onLaunchReading = ::openFortuneFlow,
                            onOpenGallery = ::openGalleryFlow,
                            onOpenFlashcards = { openLearningHub(null, initialTab = 0) },
                            onOpenAbjadTool = { navController.navigate("abjad") },
                            onOpenSaadNahsTool = { navController.navigate("saad_nahs") },
                        )
                    }

                    composable(MainNavTab.COURSES.route) {
                        CoursesScreen(
                            coursesState = coursesState,
                            onRefresh = { viewModel.refreshCourses(force = true) },
                            onOpenCourseWeb = ::openWebPage,
                            onOpenFlashcards = { deckId -> openLearningHub(deckId, initialTab = 0) },
                            onOpenLearningTab = { deckId, tab -> openLearningHub(deckId, initialTab = tab) },
                            bottomContentPadding = innerPadding.calculateBottomPadding(),
                        )
                    }

                    composable(MainNavTab.STORE.route) {
                        StoreScreen(
                            productsState = productsState,
                            onRefresh = { viewModel.refreshProducts(force = true) },
                            onOpenCheckoutWeb = ::openWebPage,
                        )
                    }

                    composable(MainNavTab.ACCOUNT.route) {
                        AccountScreen(
                            isSignedIn = !currentUserId.isNullOrBlank(),
                            profileState = userProfileState,
                            fortunesState = fortunesState,
                            localPrefs = localPrefs,
                            siteAccountState = siteAccountState,
                            siteLoginUiState = siteLoginUiState,
                            onRecheckSiteBridge = siteAccountViewModel::recheckBridge,
                            onSiteMobileChanged = siteAccountViewModel::onMobileChanged,
                            onSiteOtpChanged = siteAccountViewModel::onOtpCodeChanged,
                            onSiteResetOtp = siteAccountViewModel::onResetOtpStep,
                            onSiteRequestOtp = siteAccountViewModel::requestOtp,
                            onSiteVerifyOtp = siteAccountViewModel::verifyOtp,
                            onSiteIdentifierChanged = siteAccountViewModel::onIdentifierChanged,
                            onSitePasswordChanged = siteAccountViewModel::onPasswordChanged,
                            onSitePasswordLogin = siteAccountViewModel::loginWithPassword,
                            onSyncSiteAccount = siteAccountViewModel::syncAccount,
                            onUpdateSiteProfile = siteAccountViewModel::updateProfile,
                            onToggleCourseFavorite = siteAccountViewModel::toggleFavoriteCourse,
                            onOpenSiteCourse = ::openSiteCourseOrPortalWithSso,
                            onSiteLogout = siteAccountViewModel::logout,
                            onUpdateReminderSettings = { name, enabled, hour, minute ->
                                viewModel.updateReminderAndNotificationSettings(
                                    context = context,
                                    displayName = name,
                                    enabled = enabled,
                                    hour = hour,
                                    minute = minute,
                                )
                            },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onDeleteFortune = viewModel::deleteFortune,
                            onOpenWebPortal = ::openWebPage,
                            onBrowseCoursesTab = { navigateToTab(MainNavTab.COURSES) },
                            onReplayOnboarding = onReplayOnboarding,
                            onClearAppCache = { viewModel.clearCacheAndReload(context) },
                            onOpenContact = { navController.navigate("contact") },
                            onAuthFeedback = viewModel::showInfoMessage,
                        )
                    }

                    composable("coffee") {
                        CoffeeFortuneScreen(
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable("hafez") {
                        val savedList = (fortunesState as? UiState.Success<List<FortuneRecord>>)?.data.orEmpty()
                        HafezFortuneScreen(
                            savedFortunes = savedList,
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable(
                        route = "tarot/{categoryId}/{mode}?tab={tab}",
                        arguments = listOf(
                            navArgument("categoryId") { type = NavType.StringType },
                            navArgument("mode") { type = NavType.StringType },
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            },
                        ),
                    ) { entry ->
                        val catId = entry.arguments?.getString("categoryId") ?: "tarot"
                        val modeKey = entry.arguments?.getString("mode") ?: FortuneMode.INTERACTIVE.key
                        val tab = entry.arguments?.getInt("tab") ?: 0
                        TarotExperienceScreen(
                            categoryId = catId,
                            initialMode = FortuneMode.fromKey(modeKey),
                            initialTab = tab,
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable(
                        route = "lenormand/{mode}?tab={tab}",
                        arguments = listOf(
                            navArgument("mode") { type = NavType.StringType },
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            },
                        ),
                    ) { entry ->
                        val modeKey = entry.arguments?.getString("mode") ?: FortuneMode.THREE_CARD.key
                        val tab = entry.arguments?.getInt("tab") ?: 0
                        LenormandExperienceScreen(
                            initialMode = FortuneMode.fromKey(modeKey),
                            initialTab = tab,
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable(
                        route = "oracle/{mode}?tab={tab}",
                        arguments = listOf(
                            navArgument("mode") { type = NavType.StringType },
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            },
                        ),
                    ) { entry ->
                        val modeKey = entry.arguments?.getString("mode") ?: FortuneMode.LOVE.key
                        val tab = entry.arguments?.getInt("tab") ?: 0
                        OracleExperienceScreen(
                            initialMode = FortuneMode.fromKey(modeKey),
                            initialTab = tab,
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable(
                        route = "pasoor/{mode}",
                        arguments = listOf(
                            navArgument("mode") { type = NavType.StringType },
                        ),
                    ) { entry ->
                        val modeKey = entry.arguments?.getString("mode") ?: FortuneMode.AUTOMATIC.key
                        InteractiveTarotScreen(
                            categoryId = "pasoor",
                            initialMode = FortuneMode.fromKey(modeKey),
                            onBack = { navController.popBackStack() },
                            onSaveReading = { reading -> viewModel.saveFortune(reading) },
                        )
                    }

                    composable(
                        route = "webview?url={url}&title={title}",
                        arguments = listOf(
                            navArgument("url") {
                                type = NavType.StringType
                                defaultValue = "https://geliyor.ir/"
                            },
                            navArgument("title") {
                                type = NavType.StringType
                                defaultValue = "گلیور"
                            },
                        ),
                    ) { entry ->
                        val url = Uri.decode(entry.arguments?.getString("url") ?: "https://geliyor.ir/")
                        val title = Uri.decode(entry.arguments?.getString("title") ?: "گلیور")
                        val postBytes = remember(entry.id) {
                            val captured = pendingWebPostBody
                            pendingWebPostBody = null
                            captured
                        }
                        WebViewScreen(
                            url = url,
                            title = title,
                            postBodyBytes = postBytes,
                            onSitePageFinished = { finishedUrl ->
                                if (finishedUrl.contains("geliyor.ir", ignoreCase = true) &&
                                    (finishedUrl.contains("my_account", ignoreCase = true) || finishedUrl.contains("purchased", ignoreCase = true))
                                ) {
                                    siteAccountViewModel.syncAfterWebPortalInteraction()
                                }
                            },
                            onClose = {
                                if (url.contains("geliyor.ir", ignoreCase = true)) {
                                    siteAccountViewModel.syncAfterWebPortalInteraction()
                                }
                                navController.popBackStack()
                            },
                        )
                    }

                    composable(
                        route = "learning?deck={deck}&tab={tab}",
                        arguments = listOf(
                            navArgument("deck") {
                                type = NavType.StringType
                                defaultValue = "tarot"
                            },
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            },
                        ),
                    ) { entry ->
                        val deck = entry.arguments?.getString("deck")
                        val tab = entry.arguments?.getInt("tab") ?: 0
                        LearningHubScreen(
                            initialDeckId = deck,
                            initialTab = tab,
                            completedFlashcardSets = localPrefs.completedFlashcardQuizzes,
                            onMarkFlashcardQuizCompleted = { setKey -> viewModel.markFlashcardQuizCompleted(setKey) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        route = "flashcards?deck={deck}",
                        arguments = listOf(
                            navArgument("deck") {
                                type = NavType.StringType
                                defaultValue = "tarot"
                            },
                        ),
                    ) { entry ->
                        val deck = entry.arguments?.getString("deck")
                        LearningHubScreen(
                            initialDeckId = deck,
                            initialTab = 3,
                            completedFlashcardSets = localPrefs.completedFlashcardQuizzes,
                            onMarkFlashcardQuizCompleted = { setKey -> viewModel.markFlashcardQuizCompleted(setKey) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable("abjad") {
                        AbjadCalculatorScreen(
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable("saad_nahs") {
                        SaadNahsScreen(
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable("contact") {
                        ContactScreen(
                            onOpenWebPage = ::openWebPage,
                            onFeedbackMessage = viewModel::showInfoMessage,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
