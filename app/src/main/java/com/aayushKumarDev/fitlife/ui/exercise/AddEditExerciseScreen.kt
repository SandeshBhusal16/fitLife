package com.aayushKumarDev.fitlife.ui.exercise

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.aayushKumarDev.fitlife.ui.auth.NeonButton
import com.aayushKumarDev.fitlife.ui.auth.neonTextFieldColors
import com.aayushKumarDev.fitlife.ui.components.GlassCard
import com.aayushKumarDev.fitlife.ui.components.GradientScaffold
import com.aayushKumarDev.fitlife.ui.components.GradientType
import com.aayushKumarDev.fitlife.ui.state.UiEvent
import com.aayushKumarDev.fitlife.ui.state.UiState
import com.aayushKumarDev.fitlife.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExerciseScreen(
    routineId: String,
    exerciseId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val exerciseName by viewModel.exerciseName.collectAsState()
    val exerciseInstructions by viewModel.exerciseInstructions.collectAsState()
    val exerciseEquipment by viewModel.exerciseEquipment.collectAsState()
    val selectedImageUri by viewModel.selectedImageUri.collectAsState()
    val existingImageUrl by viewModel.existingImageUrl.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val selectedExercise by viewModel.selectedExercise.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    val isEditing = exerciseId != null

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it) }
    }

    LaunchedEffect(routineId, exerciseId) {
        viewModel.setRoutineId(routineId)
        if (exerciseId != null) {
            viewModel.loadExercise(routineId, exerciseId)
        } else {
            viewModel.prepareForNew()
        }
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

    // Show loading while editing and data is being fetched
    val isLoading = isEditing && selectedExercise is UiState.Loading

    GradientScaffold(
        gradientType = GradientType.FORM,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "EDIT EXERCISE" else "NEW EXERCISE",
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
                            tint = NeonPink
                        )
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
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonPink, strokeWidth = 3.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Form Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = NeonPink,
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        // Image Picker
                        Text(
                            text = "EXERCISE IMAGE",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPink,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val displayImageUri = selectedImageUri ?: existingImageUrl?.let { Uri.parse(it) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(InputBackground)
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(NeonPink.copy(alpha = 0.3f), NeonPurple.copy(alpha = 0.3f))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (displayImageUri != null) {
                                AsyncImage(
                                    model = displayImageUri,
                                    contentDescription = "Exercise image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Remove button
                                IconButton(
                                    onClick = { viewModel.removeImage() },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SpaceBlack.copy(alpha = 0.7f))
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove image",
                                        tint = ErrorNeon,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Image,
                                        contentDescription = "Add image",
                                        tint = NeonPink.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Tap to add image",
                                        color = TextMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Name Field
                        Text(
                            text = "EXERCISE NAME",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPink,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = exerciseName,
                            onValueChange = viewModel::onExerciseNameChange,
                            placeholder = { Text("e.g., Push-ups", color = TextMuted) },
                            leadingIcon = {
                                Icon(Icons.Default.Title, contentDescription = null, tint = NeonPink)
                            },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            singleLine = true,
                            colors = neonTextFieldColors(NeonPink),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Instructions Field
                        Text(
                            text = "INSTRUCTIONS",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPink,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = exerciseInstructions,
                            onValueChange = viewModel::onExerciseInstructionsChange,
                            placeholder = { Text("How to perform this exercise...", color = TextMuted) },
                            leadingIcon = {
                                Icon(Icons.Default.Description, contentDescription = null, tint = NeonPink)
                            },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Next
                            ),
                            minLines = 3,
                            maxLines = 5,
                            colors = neonTextFieldColors(NeonPink),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Equipment Field
                        Text(
                            text = "EQUIPMENT",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPink,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = exerciseEquipment,
                            onValueChange = viewModel::onExerciseEquipmentChange,
                            placeholder = { Text("e.g., Dumbbells, Mat", color = TextMuted) },
                            leadingIcon = {
                                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = NeonPink)
                            },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            singleLine = true,
                            colors = neonTextFieldColors(NeonPink),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Separate multiple items with commas",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Save Button
                NeonButton(
                    text = when {
                        isSaving -> ""
                        isEditing -> "UPDATE EXERCISE"
                        else -> "CREATE EXERCISE"
                    },
                    onClick = { viewModel.saveExercise() },
                    enabled = !isSaving && exerciseName.isNotBlank(),
                    isLoading = isSaving,
                    startColor = NeonPink,
                    endColor = NeonPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
