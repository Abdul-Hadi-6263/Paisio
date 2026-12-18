package com.paisatrack.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.paisatrack.app.domain.model.TransactionItem
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.ui.BudgetViewModel
import com.paisatrack.app.ui.analytics.AnalyticsScreen
import com.paisatrack.app.ui.bills.BillsScreen
import com.paisatrack.app.ui.components.AddTransactionBottomSheet
import com.paisatrack.app.ui.dashboard.DashboardScreen
import com.paisatrack.app.ui.goals.GoalsAndDebtsScreen
import com.paisatrack.app.ui.onboarding.OnboardingScreen
import com.paisatrack.app.ui.settings.SettingsScreen
import com.paisatrack.app.ui.theme.PaisaTrackTheme
import com.paisatrack.app.ui.transactions.TransactionsScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val BILLS = "bills"
    const val ANALYTICS = "analytics"
    const val GOALS = "goals"
    const val SETTINGS = "settings"
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private var deepLinkAction by mutableStateOf<Pair<String, TransactionType?>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        parseDeepLink(intent)

        setContent {
            val viewModel: BudgetViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            var isUnlocked by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(state.isReady, state.preferences.biometricLockEnabled) {
                if (!state.isReady) return@LaunchedEffect
                if (!state.preferences.biometricLockEnabled) {
                    isUnlocked = true
                } else if (!isUnlocked && !showSplash) {
                    promptBiometric { ok -> if (ok) isUnlocked = true }
                }
            }

            PaisaTrackTheme(
                themeMode = state.preferences.themeMode,
                dynamicColor = state.preferences.dynamicColor
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when {
                        showSplash -> {
                            com.paisatrack.app.ui.components.PaisioSplashScreen(
                                onFinished = { showSplash = false }
                            )
                        }
                        !state.isReady -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        state.preferences.biometricLockEnabled && !isUnlocked -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("Paisio is Locked", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { promptBiometric { ok -> if (ok) isUnlocked = true } }) {
                                    Text("Unlock")
                                }
                            }
                        }
                        !state.preferences.onboardingCompleted -> {
                            OnboardingScreen(
                                onComplete = { currency, startDay, freq, pyfEnabled, pyfPct, bcEnabled, romanUrdu ->
                                    viewModel.completeOnboarding(
                                        currencyCode = currency,
                                        cycleStartDay = startDay,
                                        cycleFrequency = freq,
                                        payYourselfFirstEnabled = pyfEnabled,
                                        payYourselfFirstPercent = pyfPct,
                                        committeeEnabled = bcEnabled,
                                        romanUrduEnabled = romanUrdu
                                    )
                                }
                            )
                        }
                        else -> {
                            PaisaTrackMainScaffold(
                                state = state,
                                viewModel = viewModel,
                                deepLink = deepLinkAction,
                                onConsumeDeepLink = { deepLinkAction = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        parseDeepLink(intent)
    }

    private fun parseDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != "paisatrack" || data.host != "action") return
        when (data.path) {
            "/add" -> {
                val typeParam = data.getQueryParameter("type")
                val txType = typeParam?.let { runCatching { TransactionType.valueOf(it) }.getOrNull() }
                    ?: TransactionType.DAILY_EXPENSE
                deepLinkAction = "add" to txType
            }
            "/bills" -> deepLinkAction = "bills" to null
        }
    }

    private fun promptBiometric(onResult: (Boolean) -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            onResult(true)
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onResult(true)
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Paisio")
            .setSubtitle("Verify to view your budget")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}

@Composable
private fun PaisaTrackMainScaffold(
    state: com.paisatrack.app.ui.MainUiState,
    viewModel: BudgetViewModel,
    deepLink: Pair<String, TransactionType?>?,
    onConsumeDeepLink: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.DAILY_EXPENSE) }
    var editingItem by remember { mutableStateOf<TransactionItem?>(null) }

    LaunchedEffect(deepLink) {
        deepLink ?: return@LaunchedEffect
        when (deepLink.first) {
            "add" -> {
                editingItem = null
                sheetInitialType = deepLink.second ?: TransactionType.DAILY_EXPENSE
                showAddSheet = true
            }
            "bills" -> navController.navigate(Routes.BILLS) { launchSingleTop = true }
        }
        onConsumeDeepLink()
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val tabs = listOf(
        NavTab(Routes.HOME, "Home", Icons.Rounded.Home),
        NavTab(Routes.HISTORY, "History", Icons.AutoMirrored.Rounded.ReceiptLong),
        NavTab(Routes.BILLS, "Bills", Icons.Rounded.EventRepeat),
        NavTab(Routes.ANALYTICS, "Insights", Icons.Rounded.PieChart)
    )
    val showChrome = currentRoute in tabs.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showChrome) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val leftTabs = tabs.take(2)
                        val rightTabs = tabs.drop(2)

                        leftTabs.forEach { tab ->
                            BottomNavTabItem(
                                tab = tab,
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .offset(y = (-8).dp)
                                .size(52.dp)
                                .background(
                                    color = com.paisatrack.app.ui.theme.PrimaryBlue,
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    editingItem = null
                                    sheetInitialType = TransactionType.DAILY_EXPENSE
                                    showAddSheet = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Quick Add",
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        rightTabs.forEach { tab ->
                            BottomNavTabItem(
                                tab = tab,
                                selected = currentRoute == tab.route,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            NavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    DashboardScreen(
                        state = state,
                        onPrevMonth = { viewModel.shiftMonth(-1) },
                        onNextMonth = { viewModel.shiftMonth(1) },
                        onQuickAddExpense = {
                            editingItem = null
                            sheetInitialType = TransactionType.DAILY_EXPENSE
                            showAddSheet = true
                        },
                        onQuickAddIncome = {
                            editingItem = null
                            sheetInitialType = TransactionType.INCOME
                            showAddSheet = true
                        },
                        onEditTransaction = {
                            editingItem = it
                            showAddSheet = true
                        },
                        onDeleteTransaction = { tx ->
                            viewModel.deleteTransaction(tx)
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "Deleted ${tx.categoryName}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) viewModel.undoLastDelete()
                            }
                        },
                        onOpenAllTransactions = { navController.navigate(Routes.HISTORY) },
                        onOpenBills = { navController.navigate(Routes.BILLS) },
                        onOpenGoals = { navController.navigate(Routes.GOALS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                    )
                }
                composable(Routes.HISTORY) {
                    TransactionsScreen(
                        state = state,
                        onEditTransaction = {
                            editingItem = it
                            showAddSheet = true
                        },
                        onDeleteTransaction = { tx ->
                            viewModel.deleteTransaction(tx)
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "Deleted ${tx.categoryName}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) viewModel.undoLastDelete()
                            }
                        }
                    )
                }
                composable(Routes.BILLS) {
                    BillsScreen(
                        state = state,
                        onTogglePaid = { viewModel.toggleBillPaid(it) },
                        onSaveBill = { viewModel.saveRecurringBill(it) },
                        onDeleteBill = { viewModel.deleteRecurringBill(it) }
                    )
                }
                composable(Routes.ANALYTICS) {
                    AnalyticsScreen(state = state)
                }
                composable(Routes.GOALS) {
                    GoalsAndDebtsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveGoal = { viewModel.saveSavingsGoal(it) },
                        onContributeGoal = { gId, amt, wId -> viewModel.contributeToGoal(gId, amt, wId) },
                        onDeleteGoal = { viewModel.deleteSavingsGoal(it) },
                        onSaveCommittee = { viewModel.saveCommittee(it) },
                        onPayCommitteeMonth = { viewModel.payCommitteeMonth(it) },
                        onToggleCommitteePayout = { viewModel.toggleCommitteePayout(it) },
                        onDeleteCommittee = { viewModel.deleteCommittee(it) },
                        onSaveDebt = { viewModel.saveDebt(it) },
                        onRecordRepayment = { dId, amt -> viewModel.recordDebtRepayment(dId, amt) },
                        onDeleteDebt = { viewModel.deleteDebt(it) }
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onUpdateCurrency = { viewModel.updateCurrency(it) },
                        onUpdateCycleDay = { viewModel.updateCycleStartDay(it) },
                        onUpdateCycleFrequency = { viewModel.updateCycleFrequency(it) },
                        onUpdateTheme = { viewModel.updateThemeMode(it) },
                        onToggleDynamicColor = { viewModel.updateDynamicColor(it) },
                        onToggleBiometric = { viewModel.updateBiometricLock(it) },
                        onToggleDailyReminder = { viewModel.updateDailyReminder(it) },
                        onUpdatePayYourselfFirst = { enabled, pct -> viewModel.updatePayYourselfFirst(enabled, pct) },
                        onToggleCommittee = { viewModel.updateCommitteeEnabled(it) },
                        onToggleRomanUrdu = { viewModel.updateRomanUrduEnabled(it) },
                        onSaveWallet = { viewModel.saveWallet(it) },
                        onSaveCategory = { viewModel.saveCategory(it) },
                        onExportJson = {
                            scope.launch {
                                val intent = viewModel.createJsonBackupIntent()
                                context.startActivity(Intent.createChooser(intent, "Share JSON Backup"))
                            }
                        },
                        onExportCsv = {
                            scope.launch {
                                val intent = viewModel.createCsvExportIntent()
                                context.startActivity(Intent.createChooser(intent, "Share CSV Export"))
                            }
                        },
                        onRestoreJson = { viewModel.restoreFromUri(it) }
                    )
                }
            }
        }
    }

    state.pendingSplit?.let { split ->
        val amountText = com.paisatrack.app.core.currency.CurrencyFormatter.format(
            split.suggestedAmountMinor,
            state.preferences.currencyCode
        )
        AlertDialog(
            onDismissRequest = { viewModel.dismissIncomeSplit() },
            title = { Text("Pay Yourself First") },
            text = {
                Text("Move ${split.percent}% ($amountText) to your Emergency Fund before spending starts?")
            },
            confirmButton = {
                Button(onClick = { viewModel.confirmIncomeSplit() }) {
                    Text("Save Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissIncomeSplit() }) {
                    Text("Skip")
                }
            }
        )
    }

    if (showAddSheet) {
        AddTransactionBottomSheet(
            currencyCode = state.preferences.currencyCode,
            wallets = state.wallets,
            categories = state.categories,
            templates = state.quickTemplates,
            initialType = sheetInitialType,
            editingItem = editingItem,
            onDismiss = {
                showAddSheet = false
                editingItem = null
            },
            onSave = { item ->
                viewModel.saveTransaction(item)
                showAddSheet = false
                editingItem = null
            }
        )
    }
}

@Composable
private fun BottomNavTabItem(
    tab: NavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = com.paisatrack.app.ui.theme.PrimaryBlue
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = if (selected) activeColor else mutedColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) activeColor else mutedColor
        )
    }
}
