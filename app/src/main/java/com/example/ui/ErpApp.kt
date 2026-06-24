package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErpApp(viewModel: ErpViewModel) {
    val currentScreen = viewModel.currentScreen
    val toastMessage = viewModel.toastMessage

    val activeAlerts by viewModel.activeAlerts.collectAsState()
    var showAlertsDialog by remember { mutableStateOf(false) }

    val hasStockAlert = remember(activeAlerts) {
        activeAlerts.any { it.type == AlertType.STOCK_CRITICAL }
    }
    val hasOrderAlert = remember(activeAlerts) {
        activeAlerts.any { it.type == AlertType.ORDER_DEADLINE }
    }
    val hasRequirementAlert = remember(activeAlerts) {
        activeAlerts.any { it.type == AlertType.REQUIREMENT_DELAYED }
    }

    fun hasScreenAlert(screen: Screen): Boolean {
        return when (screen) {
            Screen.ESTOQUE -> hasStockAlert
            Screen.PEDIDOS -> hasOrderAlert
            Screen.NECESSIDADE -> hasRequirementAlert
            else -> false
        }
    }

    // Auto-dismiss toast
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3000)
            viewModel.dismissToast()
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(DarkBg)) {
        val isWide = maxWidth > 720.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isWide,
            drawerContent = {
                if (!isWide) {
                    ModalDrawerSheet(
                        drawerContainerColor = DarkPanel,
                        modifier = Modifier.width(280.dp).fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DarkPanel)
                                .padding(vertical = 12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Header of Drawer
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(AccentPrimary, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "IE",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "IndustrialERP",
                                    color = TextLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // List of all Screens in Drawer
                            Screen.values().forEach { screen ->
                                val isActive = screen == currentScreen
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.currentScreen = screen
                                            scope.launch { drawerState.close() }
                                        }
                                        .background(if (isActive) AccentSoft else Color.Transparent)
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = screen.icon,
                                        color = if (isActive) AccentPrimary else TextMuted,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = screen.title,
                                        color = if (isActive) AccentPrimary else TextMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (hasScreenAlert(screen)) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(DangerRed, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "!",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Sidebar Navigation (Only for wider screens like tablets/landscape)
                if (isWide) {
                    SidebarNavigation(
                        currentScreen = currentScreen,
                        activeAlerts = activeAlerts,
                        onNavigate = { viewModel.currentScreen = it }
                    )
                }

                // Main Content Area
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Top Custom Header Bar
                    TopBar(
                        title = currentScreen.title,
                        activeAlertsCount = activeAlerts.size,
                        onAlertClick = { showAlertsDialog = true },
                        onMenuClick = if (!isWide) { { scope.launch { drawerState.open() } } } else null
                    )

                    // Selected Tab Composable Display
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (currentScreen) {
                            Screen.DASHBOARD -> DashboardScreen(viewModel)
                            Screen.PRODUTOS -> ProductsScreen(viewModel)
                            Screen.ESTRUTURAS -> BomScreen(viewModel)
                            Screen.PEDIDOS -> SalesOrdersScreen(viewModel)
                            Screen.FORNECEDORES -> FornecedoresScreen(viewModel)
                            Screen.NECESSIDADE -> NecessidadeScreen(viewModel)
                            Screen.COMPRAS -> ComprasScreen(viewModel)
                            Screen.NOTAS -> NotasScreen(viewModel)
                            Screen.NF_SAIDA -> NfSaidaScreen(viewModel)
                            Screen.ESTOQUE -> EstoqueScreen(viewModel)
                            Screen.FINANCEIRO -> FinanceiroScreen(viewModel)
                            Screen.CONFIG_SHORTCUTS -> ConfigShortcutsScreen(viewModel)
                            Screen.IMPORT_EXPORT -> ImportExportScreen(viewModel)
                        }
                    }

                    // Bottom Navigation Bar (Only for compact phone views)
                    if (!isWide) {
                        val bottomShortcuts by viewModel.bottomBarShortcuts.collectAsState()
                        PhoneNavigationBar(
                            currentScreen = currentScreen,
                            shortcuts = bottomShortcuts,
                            onNavigate = { viewModel.currentScreen = it },
                            onMaisClick = { scope.launch { drawerState.open() } }
                        )
                    }
                }
            }
        }

        if (showAlertsDialog) {
            AlertsDetailDialog(
                activeAlerts = activeAlerts,
                onDismiss = { showAlertsDialog = false },
                onAlertClick = { alert ->
                    viewModel.triggerAlertEdit(alert)
                    showAlertsDialog = false
                }
            )
        }

        // Custom Floating Toast Alert
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
        ) {
            toastMessage?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                    border = BorderStroke(1.dp, AccentPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TopBar(title: String, activeAlertsCount: Int, onAlertClick: () -> Unit, onMenuClick: (() -> Unit)? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = DarkPanel,
            modifier = Modifier.fillMaxWidth().height(55.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize().padding(horizontal = if (onMenuClick != null) 12.dp else 24.dp)
            ) {
                if (onMenuClick != null) {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = TextLight
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextLight
                )

                Spacer(modifier = Modifier.weight(1f))

                if (activeAlertsCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .clickable { onAlertClick() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerta",
                            tint = DangerRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (activeAlertsCount == 1) "1 Alerta" else "$activeAlertsCount Alertas ⚠️",
                            color = DangerRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (onMenuClick == null) {
                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "IndustrialERP v2.1",
                        fontSize = 11.sp,
                        color = TextDark,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
        HorizontalDivider(color = DarkBorder)
    }
}

@Composable
fun SidebarNavigation(
    currentScreen: Screen,
    activeAlerts: List<ErpAlert>,
    onNavigate: (Screen) -> Unit
) {
    val hasStockAlert = remember(activeAlerts) { activeAlerts.any { it.type == AlertType.STOCK_CRITICAL } }
    val hasOrderAlert = remember(activeAlerts) { activeAlerts.any { it.type == AlertType.ORDER_DEADLINE } }
    val hasRequirementAlert = remember(activeAlerts) { activeAlerts.any { it.type == AlertType.REQUIREMENT_DELAYED } }

    fun hasScreenAlert(screen: Screen): Boolean {
        return when (screen) {
            Screen.ESTOQUE -> hasStockAlert
            Screen.PEDIDOS -> hasOrderAlert
            Screen.NECESSIDADE -> hasRequirementAlert
            else -> false
        }
    }

    Surface(
        color = DarkPanel,
        modifier = Modifier.width(230.dp).fillMaxHeight(),
        border = BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Logo Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(AccentPrimary, AccentSecondary)
                            ),
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "IE",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "IndustrialERP",
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = DarkBorder
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Navigation Links
            Screen.values().forEach { screen ->
                val isActive = screen == currentScreen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                        .background(
                            if (isActive) AccentPrimary.copy(alpha = 0.12f) else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isActive) AccentPrimary.copy(alpha = 0.3f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onNavigate(screen) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = screen.icon,
                            color = if (isActive) AccentPrimary else TextMuted,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = screen.title,
                            color = if (isActive) TextLight else TextMuted,
                            fontSize = 12.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )

                        if (hasScreenAlert(screen)) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(DangerRed, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "!",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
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
fun PhoneNavigationBar(
    currentScreen: Screen,
    shortcuts: List<Screen>,
    onNavigate: (Screen) -> Unit,
    onMaisClick: () -> Unit
) {
    val isMaisActive = currentScreen !in shortcuts

    NavigationBar(
        containerColor = DarkPanel,
        tonalElevation = 8.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        shortcuts.forEach { screen ->
            val isActive = screen == currentScreen
            NavigationBarItem(
                selected = isActive,
                onClick = { onNavigate(screen) },
                icon = {
                    Text(
                        text = screen.icon,
                        color = if (isActive) AccentPrimary else TextMuted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                label = {
                    Text(
                        text = screen.shortTitle,
                        fontSize = 10.sp,
                        color = if (isActive) AccentPrimary else TextMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = AccentSoft
                )
            )
        }

        NavigationBarItem(
            selected = isMaisActive,
            onClick = onMaisClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Mais",
                    tint = if (isMaisActive) AccentPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            },
            label = {
                Text(
                    text = "Mais",
                    fontSize = 10.sp,
                    color = if (isMaisActive) AccentPrimary else TextMuted
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = AccentSoft
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsDetailDialog(
    activeAlerts: List<ErpAlert>,
    onDismiss: () -> Unit,
    onAlertClick: (ErpAlert) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .padding(16.dp),
        content = {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkPanel2),
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alertas",
                            tint = DangerRed,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Avisos de Alertas Ativos ⚠️",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fechar",
                                tint = TextMuted
                            )
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Alerts List (Scrollable)
                    Column(
                        modifier = Modifier
                            .heightIn(max = 350.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        activeAlerts.forEach { alert ->
                            val alertColor = when (alert.type) {
                                AlertType.STOCK_CRITICAL -> DangerRed
                                AlertType.ORDER_DEADLINE -> WarningYellow
                                AlertType.REQUIREMENT_DELAYED -> Color(0xFFF57C00)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(alertColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                    .border(BorderStroke(1.dp, alertColor.copy(alpha = 0.2f)), RoundedCornerShape(8.dp))
                                    .clickable {
                                        onAlertClick(alert)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (alert.type) {
                                        AlertType.STOCK_CRITICAL -> "📊"
                                        AlertType.ORDER_DEADLINE -> "📋"
                                        AlertType.REQUIREMENT_DELAYED -> "📦"
                                    },
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alert.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = alert.description,
                                        color = TextLight,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Clique para editar ou ajustar o item agora ➔",
                                        color = alertColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Fechar", color = AccentPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    )
}
