package app.igreen.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import app.igreen.ui.theme.Brand
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.igreen.speech.ModelState
import app.igreen.ui.common.container
import app.igreen.ui.glossary.GlossaryScreen
import app.igreen.ui.lesson.DialogueScreen
import app.igreen.ui.lesson.RepeatScreen
import app.igreen.ui.levels.LevelScreen
import app.igreen.ui.levels.LevelsScreen
import app.igreen.ui.placement.PlacementScreen
import app.igreen.ui.review.ReviewScreen
import app.igreen.ui.settings.SettingsScreen
import app.igreen.ui.setup.SetupScreen
import kotlinx.coroutines.flow.map

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val Tabs = listOf(
    Tab("levels", "الرئيسية", Icons.Outlined.Home),
    Tab("glossary", "القاموس", Icons.AutoMirrored.Outlined.MenuBook),
    Tab("review", "المراجعة", Icons.Outlined.Replay),
)

/** First run: sound files, then placement, then the main tabs. */
@Composable
fun AppRoot() {
    val c = container()
    val models by c.models.state.collectAsState()
    val skipped by c.prefs.skippedSetup.collectAsState()
    val placed by produceState<Boolean?>(null) { c.progress.placement().map { it != null }.collect { value = it } }

    when {
        models != ModelState.Ready && !skipped -> Box(Modifier.safeDrawingPadding()) { SetupScreen(onSkip = { c.prefs.setSkippedSetup(true) }) }
        placed == null -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        placed == false -> Box(Modifier.safeDrawingPadding()) { PlacementScreen(onDone = {}) }
        else -> MainNav()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainNav() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val top = Tabs.any { it.route == route }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Eco, null, tint = Brand.Leaf)
                        Text("  آي جرين", style = MaterialTheme.typography.titleLarge, color = Brand.Forest)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brand.Paper),
                navigationIcon = {
                    if (!top) IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "رجوع") }
                },
                actions = {
                    if (top) IconButton(onClick = { nav.navigate("settings") }) { Icon(Icons.Outlined.Settings, "الإعدادات") }
                },
            )
        },
        bottomBar = {
            if (top) NavigationBar(containerColor = Color.White) {
                Tabs.forEach { t ->
                    NavigationBarItem(
                        selected = route == t.route,
                        onClick = { nav.go(t.route) },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Brand.Forest, selectedTextColor = Brand.Forest, indicatorColor = Brand.Mint,
                        ),
                    )
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = "levels", modifier = Modifier.padding(pad)) {
            composable("levels") { LevelsScreen(onOpen = { nav.navigate("level/$it") }, onReview = { nav.go("review") }) }
            composable("glossary") { GlossaryScreen() }
            composable("review") { ReviewScreen() }
            composable("level/{n}") { e ->
                val n = e.arguments!!.getString("n")!!.toInt()
                LevelScreen(n, onRepeat = { nav.navigate("repeat/$n/$it") }, onDialogue = { nav.navigate("dialogue/$n/$it") })
            }
            composable("repeat/{n}/{kind}") { e ->
                RepeatScreen(e.arguments!!.getString("n")!!.toInt(), e.arguments!!.getString("kind")!!) { nav.popBackStack() }
            }
            composable("dialogue/{n}/{id}") { e ->
                DialogueScreen(e.arguments!!.getString("n")!!.toInt(), e.arguments!!.getString("id")!!) { nav.popBackStack() }
            }
            composable("settings") {
                SettingsScreen(onRedoPlacement = { nav.navigate("placement") }, onSetup = { nav.navigate("setup") })
            }
            composable("placement") { PlacementScreen(onDone = { nav.popBackStack() }) }
            composable("setup") { SetupScreen(onSkip = { nav.popBackStack() }) }
        }
    }
}

private fun NavHostController.go(route: String) = navigate(route) {
    popUpTo("levels") { saveState = true }
    launchSingleTop = true
    restoreState = true
}
