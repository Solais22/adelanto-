package com.amaranto.app.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.amaranto.app.BuildConfig
import com.amaranto.core.designsystem.components.LocalBottomBarPadding
import com.amaranto.core.designsystem.motion.LocalScreenVisibilityScope
import com.amaranto.core.designsystem.motion.fadeSpec
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.MotionTokens
import com.amaranto.core.ui.MainDestination
import com.amaranto.feature.editor.DocumentIdArgument
import com.amaranto.feature.editor.EditorScreen
import com.amaranto.feature.home.HomeScreen
import com.amaranto.feature.library.LibraryScreen
import com.amaranto.feature.settings.AboutScreen
import com.amaranto.feature.settings.AppearanceScreen
import com.amaranto.feature.settings.EditingScreen
import com.amaranto.feature.settings.PendingSection
import com.amaranto.feature.settings.SettingsScreen
import com.amaranto.feature.settings.StageNoticeScreen
import com.amaranto.feature.settings.motionLabScreen
import com.amaranto.feature.templates.TemplatesScreen
import kotlin.math.roundToInt

/**
 * Grafo de navegación. [bottomPadding] dice cuánto espacio deja libre cada ruta para
 * las barras flotantes.
 */
@Composable
internal fun AmarantoNavHost(
    navController: NavHostController,
    bottomPadding: (route: String) -> Dp,
    onDocumentOpened: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = LocalGlassSettings.current
    val openDocument: (String, String) -> Unit = { id, origin ->
        onDocumentOpened(id)
        navController.openDocument(id, origin)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.Home,
        modifier = modifier,
        enterTransition = {
            fadeIn(settings.fadeSpec()) +
                scaleIn(settings.motionSpring(), initialScale = MotionTokens.ForwardScale)
        },
        exitTransition = { fadeOut(settings.fadeSpec()) },
        popEnterTransition = { fadeIn(settings.fadeSpec()) },
        popExitTransition = {
            fadeOut(settings.fadeSpec()) +
                scaleOut(settings.motionSpring(), targetScale = MotionTokens.ForwardScale)
        },
        // Atrás predictivo: la pantalla que se va se encoge y se desliza con el gesto.
        predictivePopEnterTransition = { fadeIn(settings.fadeSpec()) },
        predictivePopExitTransition = {
            scaleOut(settings.motionSpring(), targetScale = MotionTokens.PredictiveExitScale) +
                slideOutHorizontally(
                    settings.motionSpring(visibilityThreshold = IntOffset.VisibilityThreshold),
                ) { width -> (width * MotionTokens.PredictiveSlideFraction).roundToInt() } +
                fadeOut(settings.fadeSpec())
        },
    ) {
        screen(Routes.Home, bottomPadding) {
            HomeScreen(
                onOpenDocument = openDocument,
                onOpenLibrary = { navController.openTab(MainDestination.Library) },
                onOpenTemplates = { navController.openTab(MainDestination.Templates) },
                onOpenSettings = { navController.openTab(MainDestination.Settings) },
            )
        }
        screen(Routes.Library, bottomPadding) { LibraryScreen(onOpenDocument = openDocument) }
        screen(Routes.Templates, bottomPadding) { TemplatesScreen(onOpenDocument = openDocument) }
        settingsGraph(navController, bottomPadding)
        editor(navController, bottomPadding)
    }
}

private fun NavGraphBuilder.settingsGraph(
    navController: NavHostController,
    bottomPadding: (route: String) -> Dp,
) {
    val lab = motionLabScreen()
    fun open(route: String) = navController.navigate(route) { launchSingleTop = true }

    screen(Routes.Settings, bottomPadding) {
        SettingsScreen(
            onOpenAppearance = { open(Routes.Appearance) },
            onOpenEditing = { open(Routes.Editing) },
            onOpenSaving = { open(Routes.Saving) },
            onOpenBackup = { open(Routes.Backup) },
            onOpenLogs = { open(Routes.Logs) },
            onOpenAbout = { open(Routes.About) },
            onOpenLab = if (lab != null) {
                { open(Routes.Lab) }
            } else {
                null
            },
        )
    }
    screen(Routes.Appearance, bottomPadding) {
        AppearanceScreen(onBack = rememberBack(navController))
    }
    screen(Routes.Editing, bottomPadding) {
        EditingScreen(onBack = rememberBack(navController))
    }
    screen(Routes.Saving, bottomPadding) {
        StageNoticeScreen(PendingSection.Saving, onBack = rememberBack(navController))
    }
    screen(Routes.Backup, bottomPadding) {
        StageNoticeScreen(PendingSection.Backup, onBack = rememberBack(navController))
    }
    screen(Routes.Logs, bottomPadding) {
        StageNoticeScreen(PendingSection.Logs, onBack = rememberBack(navController))
    }
    screen(Routes.About, bottomPadding) {
        AboutScreen(versionName = BuildConfig.VERSION_NAME, onBack = rememberBack(navController))
    }
    if (lab != null) {
        screen(Routes.Lab, bottomPadding) { lab(rememberBack(navController)) }
    }
}

private fun NavGraphBuilder.editor(
    navController: NavHostController,
    bottomPadding: (route: String) -> Dp,
) {
    composable(
        route = Routes.Editor,
        arguments = listOf(
            navArgument(DocumentIdArgument) { type = NavType.StringType },
            navArgument(OriginArgument) {
                type = NavType.StringType
                defaultValue = ""
            },
        ),
    ) { entry ->
        val origin = remember(entry) { entry.arguments?.getString(OriginArgument).orEmpty() }
        ScreenLocals(bottomPadding(Routes.Editor)) {
            EditorScreen(origin = origin, onBack = rememberBack(navController))
        }
    }
}

/** Destino sin argumentos con los valores locales que necesitan las pantallas. */
private fun NavGraphBuilder.screen(
    route: String,
    bottomPadding: (route: String) -> Dp,
    content: @Composable () -> Unit,
) {
    composable(route) {
        ScreenLocals(bottomPadding(route), content)
    }
}

@Composable
private fun AnimatedVisibilityScope.ScreenLocals(
    bottomPadding: Dp,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalScreenVisibilityScope provides this,
        LocalBottomBarPadding provides bottomPadding,
        content = content,
    )
}

/** "Atrás" que ignora pulsaciones repetidas mientras la pantalla se está cerrando. */
@Composable
private fun rememberBack(navController: NavHostController): () -> Unit =
    dropUnlessResumed { navController.popBackStack() }
