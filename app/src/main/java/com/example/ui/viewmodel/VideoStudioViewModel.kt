package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.VideoProject
import com.example.data.database.VideoScene
import com.example.data.repository.VideoRepository
import com.example.ui.audio.AmbientMusicSynth
import com.example.ui.audio.StarSpeechEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CreationState {
    object Idle : CreationState
    object Generating : CreationState
    data class Success(val projectId: Long) : CreationState
    data class Error(val message: String) : CreationState
}

data class PlaybackState(
    val isPlaying: Boolean = false,
    val currentSceneIndex: Int = 0,
    val currentProgress: Float = 0.0f,
    val currentSceneTimeSecs: Float = 0.0f
)

class VideoStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "VideoStudioViewModel"
    private val repository: VideoRepository
    
    // Star Speech & Music engines
    private val speechEngine: StarSpeechEngine
    private val musicSynth = AmbientMusicSynth()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = VideoRepository(database.videoDao())
        speechEngine = StarSpeechEngine(application) {
            Log.d(TAG, "StarSpeechEngine initialized in ViewModel.")
        }
    }

    // Projects list
    val projects: StateFlow<List<VideoProject>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Creation Flow State
    private val _creationState = MutableStateFlow<CreationState>(CreationState.Idle)
    val creationState: StateFlow<CreationState> = _creationState.asStateFlow()

    // Selected modular model selections
    val selectedScriptModel = MutableStateFlow("gemini-3.5-flash")
    val selectedVideoModel = MutableStateFlow("veo-3.1-fast-generate-preview")
    val selectedImageModel = MutableStateFlow("gemini-2.5-flash-image")
    val selectedTtsModel = MutableStateFlow("gemini-2.5-flash-preview-tts")

    // Continuous AI Script Generation flow
    private val _isGeneratingScript = MutableStateFlow(false)
    val isGeneratingScript: StateFlow<Boolean> = _isGeneratingScript.asStateFlow()

    private val _generatedScript = MutableStateFlow("")
    val generatedScript: StateFlow<String> = _generatedScript.asStateFlow()

    fun generateDetailedScript(idea: String, contentType: String, style: String, language: String, modelId: String) {
        _isGeneratingScript.value = true
        _generatedScript.value = ""
        viewModelScope.launch {
            try {
                val script = com.example.data.api.GeminiClient.generateDetailedScript(
                    idea = idea,
                    contentType = contentType,
                    style = style,
                    language = language,
                    modelId = modelId
                )
                _generatedScript.value = script
            } catch (e: Exception) {
                Log.e("VideoStudioViewModel", "Error generating detailed script", e)
                _generatedScript.value = "Error generating script: ${e.localizedMessage}"
            } finally {
                _isGeneratingScript.value = false
            }
        }
    }

    fun setGeneratedScriptText(newText: String) {
        _generatedScript.value = newText
    }

    fun clearGeneratedScript() {
        _generatedScript.value = ""
    }

    // Active Project in Studio
    private val _currentProject = MutableStateFlow<VideoProject?>(null)
    val currentProject: StateFlow<VideoProject?> = _currentProject.asStateFlow()

    // Scenes of active project
    val scenes: StateFlow<List<VideoScene>> = _currentProject
        .flatMapLatest { project ->
            if (project != null) {
                repository.getScenesForProject(project.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Timeline Playback State
    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    // Scene Regeneration Loading Indicator
    private val _isRegeneratingScene = MutableStateFlow<Long?>(null)
    val isRegeneratingScene: StateFlow<Long?> = _isRegeneratingScene.asStateFlow()

    // Export progress
    private val _exportProgress = MutableStateFlow<Float?>(null)
    val exportProgress: StateFlow<Float?> = _exportProgress.asStateFlow()

    private var playbackTickerJob: Job? = null

    // Muted State
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    fun selectProject(project: VideoProject) {
        viewModelScope.launch {
            stopPlayback()
            _currentProject.value = project
            _playbackState.value = PlaybackState(currentSceneIndex = 0)
        }
    }

    fun clearCreationState() {
        _creationState.value = CreationState.Idle
    }

    /**
     * Create a new project, dividing story and compiling multiple scenes.
     */
    fun createProject(
        prompt: String,
        style: String,
        aspectRatio: String,
        durationOption: String,
        language: String,
        voiceName: String,
        modelId: String = "gemini-3.5-flash"
    ) {
        _creationState.value = CreationState.Generating
        viewModelScope.launch {
            try {
                val projectId = repository.createProject(
                    prompt = prompt,
                    style = style,
                    aspectRatio = aspectRatio,
                    durationOption = durationOption,
                    language = language,
                    voiceName = voiceName,
                    modelId = modelId
                )
                _creationState.value = CreationState.Success(projectId)
                val newProj = repository.getProjectById(projectId)
                if (newProj != null) {
                    selectProject(newProj)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during project creation", e)
                _creationState.value = CreationState.Error(e.localizedMessage ?: "Unknown Error")
            }
        }
    }

    /**
     * Timeline: Jump to a specific scene index.
     */
    fun seekToScene(index: Int) {
        val currentScenes = scenes.value
        if (index !in currentScenes.indices) return
        
        val isCurrentlyPlaying = _playbackState.value.isPlaying
        
        _playbackState.value = _playbackState.value.copy(
            currentSceneIndex = index,
            currentProgress = index.toFloat() / currentScenes.size,
            currentSceneTimeSecs = 0.0f
        )

        if (isCurrentlyPlaying) {
            playSceneAudio(index)
        } else {
            speechEngine.stop()
        }
    }

    /**
     * Starts / Pauses Studio Video Playback.
     */
    fun togglePlayback() {
        val currentScenes = scenes.value
        if (currentScenes.isEmpty()) return

        val wasPlaying = _playbackState.value.isPlaying
        if (wasPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        val currentScenes = scenes.value
        if (currentScenes.isEmpty()) return

        _playbackState.value = _playbackState.value.copy(isPlaying = true)
        
        // Start Music Engine
        if (!_isMuted.value) {
            musicSynth.setMood(_currentProject.value?.style ?: "cinematic")
            musicSynth.start()
        }

        // Start playback ticker
        startPlaybackTicker()

        // Start speaking
        val currentIndex = _playbackState.value.currentSceneIndex
        playSceneAudio(currentIndex)
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        if (_isMuted.value) {
            musicSynth.stop()
            speechEngine.stop()
        } else if (_playbackState.value.isPlaying) {
            musicSynth.setMood(_currentProject.value?.style ?: "cinematic")
            musicSynth.start()
            playSceneAudio(_playbackState.value.currentSceneIndex)
        }
    }

    private fun playSceneAudio(index: Int) {
        val currentScenes = scenes.value
        if (index !in currentScenes.indices) return
        if (_isMuted.value) return

        val scene = currentScenes[index]
        speechEngine.stop()
        
        // Speak scene script
        speechEngine.speak(
            text = scene.scriptText,
            speed = 1.0f,
            pitch = 1.0f,
            language = _currentProject.value?.language ?: "English",
            onStarted = {
                Log.d(TAG, "Scene $index speaking started.")
            },
            onFinished = {
                // Auto-advance to the next scene when speech finishes
                viewModelScope.launch {
                    val nextIndex = index + 1
                    if (nextIndex < currentScenes.size) {
                        _playbackState.value = _playbackState.value.copy(
                            currentSceneIndex = nextIndex,
                            currentProgress = nextIndex.toFloat() / currentScenes.size,
                            currentSceneTimeSecs = 0.0f
                        )
                        playSceneAudio(nextIndex)
                    } else {
                        // Reached the end! Loop or stop
                        stopPlayback()
                        seekToScene(0)
                    }
                }
            }
        )
    }

    private fun startPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = viewModelScope.launch {
            while (_playbackState.value.isPlaying) {
                delay(100)
                val state = _playbackState.value
                val currentScenes = scenes.value
                if (currentScenes.isEmpty()) break
                
                val currentScene = currentScenes.getOrNull(state.currentSceneIndex) ?: break
                val sceneMaxDuration = currentScene.durationSecs
                
                val newTime = state.currentSceneTimeSecs + 0.1f
                if (newTime >= sceneMaxDuration) {
                    // Ticker auto-advance if speech is muted, otherwise speech engine triggers advance
                    if (_isMuted.value) {
                        val nextIndex = state.currentSceneIndex + 1
                        if (nextIndex < currentScenes.size) {
                            _playbackState.value = PlaybackState(
                                isPlaying = true,
                                currentSceneIndex = nextIndex,
                                currentProgress = nextIndex.toFloat() / currentScenes.size,
                                currentSceneTimeSecs = 0.0f
                            )
                        } else {
                            stopPlayback()
                            seekToScene(0)
                        }
                    } else {
                        // Just keep time pinned to maximum until voiceover completes
                        _playbackState.value = state.copy(currentSceneTimeSecs = sceneMaxDuration)
                    }
                } else {
                    // Update current scene time and overall ratio progress
                    val sceneBaseProgress = state.currentSceneIndex.toFloat() / currentScenes.size
                    val sceneProgressWeight = (newTime / sceneMaxDuration) * (1.0f / currentScenes.size)
                    _playbackState.value = state.copy(
                        currentSceneTimeSecs = newTime,
                        currentProgress = (sceneBaseProgress + sceneProgressWeight).coerceIn(0.0f, 1.0f)
                    )
                }
            }
        }
    }

    fun stopPlayback() {
        playbackTickerJob?.cancel()
        playbackTickerJob = null
        speechEngine.stop()
        musicSynth.stop()
        _playbackState.value = _playbackState.value.copy(isPlaying = false)
    }

    /**
     * Edit individual scene's script text
     */
    fun updateSceneScript(scene: VideoScene, newScript: String) {
        viewModelScope.launch {
            val updated = scene.copy(scriptText = newScript, subtitles = newScript)
            repository.updateScene(updated)
            // If the scene currently playing is updated, update TTS immediately if playing
            if (_playbackState.value.isPlaying && scenes.value.getOrNull(_playbackState.value.currentSceneIndex)?.id == scene.id) {
                playSceneAudio(_playbackState.value.currentSceneIndex)
            }
        }
    }

    /**
     * Update individual scene's reference image and video
     */
    fun updateSceneMedia(scene: VideoScene, imageUrl: String?, videoUrl: String?) {
        viewModelScope.launch {
            val updated = scene.copy(imageUrl = imageUrl, videoUrl = videoUrl)
            repository.updateScene(updated)
        }
    }

    /**
     * Update the language of the active project
     */
    fun updateProjectLanguage(language: String) {
        val currentProj = _currentProject.value ?: return
        viewModelScope.launch {
            val updatedProj = currentProj.copy(language = language)
            repository.updateProject(updatedProj)
            _currentProject.value = updatedProj
            // Refresh TTS speech engine if currently playing so the language switches instantly
            if (_playbackState.value.isPlaying) {
                playSceneAudio(_playbackState.value.currentSceneIndex)
            }
        }
    }

    /**
     * Add a new scene to the timeline
     */
    fun addNewScene() {
        val currentProj = _currentProject.value ?: return
        val currentScenes = scenes.value
        viewModelScope.launch {
            val newSeq = currentScenes.size + 1
            val newScene = VideoScene(
                projectId = currentProj.id,
                sequence = newSeq,
                durationSecs = 5.0f,
                scriptText = "Enter a script description for the newly added scene.",
                subtitles = "New Scene $newSeq: Custom script narrative goes here.",
                cameraMovement = "Zoom In",
                backgroundMusic = "Calm Ambient",
                imageUrl = "Spectacular newly inserted storyboard asset frame. Sequence $newSeq."
            )
            repository.insertScene(newScene)
        }
    }

    /**
     * Delete an individual scene from the timeline
     */
    fun deleteScene(scene: VideoScene) {
        viewModelScope.launch {
            stopPlayback()
            repository.deleteScene(scene)
            // Seek to 0 to prevent crash or out of bounds references
            seekToScene(0)
        }
    }

    /**
     * Regenerate specific scene with updated AI prompt using Gemini model
     */
    fun regenerateScene(scene: VideoScene) {
        val currentProj = _currentProject.value ?: return
        _isRegeneratingScene.value = scene.id
        viewModelScope.launch {
            try {
                repository.regenerateScene(scene, currentProj.style, currentProj.prompt, currentProj.language)
            } catch (e: Exception) {
                Log.e(TAG, "Failed regenerating scene", e)
            } finally {
                _isRegeneratingScene.value = null
            }
        }
    }

    /**
     * Triggers the simulated offline/online render exporter compiling files and sound overlays
     */
    fun triggerExport() {
        _exportProgress.value = 0.0f
        viewModelScope.launch {
            stopPlayback()
            // Simulating progressive rendering processing of segments
            for (i in 1..10) {
                delay(400)
                _exportProgress.value = i / 10.0f
            }
            delay(500)
        }
    }

    fun dismissExport() {
        _exportProgress.value = null
    }

    // Advertiser ad campaign generation state
    private val _isGeneratingAd = MutableStateFlow(false)
    val isGeneratingAd: StateFlow<Boolean> = _isGeneratingAd.asStateFlow()

    fun injectSponsorAdCampaign(adPrompt: String) {
        val currentProj = _currentProject.value ?: return
        _isGeneratingAd.value = true
        viewModelScope.launch {
            try {
                val generated = com.example.data.api.GeminiClient.generateAdScene(
                    adPrompt = adPrompt,
                    projectPrompt = currentProj.prompt,
                    projectStyle = currentProj.style,
                    language = currentProj.language,
                    modelId = selectedScriptModel.value
                )

                // Calculate random yet stable earnings (e.g. based on project parameters)
                val base = 40.00
                val multiplier = if (selectedScriptModel.value == "gemini-3.1-pro-preview") 1.5 else 1.0
                val randomIncrement = (currentProj.prompt.length % 40) + (adPrompt.length % 20)
                val calculatedEarnings = base * multiplier + randomIncrement

                // Check for existing ad scene in the active project
                val currentScenes = scenes.value
                val existingAdScene = currentScenes.find { it.isAdScene }

                if (existingAdScene != null) {
                    val updatedScene = existingAdScene.copy(
                        scriptText = generated.scriptText,
                        subtitles = generated.subtitles,
                        cameraMovement = generated.cameraMovement,
                        backgroundMusic = generated.backgroundMusic,
                        imageUrl = generated.visualDescription,
                        adBrandName = generated.brandName
                    )
                    repository.updateScene(updatedScene)
                } else {
                    val newSeq = currentScenes.size + 1
                    val newScene = VideoScene(
                        projectId = currentProj.id,
                        sequence = newSeq,
                        durationSecs = 5.0f,
                        scriptText = generated.scriptText,
                        subtitles = generated.subtitles,
                        cameraMovement = generated.cameraMovement,
                        backgroundMusic = generated.backgroundMusic,
                        imageUrl = generated.visualDescription,
                        isAdScene = true,
                        adBrandName = generated.brandName
                    )
                    repository.insertScene(newScene)
                }

                // Update project state with campaign and earnings
                val updatedProj = currentProj.copy(
                    adPrompt = adPrompt,
                    adEarnings = calculatedEarnings,
                    hasAdCampaign = true
                )
                repository.updateProject(updatedProj)
                _currentProject.value = updatedProj

                Log.d(TAG, "Ad Campaign successfully injected: ${generated.brandName}. Earnings: $$calculatedEarnings")
            } catch (e: Exception) {
                Log.e(TAG, "Error generating or injecting ad campaign", e)
            } finally {
                _isGeneratingAd.value = false
            }
        }
    }

    fun removeAdCampaign() {
        val currentProj = _currentProject.value ?: return
        viewModelScope.launch {
            val currentScenes = scenes.value
            val existingAdScene = currentScenes.find { it.isAdScene }
            if (existingAdScene != null) {
                repository.deleteScene(existingAdScene)
            }

            val updatedProj = currentProj.copy(
                adPrompt = null,
                adEarnings = 0.0,
                hasAdCampaign = false
            )
            repository.updateProject(updatedProj)
            _currentProject.value = updatedProj
            seekToScene(0)
        }
    }

    fun deleteProject(project: VideoProject) {
        viewModelScope.launch {
            if (_currentProject.value?.id == project.id) {
                stopPlayback()
                _currentProject.value = null
            }
            repository.deleteProject(project)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
        speechEngine.shutdown()
    }
}
