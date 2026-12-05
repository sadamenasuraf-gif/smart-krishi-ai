package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.KrishiRoutes
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.CropPlannerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PestAlertScreen
import com.example.ui.screens.PlantDoctorScreen
import com.example.ui.screens.ProfitCalculatorScreen
import com.example.ui.screens.SettingsAboutScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.KrishiBondhuTheme
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PlantDoctorViewModel

private data class BottomNavItem(
    val labelBn: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_NAV_ITEMS = listOf(
    BottomNavItem("হোম", KrishiRoutes.HOME, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavItem("ডাক্তার", KrishiRoutes.PLANT_DOCTOR, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt, "nav_doctor"),
    BottomNavItem("আবহাওয়া", KrishiRoutes.WEATHER, Icons.Filled.WbSunny, Icons.Outlined.WbSunny, "nav_weather"),
    BottomNavItem("এআই চ্যাট", KrishiRoutes.AI_CHAT, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
    BottomNavItem("টুলস", KrishiRoutes.TOOLS_HUB, Icons.Filled.GridView, Icons.Outlined.GridView, "nav_tools")
)

@Composable
fun KrishiApp(
    mainViewModel: MainViewModel = viewModel(),
    plantDoctorViewModel: PlantDoctorViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel()
) {
    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val weatherState by mainViewModel.weatherState.collectAsStateWithLifecycle()
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val diagnosesHistory by mainViewModel.diagnosesHistory.collectAsStateWithLifecycle()
    val profitHistory by mainViewModel.profitHistory.collectAsStateWithLifecycle()
    val cropPlans by mainViewModel.cropPlans.collectAsStateWithLifecycle()

    var pendingAiChatPrompt by remember { mutableStateOf<String?>(null) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: KrishiRoutes.HOME

    val showTopLevelNav = currentRoute in setOf(
        KrishiRoutes.HOME,
        KrishiRoutes.PLANT_DOCTOR,
        KrishiRoutes.WEATHER,
        KrishiRoutes.AI_CHAT,
        KrishiRoutes.TOOLS_HUB
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openAiChatWithPrompt(prompt: String) {
        pendingAiChatPrompt = prompt
        navigateTopLevel(KrishiRoutes.AI_CHAT)
    }

    KrishiBondhuTheme(darkTheme = preferences.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useNavigationRail) {
                        NavigationBar {
                            TOP_NAV_ITEMS.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.labelBn
                                        )
                                    },
                                    label = { Text(item.labelBn, maxLines = 1) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelNav && useNavigationRail) {
                        NavigationRail {
                            TOP_NAV_ITEMS.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.labelBn
                                        )
                                    },
                                    label = { Text(item.labelBn, maxLines = 1) },
                                    modifier = Modifier.testTag("${item.testTag}_rail")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = KrishiRoutes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(KrishiRoutes.HOME) {
                            HomeScreen(
                                preferences = preferences,
                                weatherState = weatherState,
                                isOnline = isOnline,
                                diagnosesCount = diagnosesHistory.size,
                                plansCount = cropPlans.size,
                                onNavigate = { route ->
                                    if (route in TOP_NAV_ITEMS.map { it.route }) {
                                        navigateTopLevel(route)
                                    } else {
                                        navController.navigate(route)
                                    }
                                }
                            )
                        }

                        composable(KrishiRoutes.PLANT_DOCTOR) {
                            PlantDoctorScreen(
                                viewModel = plantDoctorViewModel,
                                isOnline = isOnline,
                                onAskFollowUpInChat = { prompt -> openAiChatWithPrompt(prompt) }
                            )
                        }

                        composable(KrishiRoutes.WEATHER) {
                            WeatherScreen(
                                selectedDistrictId = preferences.selectedDistrictId,
                                weatherState = weatherState,
                                isOnline = isOnline,
                                onSelectDistrict = { mainViewModel.selectDistrict(it) },
                                onRefresh = { mainViewModel.refreshCurrentWeather() }
                            )
                        }

                        composable(KrishiRoutes.AI_CHAT) {
                            AiChatScreen(
                                viewModel = chatViewModel,
                                isOnline = isOnline,
                                initialPrompt = pendingAiChatPrompt,
                                onInitialPromptConsumed = { pendingAiChatPrompt = null }
                            )
                        }

                        composable(KrishiRoutes.TOOLS_HUB) {
                            ToolsHubScreen(
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable(KrishiRoutes.PROFIT_CALCULATOR) {
                            ProfitCalculatorScreen(
                                defaultLandUnitBn = preferences.defaultLandUnitBn,
                                onSaveCalculation = { crop, land, unit, seed, fert, labor, other, income, onSaved ->
                                    mainViewModel.saveProfitRecord(
                                        cropNameBn = crop,
                                        landSize = land,
                                        landUnitBn = unit,
                                        seedCost = seed,
                                        fertilizerCost = fert,
                                        laborCost = labor,
                                        otherCost = other,
                                        expectedIncome = income,
                                        onSaved = onSaved
                                    )
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(KrishiRoutes.PEST_ALERT) {
                            PestAlertScreen(
                                onAskAiAboutPest = { prompt -> openAiChatWithPrompt(prompt) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(KrishiRoutes.CROP_PLANNER) {
                            CropPlannerScreen(
                                plans = cropPlans,
                                onCreatePlan = { crop, dateMillis, notes ->
                                    mainViewModel.createCropPlan(crop, dateMillis, notes)
                                },
                                onToggleMilestone = { id, done ->
                                    mainViewModel.toggleMilestone(id, done)
                                },
                                onDeletePlan = { id ->
                                    mainViewModel.deleteCropPlan(id)
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(KrishiRoutes.HISTORY) {
                            HistoryScreen(
                                diagnoses = diagnosesHistory,
                                profitCalculations = profitHistory,
                                cropPlans = cropPlans,
                                onDeleteDiagnosis = { mainViewModel.deleteDiagnosis(it) },
                                onDeleteProfit = { mainViewModel.deleteProfitRecord(it) },
                                onDeletePlan = { mainViewModel.deleteCropPlan(it) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable(KrishiRoutes.SETTINGS_ABOUT) {
                            SettingsAboutScreen(
                                preferences = preferences,
                                onSelectDistrict = { mainViewModel.selectDistrict(it) },
                                onSelectLandUnit = { mainViewModel.setDefaultLandUnit(it) },
                                onToggleDarkTheme = { mainViewModel.setDarkTheme(it) },
                                onSaveFarmerName = { mainViewModel.setFarmerName(it) },
                                onClearAllHistory = { mainViewModel.clearAllHistory() },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
