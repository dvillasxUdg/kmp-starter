package com.dvx.kmpstarter

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.dvx.kmpstarter.books.BookDetailsScreen
import com.dvx.kmpstarter.books.BookDetailsViewModel
import com.dvx.kmpstarter.books.SearchScreen
import com.dvx.kmpstarter.books.SearchViewModel
import com.dvx.kmpstarter.designsystem.AppTheme
import com.dvx.kmpstarter.settings.Settings
import com.dvx.kmpstarter.settings.SettingsScreen
import com.dvx.kmpstarter.settings.SettingsViewModel
import com.dvx.kmpstarter.settings.ThemeMode
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
internal data object SearchRoute

@Serializable
internal data class BookRoute(
    val id: String,
)

@Serializable
internal data object SettingsRoute

/** [onThemeChange] permite a cada plataforma ajustar sus barras del sistema al tema elegido. */
@Composable
fun App(onThemeChange: (theme: ThemeMode, darkTheme: Boolean) -> Unit = { _, _ -> }) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val savedSettings by viewModel.settings.collectAsStateWithLifecycle()
    // Queda fuera de AppLocale para no perder la pantalla actual al cambiar el idioma.
    val navController = rememberNavController()

    val settings = savedSettings ?: Settings()
    val darkTheme =
        when (settings.theme) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }

    val currentOnThemeChange by rememberUpdatedState(onThemeChange)
    LaunchedEffect(settings.theme, darkTheme) { currentOnThemeChange(settings.theme, darkTheme) }

    AppTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            // Espera los ajustes guardados para no mostrar un instante otro idioma.
            if (savedSettings != null) {
                AppLocale(tag = settings.language.tag) {
                    AppNavigation(navController, settings, viewModel)
                }
            }
        }
    }
}

@Composable
private fun AppNavigation(
    navController: NavHostController,
    settings: Settings,
    viewModel: SettingsViewModel,
) {
    val config = koinInject<AppConfig>()
    NavHost(navController = navController, startDestination = SearchRoute) {
        composable<SearchRoute> {
            val searchViewModel = koinViewModel<SearchViewModel>()
            val query by searchViewModel.query.collectAsStateWithLifecycle()
            val state by searchViewModel.state.collectAsStateWithLifecycle()
            val library by searchViewModel.library.collectAsStateWithLifecycle()
            SearchScreen(
                query = query,
                state = state,
                library = library,
                onQueryChange = searchViewModel::onQueryChange,
                onRetry = searchViewModel::retry,
                onLoadNextPage = searchViewModel::loadNextPage,
                // launchSingleTop evita abrir dos veces la pantalla con un doble toque.
                onOpenBook = { id -> navController.navigate(BookRoute(id)) { launchSingleTop = true } },
                onOpenSettings = dropUnlessResumed { navController.navigate(SettingsRoute) },
            )
        }
        composable<BookRoute> { entry ->
            val id = entry.toRoute<BookRoute>().id
            val detailsViewModel = koinViewModel<BookDetailsViewModel> { parametersOf(id) }
            val state by detailsViewModel.state.collectAsStateWithLifecycle()
            BookDetailsScreen(
                state = state,
                onRetry = detailsViewModel::load,
                onFavoriteChange = detailsViewModel::setFavorite,
                onNoteChange = detailsViewModel::setNote,
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                settings = settings,
                version = config.displayVersion,
                onThemeChange = viewModel::setTheme,
                onLanguageChange = viewModel::setLanguage,
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
