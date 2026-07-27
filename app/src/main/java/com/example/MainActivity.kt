package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.MainViewModel
import com.example.ui.components.OnboardingDialog
import com.example.ui.components.SaveIndicator
import com.example.ui.components.SplashScreenAnimation
import com.example.ui.screens.*
import com.example.ui.theme.FreshEmerald
import com.example.ui.theme.NutriFeiraTheme

enum class NavigationTab(val label: String, val icon: ImageVector) {
    HOME("Painel", Icons.Default.Home),
    FEIRA("Feira", Icons.Default.ShoppingCart),
    CARDAPIO("Cardápio", Icons.Default.RestaurantMenu),
    AGUA("Água", Icons.Default.WaterDrop),
    PERFIL("Perfil", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val profile by viewModel.userProfile.collectAsState()
            val isSplashVisible by viewModel.isSplashScreenVisible.collectAsState()
            val isSaveIndicatorVisible by viewModel.showSavedIndicator.collectAsState()

            var currentTab by remember { mutableStateOf(NavigationTab.HOME) }

            // Emergency auto-save when user minimizes app, switches tab or closes activity
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        viewModel.emergencySave()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            NutriFeiraTheme(darkTheme = profile.isDarkMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isSplashVisible) {
                        SplashScreenAnimation()
                    } else {
                        if (!profile.isOnboarded) {
                            OnboardingDialog(
                                onComplete = { name, weight, height ->
                                    viewModel.saveOnboardingProfile(name, weight, height)
                                }
                            )
                        }

                        Scaffold(
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 8.dp
                                ) {
                                    NavigationTab.values().forEach { tab ->
                                        NavigationBarItem(
                                            selected = (currentTab == tab),
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = FreshEmerald,
                                                selectedTextColor = FreshEmerald,
                                                indicatorColor = FreshEmerald.copy(alpha = 0.15f)
                                            )
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentTab) {
                                    NavigationTab.HOME -> HomeScreen(
                                        viewModel = viewModel,
                                        onNavigateToGrocery = { currentTab = NavigationTab.FEIRA },
                                        onNavigateToWater = { currentTab = NavigationTab.AGUA },
                                        onNavigateToMeals = { currentTab = NavigationTab.CARDAPIO },
                                        onNavigateToProfile = { currentTab = NavigationTab.PERFIL }
                                    )
                                    NavigationTab.FEIRA -> GroceryScreen(viewModel = viewModel)
                                    NavigationTab.CARDAPIO -> MealPlanScreen(viewModel = viewModel)
                                    NavigationTab.AGUA -> WaterScreen(viewModel = viewModel)
                                    NavigationTab.PERFIL -> ProfileScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }

                    // Emergency / Real-time Save Floating Badge Indicator (Top Right Corner)
                    SaveIndicator(
                        isVisible = isSaveIndicatorVisible,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 48.dp, end = 16.dp)
                    )
                }
            }
        }
    }
}
