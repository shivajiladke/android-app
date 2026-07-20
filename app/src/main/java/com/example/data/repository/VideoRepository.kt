package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.GeminiClient
import com.example.data.database.VideoDao
import com.example.data.database.VideoProject
import com.example.data.database.VideoScene
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class VideoRepository(private val videoDao: VideoDao) {
    private val TAG = "VideoRepository"

    val allProjects: Flow<List<VideoProject>> = videoDao.getAllProjects()

    fun getScenesForProject(projectId: Long): Flow<List<VideoScene>> =
        videoDao.getScenesForProject(projectId)

    suspend fun getProjectById(projectId: Long): VideoProject? =
        videoDao.getProjectById(projectId)

    suspend fun getScenesForProjectSync(projectId: Long): List<VideoScene> =
        videoDao.getScenesForProjectSync(projectId)

    suspend fun deleteProject(project: VideoProject) =
        videoDao.deleteProject(project)

    suspend fun updateProject(project: VideoProject) =
        videoDao.updateProject(project)

    suspend fun updateScene(scene: VideoScene) =
        videoDao.updateScene(scene)

    suspend fun deleteScene(scene: VideoScene) =
        videoDao.deleteScene(scene)

    suspend fun insertScene(scene: VideoScene): Long =
        videoDao.insertScene(scene)

    /**
     * Complete creation flow: Analyzes user prompt using Gemini, creates project row,
     * breaks down script into scenes, generates the visual descriptions, and saves everything to Room.
     */
    suspend fun createProject(
        prompt: String,
        style: String,
        aspectRatio: String,
        durationOption: String,
        language: String,
        voiceName: String,
        modelId: String = "gemini-3.5-flash"
    ): Long = withContext(Dispatchers.IO) {
        // 1. Call Gemini to create storyboard (script + scenes)
        val storyboard = GeminiClient.generateScriptAndScenes(
            prompt = prompt,
            style = style,
            aspectRatio = aspectRatio,
            durationOption = durationOption,
            language = language,
            modelId = modelId
        )

        // 2. Insert new VideoProject
        val project = VideoProject(
            name = storyboard.projectName,
            prompt = prompt,
            voiceName = voiceName,
            language = language,
            aspectRatio = aspectRatio,
            style = style,
            resolution = "1080p",
            durationOption = durationOption
        )
        val projectId = videoDao.insertProject(project)

        // 3. Map parsed scenes to VideoScene entity objects
        val dbScenes = storyboard.scenes.map { parsed ->
            VideoScene(
                projectId = projectId,
                sequence = parsed.sequence,
                durationSecs = parsed.durationSecs,
                scriptText = parsed.scriptText,
                voicePrompt = parsed.voicePrompt,
                subtitles = parsed.subtitles,
                cameraMovement = parsed.cameraMovement,
                backgroundMusic = parsed.backgroundMusic,
                // We save the visualDescription in the imageUrl slot or keep it for procedural drawing
                imageUrl = parsed.visualDescription, 
                videoUrl = null,
                isGenerating = false
            )
        }

        // 4. Save scenes
        videoDao.insertScenes(dbScenes)

        Log.d(TAG, "Project created successfully with ID: $projectId. Saved ${dbScenes.size} scenes.")
        return@withContext projectId
    }

    /**
     * Regenerate content for a single scene in the storyboard editor.
     */
    suspend fun regenerateScene(scene: VideoScene, style: String, promptText: String, language: String): VideoScene = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Offline fallback: Rotate visual topics / modify camera instruction
            val cameraOptions = listOf("Fast Zoom In", "Slow Pan Right", "Drone Aerial Sweep", "Orbital Rotation", "Cinematic Slide")
            val selectedCamera = cameraOptions.shuffled().first()
            
            val fallbackScript = when (language) {
                "Hindi" -> "पुनर्जीवित विवरण: मुख्य अवधारणा को पूरी तरह से व्यक्त करने के लिए मानक विवरणों को ऊंचा करना।"
                "Marathi" -> "पुनरुत्पादित कथा: मुख्य संकल्पना पूर्णपणे व्यक्त करण्यासाठी मानक तपशील उंचावणे."
                else -> "Regenerated Narrative: Elevating standard details to fully express the core concept."
            }
            val fallbackSubtitles = when (language) {
                "Hindi" -> "व्यक्तिगत दृश्य विवरणों को पुनर्जीवित किया जा रहा है... पूरा हुआ!"
                "Marathi" -> "वैयक्तिक सीन तपशील पुनरुत्पादित करत आहे... पूर्ण झाले!"
                else -> "Regenerating individual scene details... Completed!"
            }

            val updatedScene = scene.copy(
                scriptText = fallbackScript,
                cameraMovement = selectedCamera,
                subtitles = fallbackSubtitles,
                imageUrl = "A stunningly refreshed and enhanced scene visual featuring custom $style elements. ${System.currentTimeMillis()}"
            )
            videoDao.updateScene(updatedScene)
            return@withContext updatedScene
        }

        val requestPrompt = """
            You are a cinematic AI video editor. Please regenerate this storyboard scene to make it much more engaging, realistic, and dramatic.
            User prompt context: "$promptText"
            Current scene text: "${scene.scriptText}"
            Current camera movement: "${scene.cameraMovement}"
            Current visual prompt: "${scene.imageUrl}"
            Current style: "$style"
            Requested Language: "$language"

            CRITICAL LANGUAGE REQUIREMENT:
            - The "scriptText" and "subtitles" fields MUST be generated in the requested language: '$language'.
            - If Hindi or Marathi, use Devanagari script.
            - The metadata fields ("cameraMovement", "visualDescription") MUST remain in English to allow the visual engine to parse them correctly.

            Generate and return ONLY a valid JSON object:
            {
              "scriptText": "Improved narration script in $language",
              "subtitles": "Enhanced subtitle overlay in $language",
              "cameraMovement": "Choose from: Zoom In, Pan Right, Tilt Up, Tracking, Orbital (Always in English)",
              "visualDescription": "High-fidelity descriptive visual prompt with cinematic composition details (Always in English)"
            }
            No markdown wrappers. Pure JSON.
        """.trimIndent()

        val requestJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", requestPrompt) })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.8)
            })
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        val request = Request.Builder().url(url).post(requestBody).build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("Failed code: ${response.code}")
                }
                val body = response.body?.string() ?: throw Exception("Empty body")
                val parsed = JSONObject(body)
                val text = parsed.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val resultObj = JSONObject(text.trim())
                val updated = scene.copy(
                    scriptText = resultObj.optString("scriptText", scene.scriptText),
                    subtitles = resultObj.optString("subtitles", scene.subtitles),
                    cameraMovement = resultObj.optString("cameraMovement", scene.cameraMovement),
                    imageUrl = resultObj.optString("visualDescription", scene.imageUrl)
                )
                videoDao.updateScene(updated)
                updated
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to regenerate scene via Gemini API", e)
            val updated = scene.copy(
                scriptText = "Enhanced: ${scene.scriptText} with cinematic $style depth.",
                cameraMovement = "Dynamic Orbital"
            )
            videoDao.updateScene(updated)
            updated
        }
    }
}
