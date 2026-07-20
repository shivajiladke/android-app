package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProjectCreationScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CreationState
import com.example.ui.viewmodel.VideoStudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) // Full bleed
                ) { innerPadding ->
                    VideoStudioApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoStudioApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val viewModel: VideoStudioViewModel = viewModel()

    val projects by viewModel.projects.collectAsState()
    val currentProject by viewModel.currentProject.collectAsState()
    val scenes by viewModel.scenes.collectAsState()
    val creationState by viewModel.creationState.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val isRegeneratingId by viewModel.isRegeneratingScene.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val isGeneratingAd by viewModel.isGeneratingAd.collectAsState()

    // Monitor project creation state to navigate automatically to the Studio
    LaunchedEffect(creationState) {
        if (creationState is CreationState.Success) {
            navController.navigate("studio") {
                popUpTo("dashboard")
            }
            viewModel.clearCreationState()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = modifier.fillMaxSize(),
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) }
    ) {
        composable("dashboard") {
            DashboardScreen(
                projects = projects,
                onCreateNewClick = {
                    viewModel.clearCreationState()
                    navController.navigate("creation")
                },
                onProjectClick = { project ->
                    viewModel.selectProject(project)
                    navController.navigate("studio")
                },
                onDeleteProject = { project ->
                    viewModel.deleteProject(project)
                }
            )
        }

        composable("creation") {
            val isGeneratingScript by viewModel.isGeneratingScript.collectAsState()
            val generatedScript by viewModel.generatedScript.collectAsState()

            ProjectCreationScreen(
                onBackClick = {
                    viewModel.clearGeneratedScript()
                    navController.popBackStack()
                },
                onGenerateProject = { prompt, style, aspectRatio, duration, language, voiceName, modelId ->
                    viewModel.createProject(prompt, style, aspectRatio, duration, language, voiceName, modelId)
                },
                isGenerating = creationState is CreationState.Generating,
                isGeneratingScript = isGeneratingScript,
                generatedScriptText = generatedScript,
                onGenerateScript = { idea, contentType, style, language, modelId ->
                    viewModel.generateDetailedScript(idea, contentType, style, language, modelId)
                },
                onSetScriptText = { text ->
                    viewModel.setGeneratedScriptText(text)
                },
                onClearScript = {
                    viewModel.clearGeneratedScript()
                }
            )
        }

        composable("studio") {
            val project = currentProject
            if (project != null) {
                StudioScreen(
                    project = project,
                    scenes = scenes,
                    playbackState = playbackState,
                    isMuted = isMuted,
                    isRegeneratingSceneId = isRegeneratingId,
                    exportProgress = exportProgress,
                    isGeneratingAd = isGeneratingAd,
                    onBackClick = {
                        viewModel.stopPlayback()
                        navController.popBackStack()
                    },
                    onTogglePlay = {
                        viewModel.togglePlayback()
                    },
                    onToggleMute = {
                        viewModel.toggleMute()
                    },
                    onSeekToScene = { idx ->
                        viewModel.seekToScene(idx)
                    },
                    onUpdateScript = { scene, newScript ->
                        viewModel.updateSceneScript(scene, newScript)
                    },
                    onAddScene = {
                        viewModel.addNewScene()
                    },
                    onDeleteScene = { scene ->
                        viewModel.deleteScene(scene)
                    },
                    onRegenerateScene = { scene ->
                        viewModel.regenerateScene(scene)
                    },
                    onTriggerExport = {
                        viewModel.triggerExport()
                    },
                    onDismissExport = {
                        viewModel.dismissExport()
                    },
                    onUpdateProjectLanguage = { language ->
                        viewModel.updateProjectLanguage(language)
                    },
                    onUpdateSceneMedia = { scene, imageUrl, videoUrl ->
                        viewModel.updateSceneMedia(scene, imageUrl, videoUrl)
                    },
                    onInjectAd = { adPrompt ->
                        viewModel.injectSponsorAdCampaign(adPrompt)
                    },
                    onRemoveAd = {
                        viewModel.removeAdCampaign()
                    }
                )
            } else {
                // Safeguard pop-back if state is null
                LaunchedEffect(Unit) {
                    navController.popBackStack("dashboard", false)
                }
            }
        }
    }
}
