package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NexusViewModel
import com.example.ui.theme.*

@Composable
fun NexusScreen(
    viewModel: NexusViewModel,
    onNavigateToProfiles: () -> Unit,
    onNavigateToScripting: () -> Unit
) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val messages by viewModel.messages.collectAsState()
    var input by remember { mutableStateOf("") }

    // Simulated Hyper-realistic 3D Background with deep dynamic-feeling gradients
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Large subtle background orb representing Gemini-like intelligence field
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberPurple.copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.2f),
                    radius = size.width * 0.9f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.8f),
                    radius = size.width * 0.8f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrightPurple.copy(alpha = 0.1f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.width * 0.6f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .systemBarsPadding()
                .imePadding()
        ) {
            // Glassy 3D Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = NeonBlue, spotColor = CyberPurple)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.primary, 
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "SERAPHIM NEXUS",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                }
                Button(
                    onClick = onNavigateToProfiles,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(activeProfile?.name ?: "No Profile", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
                
                IconButton(onClick = { viewModel.toggleTheme() }) {
                    Icon(
                        if (viewModel.isDarkTheme.collectAsState().value) Icons.Filled.Star else Icons.Filled.Person, // or something angelic
                        contentDescription = "Toggle Theme",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Glassy 3D Modifiers Panel (Expandable or static)
            ModifiersPanel(activeProfile, viewModel)

            Spacer(modifier = Modifier.height(16.dp))

            // Main Chat Area with Glassmorphism
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), Color.Transparent)),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(16.dp)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize(), reverseLayout = false) {
                    if (messages.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Filled.Star, 
                                        contentDescription = null, 
                                        tint = NeonBlue.copy(alpha = 0.5f), 
                                        modifier = Modifier.size(72.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "How can I assist you, Master Fixit?",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    items(messages) { msg ->
                        val isUser = msg.role == "user"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            if (!isUser) {
                                // AI Avatar Diamond / Orb
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .shadow(8.dp, CircleShape, ambientColor = CyberPurple, spotColor = NeonBlue)
                                        .background(
                                            brush = Brush.linearGradient(listOf(CyberPurple, NeonBlue)),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            // 3D Message Bubble
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .shadow(
                                        if (isUser) 6.dp else 2.dp,
                                        RoundedCornerShape(
                                            topStart = 24.dp,
                                            topEnd = 24.dp,
                                            bottomStart = if (isUser) 24.dp else 6.dp,
                                            bottomEnd = if (isUser) 6.dp else 24.dp
                                        ),
                                        ambientColor = if (isUser) NeonBlue else MaterialTheme.colorScheme.onSurface
                                    )
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 24.dp,
                                            topEnd = 24.dp,
                                            bottomStart = if (isUser) 24.dp else 6.dp,
                                            bottomEnd = if (isUser) 6.dp else 24.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) Brush.linearGradient(listOf(CyberPurple.copy(alpha = 0.85f), NeonBlue.copy(alpha = 0.85f)))
                                        else Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)))
                                    )
                                    .border(
                                        1.dp,
                                        if (isUser) Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), Color.Transparent))
                                        else Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), Color.Transparent)),
                                        RoundedCornerShape(
                                            topStart = 24.dp,
                                            topEnd = 24.dp,
                                            bottomStart = if (isUser) 24.dp else 6.dp,
                                            bottomEnd = if (isUser) 6.dp else 24.dp
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                if (msg.isLoading) {
                                    Text(
                                        text = "Measuring the quantum choir of entangled seraphim...",
                                        color = NeonBlue,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        fontSize = 15.sp
                                    )
                                } else {
                                    Text(
                                        text = msg.text,
                                        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp
                                    )
                                }
                            }

                            if (isUser) {
                                Spacer(modifier = Modifier.width(12.dp))
                                // User Avatar
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color.White.copy(alpha = 0.15f), shape = CircleShape)
                                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gemini-style Hyper-realistic Input Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(36.dp), spotColor = NeonBlue.copy(alpha=0.5f))
                    .clip(RoundedCornerShape(36.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), Color.Transparent)),
                        RoundedCornerShape(36.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { 
                        Text("Invoke Angelic Command...", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 15.sp) 
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = NeonBlue
                    ),
                    maxLines = 4
                )
                
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (input.isNotBlank()) Brush.linearGradient(listOf(CyberPurple, NeonBlue)) 
                            else androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.05f))
                        )
                        .clickable(enabled = input.isNotBlank()) {
                            viewModel.sendMessage(input)
                            input = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send, 
                        contentDescription = "Send", 
                        tint = if (input.isNotBlank()) Color.White else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Techy Scripting Link
            TextButton(
                onClick = onNavigateToScripting,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "ACCESS HYPER-SCRIPTING TERMINAL", 
                    color = SeraphimCyan, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 11.sp, 
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ModifiersPanel(profile: com.example.data.UserProfile?, viewModel: NexusViewModel) {
    if (profile == null) return

    var wisdom by remember(profile.wisdomLevel) { mutableFloatStateOf(profile.wisdomLevel) }
    var compassion by remember(profile.compassionLevel) { mutableFloatStateOf(profile.compassionLevel) }
    var justice by remember(profile.justiceLevel) { mutableFloatStateOf(profile.justiceLevel) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0F111A).copy(alpha = 0.5f))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.15f), Color.Transparent)),
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "QUANTUM MODIFIERS", 
                color = Color.White.copy(alpha = 0.9f), 
                fontSize = 12.sp, 
                letterSpacing = 2.sp, 
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.Filled.Star, null, tint = SeraphimCyan, modifier = Modifier.size(16.dp))
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        ModifierSlider3D("Wisdom", wisdom, NeonBlue) { 
            wisdom = it
            viewModel.updateModifiers(wisdom, compassion, justice) 
        }
        ModifierSlider3D("Compassion", compassion, SeraphimCyan) { 
            compassion = it
            viewModel.updateModifiers(wisdom, compassion, justice) 
        }
        ModifierSlider3D("Justice", justice, BrightPurple) { 
            justice = it
            viewModel.updateModifiers(wisdom, compassion, justice) 
        }
    }
}

@Composable
fun ModifierSlider3D(label: String, value: Float, color: Color, onValueChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(36.dp)) {
        Text(
            label, 
            color = Color.White.copy(alpha = 0.9f), 
            modifier = Modifier.weight(0.3f), 
            fontSize = 14.sp
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(0.7f),
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}
