package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import coil.compose.AsyncImage
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraRoll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.VideoProject
import com.example.data.database.VideoScene
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GrayText
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SpaceObsidian
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    project: VideoProject,
    scenes: List<VideoScene>,
    playbackState: com.example.ui.viewmodel.PlaybackState,
    isMuted: Boolean,
    isRegeneratingSceneId: Long?,
    exportProgress: Float?,
    isGeneratingAd: Boolean,
    onBackClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    onSeekToScene: (Int) -> Unit,
    onUpdateScript: (VideoScene, String) -> Unit,
    onAddScene: () -> Unit,
    onDeleteScene: (VideoScene) -> Unit,
    onRegenerateScene: (VideoScene) -> Unit,
    onTriggerExport: () -> Unit,
    onDismissExport: () -> Unit,
    onUpdateProjectLanguage: (String) -> Unit,
    onUpdateSceneMedia: (VideoScene, String?, String?) -> Unit,
    onInjectAd: (String) -> Unit,
    onRemoveAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeScene = scenes.getOrNull(playbackState.currentSceneIndex)
    var editedScriptText by remember { mutableStateOf("") }
    var isSettingsExpanded by remember { mutableStateOf(false) }
    var isLangMenuExpanded by remember { mutableStateOf(false) }
    var isAdCampaignExpanded by remember { mutableStateOf(false) }
    var adCampaignPrompt by remember { mutableStateOf("") }
    
    // Sync local text field with active scene script
    LaunchedEffect(activeScene?.id) {
        editedScriptText = activeScene?.scriptText ?: ""
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Studio Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(DeepSlate, CircleShape)
                            .border(1.dp, DarkOutline, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit Studio",
                            tint = IceWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = project.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(180.dp)
                        )
                        Text(
                            text = "Studio Mode · ${project.aspectRatio}",
                            fontSize = 11.sp,
                            color = CyberCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = onTriggerExport,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("export_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Video Scene Player
            if (activeScene != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(230.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, DarkOutline, RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    CanvasVideoPlayer(
                        scene = activeScene,
                        timeSecs = playbackState.currentSceneTimeSecs,
                        style = project.style
                    )

                    // Top camera direction badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CameraRoll,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeScene.cameraMovement,
                                fontSize = 10.sp,
                                color = IceWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Background music overlay badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = CyberViolet,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeScene.backgroundMusic,
                                fontSize = 10.sp,
                                color = IceWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Sponsored Content Overlay Badge
                    if (activeScene.isAdScene) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(12.dp)
                                .background(Color(0xFF2E7D32).copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                .border(1.dp, Color(0xFF81C784).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = "Sponsored",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SPONSORED BY ${activeScene.adBrandName?.uppercase() ?: "ADVERTISER"}",
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    // Overlay Scrolling Subtitles Sub-panel
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = activeScene.subtitles,
                            color = Color.Yellow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("subtitle_display_text")
                        )
                    }
                }

                // Player Controls (Play, pause, mute, seek)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier
                            .background(DeepSlate, CircleShape)
                            .size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Filled.VolumeMute else Icons.Filled.VolumeUp,
                            contentDescription = "Mute",
                            tint = if (isMuted) Color.Red else CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .background(CyberViolet, CircleShape)
                            .size(48.dp)
                            .testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = IceWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Time display
                    val totalDuration = scenes.sumOf { it.durationSecs.toDouble() }
                    val currentPlayhead = scenes.take(playbackState.currentSceneIndex).sumOf { it.durationSecs.toDouble() } + playbackState.currentSceneTimeSecs
                    Text(
                        text = String.format("%.1f s / %.1f s", currentPlayhead, totalDuration),
                        fontSize = 11.sp,
                        color = GrayText,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Playback scrubbing slider
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Slider(
                        value = playbackState.currentProgress,
                        onValueChange = { progress ->
                            // Map progress percentage back to scene index
                            val targetIndex = (progress * scenes.size).toInt().coerceIn(0, scenes.size - 1)
                            onSeekToScene(targetIndex)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = CyberCyan,
                            activeTrackColor = CyberViolet,
                            inactiveTrackColor = DarkOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Video Settings Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, DarkOutline, RoundedCornerShape(12.dp))
                    .testTag("video_settings_menu_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlate)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Header Row (Clickable to toggle settings expansion)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isSettingsExpanded = !isSettingsExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Video & Voice Settings",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite
                            )
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Current selected language badge
                            Box(
                                modifier = Modifier
                                    .background(CyberViolet.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberViolet.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = project.language,
                                    fontSize = 9.sp,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isSettingsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (isSettingsExpanded) "Collapse" else "Expand",
                                tint = IceWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isSettingsExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = "Select language for AI script generation, subtitle captions, and synthesized narration voiceovers:",
                                fontSize = 11.sp,
                                color = GrayText,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Dropdown selector
                            ExposedDropdownMenuBox(
                                expanded = isLangMenuExpanded,
                                onExpandedChange = { isLangMenuExpanded = !isLangMenuExpanded },
                                modifier = Modifier.fillMaxWidth().testTag("language_selection_dropdown")
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = project.language,
                                    onValueChange = {},
                                    label = { Text("Active Language", color = GrayText, fontSize = 11.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isLangMenuExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = SpaceObsidian,
                                        unfocusedContainerColor = SpaceObsidian,
                                        focusedBorderColor = CyberViolet,
                                        unfocusedBorderColor = DarkOutline,
                                        focusedTextColor = IceWhite,
                                        unfocusedTextColor = IceWhite
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = isLangMenuExpanded,
                                    onDismissRequest = { isLangMenuExpanded = false },
                                    modifier = Modifier.background(DeepSlate)
                                ) {
                                    listOf("English", "Hindi", "Marathi").forEach { lang ->
                                        DropdownMenuItem(
                                            text = { Text(lang, color = IceWhite) },
                                            onClick = {
                                                onUpdateProjectLanguage(lang)
                                                isLangMenuExpanded = false
                                            },
                                            modifier = Modifier.testTag("lang_option_$lang")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sponsor Ad Campaign Configuration Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(
                        1.dp,
                        if (project.hasAdCampaign) Color(0xFF2E7D32).copy(alpha = 0.6f) else DarkOutline,
                        RoundedCornerShape(12.dp)
                    )
                    .testTag("sponsor_campaign_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlate)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Header Row (Clickable to toggle expansion)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAdCampaignExpanded = !isAdCampaignExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = if (project.hasAdCampaign) Color(0xFF81C784) else CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Advertiser Sponsorship & Earnings",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Sponsorship Status Badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (project.hasAdCampaign) Color(0xFF2E7D32).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (project.hasAdCampaign) Color(0xFF81C784).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (project.hasAdCampaign) "ACTIVE ($" + String.format("%.2f", project.adEarnings) + ")" else "INACTIVE",
                                    fontSize = 9.sp,
                                    color = if (project.hasAdCampaign) Color(0xFF81C784) else GrayText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isAdCampaignExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (isAdCampaignExpanded) "Collapse" else "Expand",
                                tint = IceWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isAdCampaignExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))

                            if (!project.hasAdCampaign) {
                                Text(
                                    text = "Monetize this video project! Enter a brief description or name of a product, brand, or sponsor. Gemini will generate a custom 5-second ad segment at the end of your video, and calculate simulated campaign revenues.",
                                    fontSize = 11.sp,
                                    color = GrayText,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                OutlinedTextField(
                                    value = adCampaignPrompt,
                                    onValueChange = { adCampaignPrompt = it },
                                    label = { Text("Sponsor Brand / Prompt Idea", color = GrayText, fontSize = 11.sp) },
                                    placeholder = { Text("e.g. Energy Drink, Tech Sneakers, Electric SUV...", color = GrayText.copy(alpha = 0.5f), fontSize = 12.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = SpaceObsidian,
                                        unfocusedContainerColor = SpaceObsidian,
                                        focusedBorderColor = CyberViolet,
                                        unfocusedBorderColor = DarkOutline,
                                        focusedTextColor = IceWhite,
                                        unfocusedTextColor = IceWhite
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ad_campaign_prompt_input")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quick Presets for Sponsoring Prompt
                                Text(
                                    text = "Sponsor Prompt Suggestions:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IceWhite,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                val suggestions = listOf(
                                    "HyperFuel Energy Drink",
                                    "Quantum Tesla Sedan",
                                    "AeroSprint Athletic Sneakers",
                                    "Apex VR Gaming Goggles"
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    suggestions.forEach { suggestion ->
                                        Box(
                                            modifier = Modifier
                                                .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(6.dp))
                                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                                .clickable { adCampaignPrompt = suggestion }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = suggestion,
                                                fontSize = 10.sp,
                                                color = CyberCyan,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        if (adCampaignPrompt.isNotBlank()) {
                                            onInjectAd(adCampaignPrompt)
                                        }
                                    },
                                    enabled = !isGeneratingAd && adCampaignPrompt.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("generate_sponsor_button")
                                ) {
                                    if (isGeneratingAd) {
                                        CircularProgressIndicator(
                                            color = IceWhite,
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Generating Sponsor Scene...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Generate & Inject Sponsor Scene", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                // Campaign is active! Show sponsor details and options
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF2E7D32).copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Campaign Earnings",
                                                    fontSize = 10.sp,
                                                    color = GrayText
                                                )
                                                Text(
                                                    text = String.format("$%.2f", project.adEarnings),
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color(0xFF81C784)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF2E7D32).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "SPONSORED",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF81C784)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = "Sponsoring Partner:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = IceWhite
                                        )

                                        Text(
                                            text = project.adPrompt ?: "Active Advertiser",
                                            fontSize = 12.sp,
                                            color = GrayText,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Campaign Integration Info:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = IceWhite
                                        )

                                        Text(
                                            text = "A high-retention 5-second sponsor segment has been automatically generated and appended as the final scene of your timeline. This segment contains full script copywriting, professional text narration, cinematic subtitles, and visual prompt designs.",
                                            fontSize = 11.sp,
                                            color = GrayText,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            // Re-populate text field to allow modifying prompt
                                            adCampaignPrompt = project.adPrompt ?: ""
                                            onRemoveAd()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f), contentColor = Color.Red),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.dp, Color.Red.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    ) {
                                        Text("Remove Ad", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            // Re-trigger generation with current prompt
                                            onInjectAd(project.adPrompt ?: "Sponsor Ad")
                                        },
                                        enabled = !isGeneratingAd,
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Refresh Ad", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable Timeline Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Storyboard Timeline",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    )
                    
                    IconButton(
                        onClick = onAddScene,
                        modifier = Modifier
                            .background(DeepSlate, CircleShape)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Scene",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Timeline row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    scenes.forEachIndexed { idx, sc ->
                        val isSelected = idx == playbackState.currentSceneIndex
                        TimelineSceneCard(
                            scene = sc,
                            index = idx,
                            isSelected = isSelected,
                            isRegenerating = isRegeneratingSceneId == sc.id,
                            onClick = { onSeekToScene(idx) },
                            onDelete = { onDeleteScene(sc) },
                            onRegenerate = { onRegenerateScene(sc) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Detailed Script Editor Panel
            if (activeScene != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkOutline, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepSlate)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Scene ${playbackState.currentSceneIndex + 1} Narration script",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                                Text(
                                    text = "Speak Duration: ${activeScene.durationSecs}s",
                                    fontSize = 10.sp,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = editedScriptText,
                                onValueChange = {
                                    editedScriptText = it
                                    // Live edit update
                                    onUpdateScript(activeScene, it)
                                },
                                placeholder = { Text("Write speech text...") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SpaceObsidian,
                                    unfocusedContainerColor = SpaceObsidian,
                                    focusedBorderColor = CyberViolet,
                                    unfocusedBorderColor = DarkOutline,
                                    focusedTextColor = IceWhite,
                                    unfocusedTextColor = IceWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .testTag("scene_script_input"),
                                maxLines = 4
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Display image prompt detail
                            Text(
                                text = "Visual Prompt:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberViolet
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (activeScene.imageUrl != null && (activeScene.imageUrl.startsWith("http") || activeScene.imageUrl.startsWith("content://"))) 
                                    "Reference Image Attached" 
                                else 
                                    activeScene.imageUrl ?: "Procedural generation",
                                fontSize = 11.sp,
                                color = GrayText,
                                lineHeight = 15.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Separator line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(DarkOutline)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Attachment,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Reference Media Assets",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IceWhite
                                    )
                                }
                                
                                Text(
                                    text = "Active in Player",
                                    fontSize = 10.sp,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Device Picker launcher setup
                            val imagePickerLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.GetContent()
                            ) { uri: Uri? ->
                                uri?.let {
                                    onUpdateSceneMedia(activeScene, it.toString(), activeScene.videoUrl)
                                }
                            }

                            val videoPickerLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.GetContent()
                            ) { uri: Uri? ->
                                uri?.let {
                                    onUpdateSceneMedia(activeScene, activeScene.imageUrl, it.toString())
                                }
                            }

                            // Show attached media list or placeholders
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 1. Reference Image Card
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(115.dp)
                                        .border(1.dp, DarkOutline, RoundedCornerShape(8.dp)),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = SpaceObsidian)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                        val hasImage = activeScene.imageUrl != null && (
                                            activeScene.imageUrl.startsWith("http") || 
                                            activeScene.imageUrl.startsWith("content://") || 
                                            activeScene.imageUrl.startsWith("file://")
                                        )

                                        if (hasImage) {
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .border(0.5.dp, CyberViolet, RoundedCornerShape(4.dp))
                                                ) {
                                                    AsyncImage(
                                                        model = activeScene.imageUrl,
                                                        contentDescription = "Ref image",
                                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .background(CyberViolet.copy(alpha = 0.8f))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Active Image", fontSize = 8.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                 ) {
                                                     Text(
                                                         text = if (activeScene.imageUrl!!.startsWith("content://")) "Local Image" else "Preset Image",
                                                         fontSize = 9.sp,
                                                         color = GrayText,
                                                         maxLines = 1,
                                                         overflow = TextOverflow.Ellipsis,
                                                         modifier = Modifier.weight(1f)
                                                     )
                                                     IconButton(
                                                         onClick = { onUpdateSceneMedia(activeScene, null, activeScene.videoUrl) },
                                                         modifier = Modifier.size(16.dp)
                                                     ) {
                                                         Icon(Icons.Filled.Close, contentDescription = "Clear", tint = Color.Red, modifier = Modifier.size(10.dp))
                                                     }
                                                 }
                                             }
                                         } else {
                                             // Image attachment placeholder / picker triggers
                                             var showPresetsDialog by remember { mutableStateOf(false) }

                                             Column(
                                                 modifier = Modifier.fillMaxSize(),
                                                 verticalArrangement = Arrangement.Center,
                                                 horizontalAlignment = Alignment.CenterHorizontally
                                             ) {
                                                 Icon(
                                                     imageVector = Icons.Filled.PhotoLibrary,
                                                     contentDescription = null,
                                                     tint = GrayText.copy(alpha = 0.6f),
                                                     modifier = Modifier.size(24.dp)
                                                 )
                                                 Spacer(modifier = Modifier.height(4.dp))
                                                 Text("Ref Image", fontSize = 10.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                                 Spacer(modifier = Modifier.height(6.dp))
                                                 Row(
                                                     horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                 ) {
                                                     Box(
                                                         modifier = Modifier
                                                             .background(CyberViolet, RoundedCornerShape(4.dp))
                                                             .clickable { imagePickerLauncher.launch("image/*") }
                                                             .padding(horizontal = 6.dp, vertical = 4.dp)
                                                     ) {
                                                         Text("Gallery", fontSize = 8.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                                     }
                                                     Box(
                                                         modifier = Modifier
                                                             .background(DeepSlate, RoundedCornerShape(4.dp))
                                                             .border(0.5.dp, CyberCyan, RoundedCornerShape(4.dp))
                                                             .clickable { showPresetsDialog = true }
                                                             .padding(horizontal = 6.dp, vertical = 4.dp)
                                                     ) {
                                                         Text("Presets", fontSize = 8.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                                                     }
                                                 }

                                                 if (showPresetsDialog) {
                                                     androidx.compose.ui.window.Dialog(
                                                         onDismissRequest = { showPresetsDialog = false }
                                                     ) {
                                                         Card(
                                                             modifier = Modifier
                                                                 .fillMaxWidth()
                                                                 .padding(16.dp)
                                                                 .border(1.dp, CyberCyan, RoundedCornerShape(16.dp)),
                                                             shape = RoundedCornerShape(16.dp),
                                                             colors = CardDefaults.cardColors(containerColor = DeepSlate)
                                                         ) {
                                                             Column(modifier = Modifier.padding(16.dp)) {
                                                                 Text("Select Reference Stock Image", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                                                                 Spacer(modifier = Modifier.height(12.dp))
                                                                 listOf(
                                                                     "Cyberpunk City Lights" to "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=400&q=80",
                                                                     "Sci-Fi Deep Space" to "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=400&q=80",
                                                                     "Sunset Anime Sky" to "https://images.unsplash.com/photo-1578632767115-351597cf2477?auto=format&fit=crop&w=400&q=80",
                                                                     "Cinematic Movie Reels" to "https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=400&q=80",
                                                                     "Epic Mountain Vista" to "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=400&q=80"
                                                                 ).forEach { (title, url) ->
                                                                     Row(
                                                                         modifier = Modifier
                                                                             .fillMaxWidth()
                                                                             .clickable {
                                                                                 onUpdateSceneMedia(activeScene, url, activeScene.videoUrl)
                                                                                 showPresetsDialog = false
                                                                             }
                                                                             .padding(vertical = 8.dp),
                                                                         horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                                         verticalAlignment = Alignment.CenterVertically
                                                                     ) {
                                                                         Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp))) {
                                                                             AsyncImage(model = url, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                                                         }
                                                                         Text(title, color = IceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                                     }
                                                                 }
                                                             }
                                                         }
                                                     }
                                                 }
                                             }
                                         }
                                     }
                                 }

                                 // 2. Reference Video Card
                                 Card(
                                     modifier = Modifier
                                         .weight(1f)
                                         .height(115.dp)
                                         .border(1.dp, DarkOutline, RoundedCornerShape(8.dp)),
                                     shape = RoundedCornerShape(8.dp),
                                     colors = CardDefaults.cardColors(containerColor = SpaceObsidian)
                                 ) {
                                     Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                         val hasVideo = activeScene.videoUrl != null

                                         if (hasVideo) {
                                             Column(modifier = Modifier.fillMaxSize()) {
                                                 Box(
                                                     modifier = Modifier
                                                         .weight(1f)
                                                         .fillMaxWidth()
                                                         .clip(RoundedCornerShape(4.dp))
                                                         .background(CyberCyan.copy(alpha = 0.1f))
                                                         .border(0.5.dp, CyberCyan, RoundedCornerShape(4.dp)),
                                                     contentAlignment = Alignment.Center
                                                 ) {
                                                     Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                         Icon(Icons.Filled.VideoFile, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                                                         Spacer(modifier = Modifier.height(2.dp))
                                                         Text("VIDEO REF ACTIVE", fontSize = 8.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                                                     }
                                                 }
                                                 Spacer(modifier = Modifier.height(4.dp))
                                                 Row(
                                                     modifier = Modifier.fillMaxWidth(),
                                                     horizontalArrangement = Arrangement.SpaceBetween,
                                                     verticalAlignment = Alignment.CenterVertically
                                                 ) {
                                                     val vidLabel = if (activeScene.videoUrl!!.startsWith("content://")) "Local Video" else "Preset Motion"
                                                     Text(
                                                         text = vidLabel,
                                                         fontSize = 9.sp,
                                                         color = GrayText,
                                                         maxLines = 1,
                                                         overflow = TextOverflow.Ellipsis,
                                                         modifier = Modifier.weight(1f)
                                                     )
                                                     IconButton(
                                                         onClick = { onUpdateSceneMedia(activeScene, activeScene.imageUrl, null) },
                                                         modifier = Modifier.size(16.dp)
                                                     ) {
                                                         Icon(Icons.Filled.Close, contentDescription = "Clear", tint = Color.Red, modifier = Modifier.size(10.dp))
                                                     }
                                                 }
                                             }
                                         } else {
                                             // Video attachment placeholder / picker triggers
                                             var showVideoPresetsDialog by remember { mutableStateOf(false) }

                                             Column(
                                                 modifier = Modifier.fillMaxSize(),
                                                 verticalArrangement = Arrangement.Center,
                                                 horizontalAlignment = Alignment.CenterHorizontally
                                             ) {
                                                 Icon(
                                                     imageVector = Icons.Filled.Movie,
                                                     contentDescription = null,
                                                     tint = GrayText.copy(alpha = 0.6f),
                                                     modifier = Modifier.size(24.dp)
                                                 )
                                                 Spacer(modifier = Modifier.height(4.dp))
                                                 Text("Ref Video", fontSize = 10.sp, color = IceWhite, fontWeight = FontWeight.Bold)
                                                 Spacer(modifier = Modifier.height(6.dp))
                                                 Row(
                                                     horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                 ) {
                                                     Box(
                                                         modifier = Modifier
                                                             .background(CyberCyan, RoundedCornerShape(4.dp))
                                                             .clickable { videoPickerLauncher.launch("video/*") }
                                                             .padding(horizontal = 6.dp, vertical = 4.dp)
                                                     ) {
                                                         Text("File", fontSize = 8.sp, color = SpaceObsidian, fontWeight = FontWeight.Bold)
                                                     }
                                                     Box(
                                                         modifier = Modifier
                                                             .background(DeepSlate, RoundedCornerShape(4.dp))
                                                             .border(0.5.dp, CyberViolet, RoundedCornerShape(4.dp))
                                                             .clickable { showVideoPresetsDialog = true }
                                                             .padding(horizontal = 6.dp, vertical = 4.dp)
                                                     ) {
                                                         Text("Motion", fontSize = 8.sp, color = CyberViolet, fontWeight = FontWeight.Bold)
                                                     }
                                                 }

                                                 if (showVideoPresetsDialog) {
                                                     androidx.compose.ui.window.Dialog(
                                                         onDismissRequest = { showVideoPresetsDialog = false }
                                                     ) {
                                                         Card(
                                                             modifier = Modifier
                                                                 .fillMaxWidth()
                                                                 .padding(16.dp)
                                                                 .border(1.dp, CyberViolet, RoundedCornerShape(16.dp)),
                                                             shape = RoundedCornerShape(16.dp),
                                                             colors = CardDefaults.cardColors(containerColor = DeepSlate)
                                                         ) {
                                                             Column(modifier = Modifier.padding(16.dp)) {
                                                                 Text("Select Reference Motion Preset", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                                                                 Spacer(modifier = Modifier.height(12.dp))
                                                                 listOf(
                                                                     "Drone Orbit Flight Loop" to "motion://orbit",
                                                                     "Continuous Zoom-In Camera" to "motion://zoom_in",
                                                                     "Fast Tracker Flyby" to "motion://flyby",
                                                                     "Slow Cinematic Pan" to "motion://slow_pan"
                                                                 ).forEach { (title, motionId) ->
                                                                     Row(
                                                                         modifier = Modifier
                                                                             .fillMaxWidth()
                                                                             .clickable {
                                                                                 onUpdateSceneMedia(activeScene, activeScene.imageUrl, motionId)
                                                                                 showVideoPresetsDialog = false
                                                                             }
                                                                             .padding(vertical = 10.dp),
                                                                         horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                                         verticalAlignment = Alignment.CenterVertically
                                                                     ) {
                                                                         Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(24.dp))
                                                                         Text(title, color = IceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                                     }
                                                                 }
                                                             }
                                                         }
                                                     }
                                                 }
                                             }
                                         }
                                     }
                                 }
                             }
                        }
                    }
                }
            }
        }

        // Export Render Overlay
        if (exportProgress != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceObsidian.copy(alpha = 0.95f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                ExportingProgressOverlay(
                    progress = exportProgress,
                    onClose = onDismissExport
                )
            }
        }
    }
}

/**
 * Highly responsive canvas drawer creating a live animated representation of the scenes
 * using colors, scaling, rotations, translations, and particles parameterized by camera movement.
 */
@Composable
fun CanvasVideoPlayer(
    scene: VideoScene,
    timeSecs: Float,
    style: String,
    modifier: Modifier = Modifier
) {
    // Determine drawing properties from visual configurations
    val sceneSeed = scene.id.hashCode()
    
    // Choose specific color gradient brushes depending on scene sequence index
    val colorPrimary = remember(scene.id) {
        val hues = listOf(CyberViolet, CyberCyan, NeonGreen, Color(0xFFF59E0B), Color(0xFFEC4899))
        hues[Math.abs(sceneSeed) % hues.size]
    }
    val colorSecondary = remember(scene.id) {
        val hues = listOf(CyberCyan, NeonGreen, Color(0xFFEC4899), CyberViolet, Color(0xFFF59E0B))
        hues[Math.abs(sceneSeed + 1) % hues.size]
    }

    // Dynamic animation parameters based on playhead time
    val progressFraction = timeSecs / scene.durationSecs

    // Calculate dynamic camera transformations
    val scaleVal = when (scene.cameraMovement.lowercase()) {
        "zoom in" -> 1.0f + progressFraction * 0.25f
        "zoom out" -> 1.25f - progressFraction * 0.25f
        else -> 1.1f
    }

    val translationX = when (scene.cameraMovement.lowercase()) {
        "pan right", "slow pan right" -> progressFraction * 50f
        "pan left", "slow pan left" -> -progressFraction * 50f
        else -> 0f
    }

    val translationY = when (scene.cameraMovement.lowercase()) {
        "tilt up" -> -progressFraction * 30f
        "tilt down" -> progressFraction * 30f
        else -> 0f
    }

    val rotationAngle = when (scene.cameraMovement.lowercase()) {
        "orbital rotation", "dynamic orbital" -> progressFraction * 12f
        else -> 0f
    }

    // Check if we have a valid reference image URL/Uri (either preset URL, uploaded local Uri content://, or custom URL)
    val isLoadableImage = scene.imageUrl != null && (
        scene.imageUrl.startsWith("http://") || 
        scene.imageUrl.startsWith("https://") || 
        scene.imageUrl.startsWith("content://") || 
        scene.imageUrl.startsWith("file://")
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (isLoadableImage) {
            AsyncImage(
                model = scene.imageUrl,
                contentDescription = "Scene visual background",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scaleVal
                        scaleY = scaleVal
                        this.translationX = translationX
                        this.translationY = translationY
                        rotationZ = rotationAngle
                    }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Draw thematic background gradient representing visual style if no image
            if (!isLoadableImage) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(SpaceObsidian, DeepSlate),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
            }

            // Apply camera matrix operations ONLY if we don't have an image background animating it
            val canvasScale = if (isLoadableImage) 1.0f else scaleVal
            val canvasTransX = if (isLoadableImage) 0f else translationX
            val canvasTransY = if (isLoadableImage) 0f else translationY
            val canvasRot = if (isLoadableImage) 0f else rotationAngle

            translate(left = canvasTransX, top = canvasTransY) {
                scale(scaleX = canvasScale, scaleY = canvasScale, pivot = Offset(w / 2, h / 2)) {
                    rotate(degrees = canvasRot, pivot = Offset(w / 2, h / 2)) {
                        
                        // Draw stylish vector shapes on canvas depending on Visual Style
                        when (style.lowercase()) {
                            "anime" -> {
                                // Bright geometric neon lines
                                for (i in 0..4) {
                                    val offsetMultiplier = (i * 40f) + (timeSecs * 80f) % 200f
                                    drawLine(
                                        color = colorPrimary.copy(alpha = if (isLoadableImage) 0.25f else 0.4f),
                                        start = Offset(offsetMultiplier, 0f),
                                        end = Offset(offsetMultiplier + 100f, h),
                                        strokeWidth = 3f
                                    )
                                }
                            }
                            "3d render" -> {
                                // Concentric rings forming futuristic dome
                                drawCircle(
                                    color = colorPrimary.copy(alpha = if (isLoadableImage) 0.5f else 1.0f),
                                    radius = 70f + (timeSecs * 15f) % 50f,
                                    center = Offset(w / 2, h / 2),
                                    style = Stroke(width = 4f)
                                )
                                drawCircle(
                                    color = colorSecondary.copy(alpha = if (isLoadableImage) 0.5f else 1.0f),
                                    radius = 120f + (timeSecs * 10f) % 50f,
                                    center = Offset(w / 2, h / 2),
                                    style = Stroke(width = 2f)
                                )
                            }
                            "documentary" -> {
                                // Grid system representing geographic coordinates
                                for (i in 1..4) {
                                    val gridY = (h / 5) * i
                                    drawLine(
                                        color = Color.White.copy(alpha = if (isLoadableImage) 0.12f else 0.15f),
                                        start = Offset(0f, gridY),
                                        end = Offset(w, gridY),
                                        strokeWidth = 1f
                                    )
                                    val gridX = (w / 5) * i
                                    drawLine(
                                        color = Color.White.copy(alpha = if (isLoadableImage) 0.12f else 0.15f),
                                        start = Offset(gridX, 0f),
                                        end = Offset(gridX, h),
                                        strokeWidth = 1f
                                    )
                                }
                            }
                            "realistic" -> {
                                // Soft floating circles/orbs
                                drawCircle(
                                    color = colorPrimary.copy(alpha = 0.2f),
                                    radius = 90f,
                                    center = Offset(w / 2 - 100f + (timeSecs * 5f), h / 2 - 20f)
                                )
                                drawCircle(
                                    color = colorSecondary.copy(alpha = 0.25f),
                                    radius = 60f,
                                    center = Offset(w / 2 + 120f - (timeSecs * 4f), h / 2 + 30f)
                                )
                            }
                            else -> { // Cinematic / Epic
                                // Large stylized camera framing bracket
                                val bracketSize = 30f
                                val framePadding = 20f
                                // Left-Top
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(framePadding, framePadding), Offset(framePadding + bracketSize, framePadding), 3f)
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(framePadding, framePadding), Offset(framePadding, framePadding + bracketSize), 3f)
                                // Right-Top
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(w - framePadding, framePadding), Offset(w - framePadding - bracketSize, framePadding), 3f)
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(w - framePadding, framePadding), Offset(w - framePadding, framePadding + bracketSize), 3f)
                                
                                // Center abstract portal/orb
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(colorPrimary.copy(alpha = if (isLoadableImage) 0.2f else 0.4f), Color.Transparent),
                                        center = Offset(w / 2, h / 2),
                                        radius = 160f
                                    ),
                                    radius = 160f,
                                    center = Offset(w / 2, h / 2)
                                )

                                drawCircle(
                                    color = colorSecondary.copy(alpha = 0.6f),
                                    radius = 40f,
                                    center = Offset(w / 2, h / 2),
                                    style = Stroke(width = 1.5f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Overlay a neat translucent tag if a reference video is attached
        if (scene.videoUrl != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Video Reference",
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (scene.videoUrl.startsWith("content://")) "Local Video Active" else "Motion: ${scene.videoUrl.substringAfter("motion://").uppercase()}",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineSceneCard(
    scene: VideoScene,
    index: Int,
    isSelected: Boolean,
    isRegenerating: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRegenerate: () -> Unit
) {
    val borderCol = if (isSelected) CyberCyan else DarkOutline
    val borderWeight = if (isSelected) 2.dp else 1.dp
    val textHighlightColor by animateColorAsState(if (isSelected) CyberCyan else IceWhite)

    Card(
        modifier = Modifier
            .width(135.dp)
            .height(145.dp)
            .clickable { onClick() }
            .border(borderWeight, borderCol, RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Header Index & Delete Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCENE ${index + 1}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = textHighlightColor
                    )

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete scene",
                            tint = Color.Red.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Short script preview
                Text(
                    text = scene.scriptText,
                    fontSize = 11.sp,
                    color = GrayText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Camera and duration bottom row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${scene.durationSecs}s",
                        fontSize = 9.sp,
                        color = CyberCyan,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Regenerate Icon Button
                    IconButton(
                        onClick = onRegenerate,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            .size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Regenerate scene with Gemini",
                            tint = CyberViolet,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Processing overlay on individual card
            if (isRegenerating) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = CyberViolet,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
fun ExportingProgressOverlay(
    progress: Float,
    onClose: () -> Unit
) {
    var logsText by remember { mutableStateOf("Initializing exporters...") }
    val isComplete = progress >= 1.0f

    LaunchedEffect(progress) {
        logsText = when {
            progress < 0.2f -> "Loading scene frames from storyboard database..."
            progress < 0.4f -> "Rendering high-fidelity procedural visual assets at 60fps..."
            progress < 0.6f -> "Synthesizing individual voice tracks & merging overlays..."
            progress < 0.8f -> "Combining soundtrack audio channels with FFmpeg multiplexing..."
            progress < 1.0f -> "Compiling final continuous MP4 video package..."
            else -> "Export successfully completed! Movie is ready."
        }
    }

    Card(
        modifier = Modifier
            .width(320.dp)
            .border(1.dp, DarkOutline, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isComplete) {
                Text(
                    text = "Compiling Video",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )

                Spacer(modifier = Modifier.height(20.dp))

                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.size(90.dp),
                    color = CyberCyan,
                    trackColor = DarkOutline,
                    strokeWidth = 6.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = String.format("%.0f%%", progress * 100),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = logsText,
                    fontSize = 11.sp,
                    color = GrayText,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.height(42.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(NeonGreen.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Success",
                        tint = NeonGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Compilation Finished",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "StarAI Video Studio has successfully compiled all scenes into a continuous, high-quality MP4 file.",
                    fontSize = 11.sp,
                    color = GrayText,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { /* Download */ },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Filled.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Download MP4 (1080p)", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { /* Share */ },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSlate),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkOutline, RoundedCornerShape(18.dp))
                ) {
                    Icon(imageVector = Icons.Filled.Share, contentDescription = null, tint = IceWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share to Social Media", color = IceWhite)
                }

                Spacer(modifier = Modifier.height(14.dp))

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .size(36.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = IceWhite)
                }
            }
        }
    }
}
