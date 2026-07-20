package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.VideoProject
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.GrayText
import com.example.ui.theme.IceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    projects: List<VideoProject>,
    onCreateNewClick: () -> Unit,
    onProjectClick: (VideoProject) -> Unit,
    onDeleteProject: (VideoProject) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Futuristic Top Accent Blur Glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CyberViolet.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Branding Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "StarAI Logo",
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "StarAI Video Studio",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = "WHERE INNOVATION MEETS INTELLIGENCE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                IconButton(
                    onClick = { /* Settings context option */ },
                    modifier = Modifier
                        .background(DeepSlate, CircleShape)
                        .border(1.dp, DarkOutline, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = IceWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Quick Create Banner
            Card(
                onClick = onCreateNewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_project_card")
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(CyberViolet, CyberCyan)),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Create AI Video",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate cinematic visuals, scripts, and natural speech from a simple text prompt.",
                            fontSize = 12.sp,
                            color = GrayText,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                Brush.linearGradient(listOf(CyberViolet, CyberCyan)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "New Video",
                            tint = IceWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Advertiser & Earnings Hub
            val totalEarnings = projects.sumOf { it.adEarnings }
            val activeCampaigns = projects.count { it.hasAdCampaign }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Earnings",
                                tint = Color(0xFF81C784),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Advertiser & Earnings Hub",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2E7D32).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "MONETIZED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF81C784),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Ad Revenues",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            Text(
                                text = String.format("$%.2f", totalEarnings),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF81C784),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Active Campaigns",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            Text(
                                text = "$activeCampaigns Campaigns",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = IceWhite,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    
                    if (activeCampaigns > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = "Campaign Info",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val sponsoredProjectsList = projects.filter { it.hasAdCampaign }.joinToString(", ") { it.adPrompt?.split(",")?.firstOrNull() ?: "Ad" }
                                Text(
                                    text = "Sponsoring: $sponsoredProjectsList",
                                    fontSize = 11.sp,
                                    color = GrayText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // History Header
            Text(
                text = "Your Studio Creations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = IceWhite,
                modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
            )

            // Projects List
            if (projects.isEmpty()) {
                EmptyStateView(onCreateNewClick)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(projects, key = { it.id }) { project ->
                        ProjectItemRow(
                            project = project,
                            onClick = { onProjectClick(project) },
                            onDelete = { onDeleteProject(project) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(onCreateClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(DeepSlate, RoundedCornerShape(24.dp))
                .border(1.dp, DarkOutline, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.VideoLibrary,
                contentDescription = "Empty",
                tint = CyberViolet.copy(alpha = 0.6f),
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No Videos Yet",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = IceWhite
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your generated AI masterpieces will appear here. Start creating by entering a simple prompt or full script.",
            fontSize = 13.sp,
            color = GrayText,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onCreateClick,
            colors = ButtonDefaults.buttonColors(containerColor = CyberViolet),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("empty_start_button")
        ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create First Video", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProjectItemRow(
    project: VideoProject,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateString = try {
        val sdf = SimpleDateFormat("MMM d, yyyy · hh:mm a", Locale.getDefault())
        sdf.format(Date(project.createdTime))
    } catch (e: Exception) {
        "Just now"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(CyberViolet.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = "Project",
                            tint = CyberViolet,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = project.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dateString,
                            fontSize = 11.sp,
                            color = GrayText,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete",
                        tint = Color.Red.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Show prompt preview
            Text(
                text = "\"${project.prompt}\"",
                fontSize = 13.sp,
                color = GrayText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (project.hasAdCampaign) {
                    Badge(
                        icon = Icons.Filled.MonetizationOn,
                        text = "Sponsored ($" + String.format("%.2f", project.adEarnings) + ")",
                        tintColor = Color(0xFF81C784)
                    )
                }
                Badge(icon = Icons.Filled.Style, text = project.style)
                Badge(icon = Icons.Filled.AspectRatio, text = project.aspectRatio)
                Badge(icon = Icons.Filled.Schedule, text = project.durationOption)
            }
        }
    }
}

@Composable
fun Badge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tintColor: Color = CyberCyan
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(6.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 10.sp,
            color = IceWhite,
            fontWeight = FontWeight.SemiBold
        )
    }
}
