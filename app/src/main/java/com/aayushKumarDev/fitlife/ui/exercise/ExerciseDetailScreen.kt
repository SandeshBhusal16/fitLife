package com.aayushKumarDev.fitlife.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.aayushKumarDev.fitlife.data.model.Exercise
import com.aayushKumarDev.fitlife.ui.auth.NeonButton
import com.aayushKumarDev.fitlife.ui.components.GlassCard
import com.aayushKumarDev.fitlife.ui.components.GradientScaffold
import com.aayushKumarDev.fitlife.ui.components.GradientType
import com.aayushKumarDev.fitlife.ui.routine.NeonDeleteDialog
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import com.aayushKumarDev.fitlife.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exerciseId: String,
    routineId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String, String) -> Unit,
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val selectedExercise by viewModel.selectedExercise.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(routineId, exerciseId) {
        viewModel.setRoutineId(routineId)
        viewModel.loadExercise(routineId, exerciseId)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.NavigateBack -> {
                    onNavigateBack()
                }
                else -> { }
            }
        }
    }

    if (showDeleteDialog) {
        NeonDeleteDialog(
            title = "Delete Exercise",
            message = "Are you sure you want to delete this exercise? This action cannot be undone.",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteExercise(exerciseId)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    GradientScaffold(
        gradientType = GradientType.DETAIL,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "EXERCISE DETAILS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark.copy(alpha = 0.5f))
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonCyan
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigateToEdit(routineId, exerciseId) },
                        modifier = Modifier
                            .padding(4.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark.copy(alpha = 0.5f))
                            .border(1.dp, NeonPink.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = NeonPink)
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .padding(4.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceDark.copy(alpha = 0.5f))
                            .border(1.dp, ErrorNeon.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorNeon)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = SpaceBlack.copy(alpha = 0.95f)
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = selectedExercise) {
                is UiState.Loading -> {
                    CircularProgressIndicator(
                        color = NeonPink,
                        strokeWidth = 3.dp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is UiState.Success -> {
                    NeonExerciseDetailContent(
                        exercise = state.data,
                        onToggleDone = { viewModel.toggleDone(state.data) }
                    )
                }

                is UiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.message, color = ErrorNeon)
                        Spacer(modifier = Modifier.height(16.dp))
                        NeonButton(
                            text = "GO BACK",
                            onClick = onNavigateBack,
                            startColor = NeonPurple,
                            endColor = NeonPink,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }

                is UiState.Idle -> { }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NeonExerciseDetailContent(
    exercise: Exercise,
    onToggleDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Exercise image if available
        if (!exercise.imageUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, NeonPink.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = exercise.imageUrl,
                    contentDescription = exercise.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Exercise Name
        Text(
            text = exercise.name.uppercase(),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            ),
            color = NeonPink
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Status Badge
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (exercise.done) NeonGreen else NeonPink)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (exercise.done) "COMPLETED" else "IN PROGRESS",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 2.sp
                ),
                color = if (exercise.done) NeonGreen else NeonPink
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Instructions
        if (exercise.instructions.isNotBlank()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonPurple,
                cornerRadius = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "INSTRUCTIONS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 2.sp
                        ),
                        color = NeonPurple
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = exercise.instructions,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Equipment tags
        if (exercise.equipment.isNotEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonCyan,
                cornerRadius = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "EQUIPMENT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 2.sp
                        ),
                        color = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercise.equipment.forEach { item ->
                            if (item.isNotBlank()) {
                                SuggestionChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            item.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.sp
                                            )
                                        )
                                    },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = NeonCyan.copy(alpha = 0.1f),
                                        labelColor = NeonCyan
                                    ),
                                    border = SuggestionChipDefaults.suggestionChipBorder(
                                        enabled = true,
                                        borderColor = NeonCyan.copy(alpha = 0.3f)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Toggle Done Button
        NeonButton(
            text = if (exercise.done) "MARK INCOMPLETE" else "MARK COMPLETE",
            onClick = onToggleDone,
            startColor = if (exercise.done) NeonPurple else NeonGreen,
            endColor = if (exercise.done) NeonPink else NeonCyan,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
