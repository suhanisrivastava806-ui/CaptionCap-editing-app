package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.SubtitleStyleCatalog
import com.example.model.StudioDestination
import com.example.ui.screens.AiCreatorStudioScreen
import com.example.ui.screens.AllFeaturesScreen
import com.example.ui.screens.CaptionsStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageEditorScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.CaptionCutTheme
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioCrimson
import com.example.ui.theme.StudioElectricBlue
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextSecondary
import com.example.viewmodel.StudioViewModel

const val ROUTE_HOME = "home"
const val ROUTE_CAPTIONS = "captions"
const val ROUTE_VIDEO_EDIT = "video_edit"
const val ROUTE_IMAGE_EDIT = "image_edit"
const val ROUTE_AI_STUDIO = "ai_studio"
const val ROUTE_ALL_FEATURES = "all_features"

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CaptionCutTheme {
                CaptionCutApp()
            }
        }
    }
}

@Composable
fun CaptionCutApp(
    studioViewModel: StudioViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            studioViewModel.clearStatusBanner()
        }
    }

    val navigateToDestination: (StudioDestination) -> Unit = { dest ->
        val route = when (dest) {
            StudioDestination.HOME -> ROUTE_HOME
            StudioDestination.CAPTIONS -> ROUTE_CAPTIONS
            StudioDestination.VIDEO_EDIT -> ROUTE_VIDEO_EDIT
            StudioDestination.IMAGE_EDIT -> ROUTE_IMAGE_EDIT
            StudioDestination.AI_STUDIO -> ROUTE_AI_STUDIO
            StudioDestination.ALL_FEATURES -> ROUTE_ALL_FEATURES
        }
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true
        }
    }

    val bottomItems = remember {
        listOf(
            BottomNavItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavItem(ROUTE_CAPTIONS, "Captions", Icons.Filled.ClosedCaption, Icons.Outlined.ClosedCaption),
            BottomNavItem(ROUTE_VIDEO_EDIT, "Editor", Icons.Filled.MovieFilter, Icons.Outlined.MovieFilter),
            BottomNavItem(ROUTE_AI_STUDIO, "AI Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            BottomNavItem(ROUTE_ALL_FEATURES, "2000+ Tools", Icons.Filled.Apps, Icons.Outlined.Apps)
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        containerColor = StudioBackground,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = StudioSurface,
                contentColor = Color.White,
                windowInsets = WindowInsets.navigationBars
            ) {
                bottomItems.forEach { item ->
                    val selected = currentRoute == item.route ||
                        (item.route == ROUTE_VIDEO_EDIT && currentRoute == ROUTE_IMAGE_EDIT)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(ROUTE_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = if (item.route == ROUTE_CAPTIONS) StudioCrimson else StudioElectricBlue,
                            unselectedIconColor = StudioTextSecondary,
                            unselectedTextColor = StudioTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_${item.route}")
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
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onOpenHeroTool = { tool ->
                            tool.aiToolMode?.let { studioViewModel.setAiMode(it) }
                            navigateToDestination(tool.destination)
                        },
                        onOpenAllFeatures = { navigateToDestination(StudioDestination.ALL_FEATURES) },
                        onFeatureClick = { feature ->
                            val dest = studioViewModel.applyFeature(feature)
                            navigateToDestination(dest)
                        },
                        onSearchChange = { studioViewModel.updateFeatureSearch(it) },
                        onSelectCategory = { studioViewModel.selectFeatureCategory(it) },
                        onOpenCaptionsWithStyleIndex = { idx ->
                            SubtitleStyleCatalog.allStyles.getOrNull(idx)?.let {
                                studioViewModel.selectSubtitleStyle(it)
                            }
                            navigateToDestination(StudioDestination.CAPTIONS)
                        }
                    )
                }

                composable(ROUTE_CAPTIONS) {
                    CaptionsStudioScreen(
                        uiState = uiState,
                        viewModel = studioViewModel
                    )
                }

                composable(ROUTE_VIDEO_EDIT) {
                    VideoEditorScreen(
                        uiState = uiState,
                        viewModel = studioViewModel,
                        onOpenCaptions = { navigateToDestination(StudioDestination.CAPTIONS) }
                    )
                }

                composable(ROUTE_IMAGE_EDIT) {
                    ImageEditorScreen(
                        uiState = uiState,
                        viewModel = studioViewModel
                    )
                }

                composable(ROUTE_AI_STUDIO) {
                    AiCreatorStudioScreen(
                        uiState = uiState,
                        viewModel = studioViewModel,
                        onOpenCaptions = { navigateToDestination(StudioDestination.CAPTIONS) },
                        onOpenImageEdit = { navigateToDestination(StudioDestination.IMAGE_EDIT) }
                    )
                }

                composable(ROUTE_ALL_FEATURES) {
                    AllFeaturesScreen(
                        uiState = uiState,
                        onSearchChange = { studioViewModel.updateFeatureSearch(it) },
                        onSelectCategory = { studioViewModel.selectFeatureCategory(it) },
                        onFeatureClick = { feature ->
                            val dest = studioViewModel.applyFeature(feature)
                            navigateToDestination(dest)
                        },
                        onToggleFavorite = { id -> studioViewModel.toggleFavoriteFeature(id) }
                    )
                }
            }
        }
    }
}
