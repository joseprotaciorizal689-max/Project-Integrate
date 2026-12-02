package com.example.integrate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.integrate.domain.curriculum.CurriculumRepository
import com.example.integrate.feature.curriculum.CurriculumScreen
import com.example.integrate.feature.home.HomeScreen
import com.example.integrate.feature.lab.LabScreen
import com.example.integrate.feature.lesson.LessonScreen
import com.example.integrate.feature.notebook.NotebookScreen
import com.example.integrate.feature.practice.PracticeScreen
import com.example.integrate.feature.progress.ProgressScreen
import com.example.integrate.feature.settings.SettingsScreen
import com.example.integrate.feature.tutor.TutorScreen

object IntegrateRoutes {
    const val HOME = "home"
    const val CURRICULUM = "curriculum"
    const val LESSON = "lesson/{topicId}"
    const val PRACTICE = "practice/{topicId}"
    const val LAB = "lab"
    const val NOTEBOOK = "notebook"
    const val TUTOR = "tutor"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"

    fun lesson(topicId: String) = "lesson/$topicId"
    fun practice(topicId: String) = "practice/$topicId"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrateApp(
    viewModel: IntegrateViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val masteryList by viewModel.allMastery.collectAsStateWithLifecycle()
    val attempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val notebookEntries by viewModel.notebookEntries.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    val activeTopicId by viewModel.activeTopicId.collectAsStateWithLifecycle()
    val labConfig by viewModel.labConfig.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.observeTutorMessages(activeTopicId)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val tutorLoading by viewModel.tutorLoading.collectAsStateWithLifecycle()
    val tutorErrorNotice by viewModel.tutorErrorNotice.collectAsStateWithLifecycle()

    val primaryTabs = listOf(
        TopLevelNavItem(IntegrateRoutes.HOME, "Home", Icons.Outlined.Home, "nav_home"),
        TopLevelNavItem(IntegrateRoutes.CURRICULUM, "Learn", Icons.AutoMirrored.Outlined.MenuBook, "nav_curriculum"),
        TopLevelNavItem(IntegrateRoutes.PRACTICE, "Practice", Icons.Outlined.Draw, "nav_practice"),
        TopLevelNavItem(IntegrateRoutes.LAB, "Lab", Icons.Outlined.AutoGraph, "nav_lab"),
        TopLevelNavItem(IntegrateRoutes.NOTEBOOK, "Notes", Icons.Outlined.Book, "nav_notebook"),
        TopLevelNavItem(IntegrateRoutes.TUTOR, "Tutor", Icons.Outlined.Psychology, "nav_tutor")
    )

    fun navigateTopLevel(item: TopLevelNavItem) {
        val target = if (item.route == IntegrateRoutes.PRACTICE) {
            IntegrateRoutes.practice(activeTopicId)
        } else {
            item.route
        }
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun isTabSelected(item: TopLevelNavItem): Boolean = when (item.route) {
        IntegrateRoutes.PRACTICE -> currentRoute?.startsWith("practice/") == true
        else -> currentRoute == item.route
    }

    val isLessonScreen = currentRoute?.startsWith("lesson/") == true

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isLessonScreen) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "INTEGRATE",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Offline Lab",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    navController.navigate(IntegrateRoutes.PROGRESS) {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier.testTag("top_bar_progress_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Insights,
                                    contentDescription = "Mastery Progress",
                                    tint = if (currentRoute == IntegrateRoutes.PROGRESS) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            IconButton(
                                onClick = {
                                    navController.navigate(IntegrateRoutes.SETTINGS) {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier.testTag("top_bar_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = if (currentRoute == IntegrateRoutes.SETTINGS) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail && !isLessonScreen) {
                    NavigationBar {
                        primaryTabs.forEach { item ->
                            NavigationBarItem(
                                selected = isTabSelected(item),
                                onClick = { navigateTopLevel(item) },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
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
                if (useNavigationRail && !isLessonScreen) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        primaryTabs.forEach { item ->
                            NavigationRailItem(
                                selected = isTabSelected(item),
                                onClick = { navigateTopLevel(item) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        NavigationRailItem(
                            selected = currentRoute == IntegrateRoutes.PROGRESS,
                            onClick = {
                                navController.navigate(IntegrateRoutes.PROGRESS) { launchSingleTop = true }
                            },
                            icon = { Icon(Icons.Outlined.Insights, contentDescription = "Progress") },
                            label = { Text("Progress") },
                            modifier = Modifier.testTag("rail_progress")
                        )
                        NavigationRailItem(
                            selected = currentRoute == IntegrateRoutes.SETTINGS,
                            onClick = {
                                navController.navigate(IntegrateRoutes.SETTINGS) { launchSingleTop = true }
                            },
                            icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") },
                            modifier = Modifier.testTag("rail_settings")
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = IntegrateRoutes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(IntegrateRoutes.HOME) {
                        HomeScreen(
                            activeTopicId = activeTopicId,
                            masteryList = masteryList,
                            attempts = attempts,
                            recommendations = recommendations,
                            onOpenLesson = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.lesson(topicId))
                            },
                            onOpenPractice = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.practice(topicId))
                            },
                            onOpenLab = { navController.navigate(IntegrateRoutes.LAB) },
                            onOpenTutor = { navController.navigate(IntegrateRoutes.TUTOR) },
                            onOpenProgress = { navController.navigate(IntegrateRoutes.PROGRESS) }
                        )
                    }

                    composable(IntegrateRoutes.CURRICULUM) {
                        CurriculumScreen(
                            masteryList = masteryList,
                            onOpenLesson = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.lesson(topicId))
                            },
                            onOpenPractice = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.practice(topicId))
                            }
                        )
                    }

                    composable(
                        route = IntegrateRoutes.LESSON,
                        arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                    ) { entry ->
                        val requestedId = entry.arguments?.getString("topicId") ?: activeTopicId
                        val topic = CurriculumRepository.getTopicById(requestedId)
                            ?: CurriculumRepository.allTopics.first()
                        val mastery = masteryList.firstOrNull { it.topicId == topic.id }

                        LessonScreen(
                            topic = topic,
                            initialLevel = preferences.preferredDepthLevel,
                            mastery = mastery,
                            onBack = { navController.popBackStack() },
                            onSelectTopic = { targetId ->
                                viewModel.selectActiveTopic(targetId)
                                navController.navigate(IntegrateRoutes.lesson(targetId))
                            },
                            onLevelChanged = { level ->
                                viewModel.recordLessonLevelViewed(topic, level)
                            },
                            onMarkCompleted = {
                                viewModel.markLessonCompleted(topic)
                            },
                            onLaunchLab = { t ->
                                viewModel.configureLabFromTopic(t)
                                navController.navigate(IntegrateRoutes.LAB)
                            },
                            onOpenPractice = { targetId ->
                                viewModel.selectActiveTopic(targetId)
                                navController.navigate(IntegrateRoutes.practice(targetId))
                            },
                            onOpenTutor = { targetId ->
                                viewModel.selectActiveTopic(targetId)
                                navController.navigate(IntegrateRoutes.TUTOR)
                            },
                            onSaveToNotebook = { title, body, latex ->
                                viewModel.saveNotebookEntry(
                                    title = title,
                                    bodyText = body,
                                    latexFormula = latex,
                                    topicId = topic.id,
                                    tags = "${topic.strand.code},lesson"
                                )
                            }
                        )
                    }

                    composable(
                        route = IntegrateRoutes.PRACTICE,
                        arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                    ) { entry ->
                        val topicId = entry.arguments?.getString("topicId") ?: activeTopicId
                        PracticeScreen(
                            initialTopicId = topicId,
                            onSelectTopic = { selected -> viewModel.selectActiveTopic(selected) },
                            onRecordAttempt = { ex, ans, hints, res ->
                                viewModel.recordExerciseAttempt(ex, ans, hints, res)
                            },
                            onAskTutorAboutExercise = { ex ->
                                viewModel.setActivePracticeExercise(ex)
                                viewModel.selectActiveTopic(ex.topicId)
                                navController.navigate(IntegrateRoutes.TUTOR)
                            },
                            onSaveWorkToNotebook = { title, body, latex, strokesJson ->
                                viewModel.saveNotebookEntry(
                                    title = title,
                                    bodyText = body,
                                    latexFormula = latex,
                                    topicId = topicId,
                                    tags = "practice,work",
                                    handwritingJson = strokesJson
                                )
                            }
                        )
                    }

                    composable(IntegrateRoutes.LAB) {
                        LabScreen(
                            initialConfig = labConfig,
                            onSaveSnapshotToNotebook = { title, body, latex ->
                                viewModel.saveNotebookEntry(
                                    title = title,
                                    bodyText = body,
                                    latexFormula = latex,
                                    topicId = activeTopicId,
                                    tags = "lab,snapshot"
                                )
                            }
                        )
                    }

                    composable(IntegrateRoutes.NOTEBOOK) {
                        NotebookScreen(
                            entries = notebookEntries,
                            onSaveEntry = { id, title, body, latex, tags ->
                                viewModel.saveNotebookEntry(
                                    id = id,
                                    title = title,
                                    bodyText = body,
                                    latexFormula = latex,
                                    tags = tags
                                )
                            },
                            onDeleteEntry = { id -> viewModel.deleteNotebookEntry(id) }
                        )
                    }

                    composable(IntegrateRoutes.TUTOR) {
                        TutorScreen(
                            activeTopicId = activeTopicId,
                            messages = tutorMessages,
                            isLoading = tutorLoading,
                            errorNotice = tutorErrorNotice,
                            preferences = preferences,
                            onSelectTopic = { viewModel.selectActiveTopic(it) },
                            onSendMessage = { mode, prompt ->
                                viewModel.sendTutorMessage(activeTopicId, mode, prompt)
                            },
                            onClearChat = { viewModel.clearTutorChat(activeTopicId) },
                            onOpenSettings = { navController.navigate(IntegrateRoutes.SETTINGS) }
                        )
                    }

                    composable(IntegrateRoutes.PROGRESS) {
                        ProgressScreen(
                            masteryList = masteryList,
                            attempts = attempts,
                            recommendations = recommendations,
                            onOpenLesson = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.lesson(topicId))
                            },
                            onOpenPractice = { topicId ->
                                viewModel.selectActiveTopic(topicId)
                                navController.navigate(IntegrateRoutes.practice(topicId))
                            }
                        )
                    }

                    composable(IntegrateRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            masteryRecordCount = masteryList.size,
                            attemptRecordCount = attempts.size,
                            notebookRecordCount = notebookEntries.size,
                            onUpdateTheme = viewModel::updateTheme,
                            onUpdateDefaultDepth = viewModel::updateDefaultDepth,
                            onUpdateAiConfig = viewModel::updateAiConfiguration,
                            onUpdateLocalOnly = viewModel::updatePrivacyLocalOnly,
                            onResetProgress = viewModel::resetAllProgressAndData
                        )
                    }
                }
            }
        }
    }
}
