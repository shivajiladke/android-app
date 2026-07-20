package com.example.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "video_projects")
data class VideoProject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val prompt: String,
    val voiceName: String = "Kore", // Default voice
    val language: String = "English",
    val aspectRatio: String = "16:9",
    val style: String = "Cinematic",
    val resolution: String = "1080p",
    val durationOption: String = "1 Minute",
    val createdTime: Long = System.currentTimeMillis(),
    val adPrompt: String? = null,
    val adEarnings: Double = 0.0,
    val hasAdCampaign: Boolean = false
)

@Entity(
    tableName = "video_scenes",
    foreignKeys = [
        ForeignKey(
            entity = VideoProject::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class VideoScene(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sequence: Int,
    val durationSecs: Float = 5.0f,
    val scriptText: String,
    val voicePrompt: String = "",
    val subtitles: String = "",
    val cameraMovement: String = "Zoom In",
    val backgroundMusic: String = "Ambient Cinematic",
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val isGenerating: Boolean = false,
    val isAdScene: Boolean = false,
    val adBrandName: String? = null
)
