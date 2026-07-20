package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Campaign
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.AiProviders
import com.example.data.api.AiModel
import com.example.data.api.ModelType
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GrayText
import com.example.ui.theme.IceWhite
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SpaceObsidian

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectCreationScreen(
    onBackClick: () -> Unit,
    onGenerateProject: (prompt: String, style: String, aspectRatio: String, duration: String, language: String, voiceName: String, modelId: String) -> Unit,
    isGenerating: Boolean,
    isGeneratingScript: Boolean,
    generatedScriptText: String,
    onGenerateScript: (idea: String, contentType: String, style: String, language: String, modelId: String) -> Unit,
    onSetScriptText: (String) -> Unit,
    onClearScript: () -> Unit,
    modifier: Modifier = Modifier
) {
    var prompt by remember { mutableStateOf("") }
    var selectedContentType by remember { mutableStateOf("Stories") }
    var selectedStyle by remember { mutableStateOf("Cinematic") }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedVoice by remember { mutableStateOf("Kore (Male)") }
    var selectedDuration by remember { mutableStateOf("1 Minute") }

    // Modular AI Models Selection State
    var selectedScriptModelId by remember { mutableStateOf("gemini-3.5-flash") }
    var selectedVideoModelId by remember { mutableStateOf("veo-3.1-fast-generate-preview") }
    var selectedImageModelId by remember { mutableStateOf("gemini-2.5-flash-image") }
    var selectedTtsModelId by remember { mutableStateOf("gemini-2.5-flash-preview-tts") }

    var isLangMenuExpanded by remember { mutableStateOf(false) }
    var isVoiceMenuExpanded by remember { mutableStateOf(false) }
    var showAdvancedModels by remember { mutableStateOf(false) }

    val languages = listOf("English", "Hindi", "Marathi", "Spanish", "French", "German", "Japanese", "Portuguese")
    val voices = listOf("Kore (Male)", "Nova (Female)", "Echo (Deep)", "Zephyr (Energetic)")

    val styles = listOf("Cinematic", "Animated", "Realistic", "3D Render", "Documentary", "Educational", "Promotional")
    val contentTypes = listOf("Stories", "Educational", "Advertisements")

    val aspectRatios = listOf(
        AspectRatioOption("16:9", "Cinematic Wide", 1.77f),
        AspectRatioOption("9:16", "Vertical/TikTok", 0.56f),
        AspectRatioOption("1:1", "Square/Instagram", 1.0f)
    )

    val durations = listOf("30 Seconds", "1 Minute", "5 Minutes", "10 Minutes", "Unlimited")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Navigation Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .background(DeepSlate, CircleShape)
                        .border(1.dp, DarkOutline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = IceWhite
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "AI Video Generation",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Short Video Prompt or Story Idea Input Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enter Video Prompt or Story Idea",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = {
                        Text(
                            text = "E.g., A historic documentary about deep ocean exploration, highlighting bioluminescent life and mysterious hydrothermal vents...",
                            fontSize = 13.sp,
                            color = GrayText
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("prompt_input_field"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DeepSlate,
                        unfocusedContainerColor = DeepSlate,
                        focusedBorderColor = CyberViolet,
                        unfocusedBorderColor = DarkOutline,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite
                    ),
                    maxLines = 6
                )

                // Prompt suggestions / quick template
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Need inspiration? Tap suggest spark ⚡",
                        fontSize = 10.sp,
                        color = GrayText
                    )
                    Text(
                        text = "Suggest Idea Spark ⚡",
                        fontSize = 12.sp,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                val samples = listOf(
                                    "A journey inside a highly advanced futuristic cybernetic city during midnight rainfall, cinematic synthwave style.",
                                    "Explain the incredible physics of wormholes and quantum teleportation in a simple, cinematic educational slideshow.",
                                    "A dramatic commercial advertising an ultra-luxurious electric flying sports car called 'Star Cruiser'.",
                                    "A horror story about an abandoned space station with a mysterious sentient golden vine growing in the cockpit."
                                )
                                prompt = samples.shuffled().first()
                            }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Script Generation Section (Interactive Module)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(DeepSlate.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .border(1.dp, DarkOutline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "AI Script Generation Assistant",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite
                )
                Text(
                    text = "Cover stories, education, or advertisements before dividing them into cinematic scenes.",
                    fontSize = 11.sp,
                    color = GrayText,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Content Type Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    contentTypes.forEach { type ->
                        val isSelected = type == selectedContentType
                        val borderCol = if (isSelected) CyberCyan else DarkOutline
                        val bgCol = if (isSelected) CyberCyan.copy(alpha = 0.15f) else DeepSlate

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgCol)
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable { selectedContentType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) CyberCyan else IceWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Generate AI Script Action Button
                Button(
                    onClick = {
                        if (prompt.isNotBlank() && !isGeneratingScript) {
                            onGenerateScript(prompt, selectedContentType, selectedStyle, selectedLanguage, selectedScriptModelId)
                        }
                    },
                    enabled = prompt.isNotBlank() && !isGeneratingScript,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("generate_script_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepSlate,
                        contentColor = CyberCyan,
                        disabledContainerColor = DeepSlate.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f))
                ) {
                    if (isGeneratingScript) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CyberCyan,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GENERATING DETAILED SCRIPT...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("⚡ GENERATE DETAILED AI SCRIPT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                    }
                }

                // AI Script Workspace Edit View
                if (generatedScriptText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SpaceObsidian, RoundedCornerShape(12.dp))
                            .border(1.dp, CyberViolet.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✍️ Edit Generated Video Script",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberViolet
                            )
                            Text(
                                text = "Clear",
                                fontSize = 11.sp,
                                color = GrayText,
                                modifier = Modifier
                                    .clickable { onClearScript() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = generatedScriptText,
                            onValueChange = { onSetScriptText(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("script_workspace_input"),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DeepSlate,
                                unfocusedContainerColor = DeepSlate,
                                focusedBorderColor = CyberViolet,
                                unfocusedBorderColor = DarkOutline,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite
                            ),
                            maxLines = 100
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tip: You can customize any lines above before clicking compile.",
                            fontSize = 10.sp,
                            color = GrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Style Selector Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Select Cinematic Visual Style",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    styles.forEach { style ->
                        val isSelected = style == selectedStyle
                        val bgBrush = if (isSelected) {
                            Brush.horizontalGradient(listOf(CyberViolet, CyberCyan))
                        } else {
                            Brush.linearGradient(listOf(DeepSlate, DeepSlate))
                        }
                        val borderCol = if (isSelected) Color.Transparent else DarkOutline

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(bgBrush)
                                .border(1.dp, borderCol, RoundedCornerShape(20.dp))
                                .clickable { selectedStyle = style }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = style,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Aspect Ratio Selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Choose Visual Aspect Ratio",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    aspectRatios.forEach { option ->
                        val isSelected = option.ratioString == selectedAspectRatio
                        val borderCol = if (isSelected) CyberCyan else DarkOutline

                        Card(
                            onClick = { selectedAspectRatio = option.ratioString },
                            modifier = Modifier
                                .weight(1f)
                                .height(96.dp)
                                .border(1.dp, borderCol, RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepSlate)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = if (option.aspectMultiplier >= 1.0f) 40.dp else (40 * option.aspectMultiplier).dp,
                                            height = if (option.aspectMultiplier <= 1.0f) 40.dp else (40 / option.aspectMultiplier).dp
                                        )
                                        .border(2.dp, if (isSelected) CyberCyan else GrayText, RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.03f))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = option.ratioString,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) CyberCyan else IceWhite
                                )
                                Text(
                                    text = option.label,
                                    fontSize = 8.sp,
                                    color = GrayText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Dropdowns (Language & Voices)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Language Dropdown
                ExposedDropdownMenuBox(
                    expanded = isLangMenuExpanded,
                    onExpandedChange = { isLangMenuExpanded = !isLangMenuExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedLanguage,
                        onValueChange = {},
                        label = { Text("Speech Language", color = GrayText, fontSize = 11.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isLangMenuExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DeepSlate,
                            unfocusedContainerColor = DeepSlate,
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = DarkOutline,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isLangMenuExpanded,
                        onDismissRequest = { isLangMenuExpanded = false },
                        modifier = Modifier.background(DeepSlate)
                    ) {
                        languages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang, color = IceWhite) },
                                onClick = {
                                    selectedLanguage = lang
                                    isLangMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Voice Dropdown
                ExposedDropdownMenuBox(
                    expanded = isVoiceMenuExpanded,
                    onExpandedChange = { isVoiceMenuExpanded = !isVoiceMenuExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedVoice,
                        onValueChange = {},
                        label = { Text("Narrator Voice", color = GrayText, fontSize = 11.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isVoiceMenuExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DeepSlate,
                            unfocusedContainerColor = DeepSlate,
                            focusedBorderColor = CyberViolet,
                            unfocusedBorderColor = DarkOutline,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isVoiceMenuExpanded,
                        onDismissRequest = { isVoiceMenuExpanded = false },
                        modifier = Modifier.background(DeepSlate)
                    ) {
                        voices.forEach { vc ->
                            DropdownMenuItem(
                                text = { Text(vc, color = IceWhite) },
                                onClick = {
                                    selectedVoice = vc
                                    isVoiceMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Duration Selection Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Set Video Duration & Segment Model",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IceWhite,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    durations.forEach { duration ->
                        val isSelected = duration == selectedDuration
                        val borderCol = if (isSelected) CyberViolet else DarkOutline

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CyberViolet.copy(alpha = 0.15f) else DeepSlate)
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable { selectedDuration = duration }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = if (isSelected) CyberViolet else GrayText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = duration,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) CyberViolet else IceWhite,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Modular AI Provider & Models Architecture Config Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Card(
                    onClick = { showAdvancedModels = !showAdvancedModels },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkOutline, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI Models & Providers Selection",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IceWhite
                                )
                            }
                            Icon(
                                imageVector = if (showAdvancedModels) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = GrayText
                            )
                        }

                        if (showAdvancedModels) {
                            Spacer(modifier = Modifier.height(16.dp))

                            // Script Generation Select
                            Text(
                                text = "Script & Reasoning Model",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            AiProviders.scriptModels.forEach { model ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedScriptModelId == model.id) CyberViolet.copy(alpha = 0.15f) else Color.Transparent)
                                        .clickable { selectedScriptModelId = model.id }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .border(1.5.dp, if (selectedScriptModelId == model.id) CyberViolet else GrayText, CircleShape)
                                            .background(if (selectedScriptModelId == model.id) CyberViolet else Color.Transparent, CircleShape)
                                            .padding(3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(model.name, color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(model.description, color = GrayText, fontSize = 9.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Video Synthesis Select
                            Text(
                                text = "Video Synthesis Model",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            AiProviders.videoModels.forEach { model ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedVideoModelId == model.id) CyberCyan.copy(alpha = 0.15f) else Color.Transparent)
                                        .clickable { selectedVideoModelId = model.id }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .border(1.5.dp, if (selectedVideoModelId == model.id) CyberCyan else GrayText, CircleShape)
                                            .background(if (selectedVideoModelId == model.id) CyberCyan else Color.Transparent, CircleShape)
                                            .padding(3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(model.name, color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(model.description, color = GrayText, fontSize = 9.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Image Generation Select
                            Text(
                                text = "Image Storyboard Model",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            AiProviders.imageModels.forEach { model ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedImageModelId == model.id) CyberViolet.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { selectedImageModelId = model.id }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .border(1.5.dp, if (selectedImageModelId == model.id) CyberViolet else GrayText, CircleShape)
                                            .background(if (selectedImageModelId == model.id) CyberViolet else Color.Transparent, CircleShape)
                                            .padding(3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(model.name, color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(model.description, color = GrayText, fontSize = 9.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // TTS Model Select
                            Text(
                                text = "Text-to-Speech Vocal Synth",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            AiProviders.ttsModels.forEach { model ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedTtsModelId == model.id) CyberCyan.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { selectedTtsModelId = model.id }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .border(1.5.dp, if (selectedTtsModelId == model.id) CyberCyan else GrayText, CircleShape)
                                            .background(if (selectedTtsModelId == model.id) CyberCyan else Color.Transparent, CircleShape)
                                            .padding(3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(model.name, color = IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(model.description, color = GrayText, fontSize = 9.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }

        // Generate Action Floating Footer Panel
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, SpaceObsidian.copy(alpha = 0.95f))
                    )
                )
                .padding(16.dp)
        ) {
            val useScript = generatedScriptText.isNotBlank()
            val finalPrompt = if (useScript) generatedScriptText else prompt

            Button(
                onClick = {
                    if (finalPrompt.isNotBlank()) {
                        onGenerateProject(
                            finalPrompt,
                            selectedStyle,
                            selectedAspectRatio,
                            selectedDuration,
                            selectedLanguage,
                            selectedVoice.substringBefore(" "),
                            selectedScriptModelId // dynamic storyboard/parsing reasoning model
                        )
                    }
                },
                enabled = finalPrompt.isNotBlank() && !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("generate_video_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberViolet,
                    disabledContainerColor = CyberViolet.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = IceWhite
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (useScript) "GENERATE STORYBOARD FROM SCRIPT" else "COMPILE STUDIO STORYBOARD",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = IceWhite
                )
            }
        }

        // Immersive AI Generator Overlay Panel
        if (isGenerating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceObsidian.copy(alpha = 0.9f))
                    .clickable(enabled = false) {}, // consume taps
                contentAlignment = Alignment.Center
            ) {
                LoadingOverlayContent()
            }
        }
    }
}

@Composable
fun LoadingOverlayContent() {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    // Dynamic rotating ticker messages
    var messageIndex by remember { mutableStateOf(0) }
    val loadingMessages = listOf(
        "Initializing StarAI Video Sandboxes...",
        "Calling server-side Gemini AI APIs...",
        "Composing complete narrative dialog scripts...",
        "Dividing story sequence into structured scenes...",
        "Creating cinematic camera pans & transitions...",
        "Synchronizing Text-To-Speech vocals and music..."
    )

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(2000)
            messageIndex = (messageIndex + 1) % loadingMessages.size
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(24.dp)
    ) {
        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(80.dp)
                    .rotate(rotation.value),
                color = CyberViolet,
                strokeWidth = 4.dp
            )
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "StarAI Video Director",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = IceWhite
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = loadingMessages[messageIndex],
            fontSize = 14.sp,
            color = GrayText,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.height(40.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(DeepSlate.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .border(1.dp, DarkOutline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(NeonGreen, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Processing segments asynchronously",
                fontSize = 11.sp,
                color = IceWhite,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

data class AspectRatioOption(
    val ratioString: String,
    val label: String,
    val aspectMultiplier: Float
)
