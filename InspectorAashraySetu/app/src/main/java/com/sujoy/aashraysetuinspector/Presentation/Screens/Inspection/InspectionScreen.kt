package com.sujoy.aashraysetuinspector.Presentation.Screens.Inspection

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection.EvaluateCheckInUseCase
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.model.CheckInResult
import com.sujoy.aashraysetuinspector.Domain.model.InspectionCategory
import com.sujoy.aashraysetuinspector.Domain.model.InspectionChecklist
import com.sujoy.aashraysetuinspector.Domain.model.InspectionScoring
import com.sujoy.aashraysetuinspector.Presentation.State.Inspection.InspectionStage
import com.sujoy.aashraysetuinspector.Presentation.ViewModel.InspectionViewModel
import com.sujoy.aashraysetuinspector.ui.components.AppCard
import com.sujoy.aashraysetuinspector.ui.components.AppScaffold
import com.sujoy.aashraysetuinspector.ui.components.AppTextField
import com.sujoy.aashraysetuinspector.ui.components.ConfirmDialog
import com.sujoy.aashraysetuinspector.ui.components.ErrorView
import com.sujoy.aashraysetuinspector.ui.components.IconBadge
import com.sujoy.aashraysetuinspector.ui.components.InitialAvatar
import com.sujoy.aashraysetuinspector.ui.components.LoadingView
import com.sujoy.aashraysetuinspector.ui.components.PrimaryButton
import com.sujoy.aashraysetuinspector.ui.components.ScoreRing
import com.sujoy.aashraysetuinspector.ui.components.SecondaryButton
import com.sujoy.aashraysetuinspector.ui.components.StatusChip
import com.sujoy.aashraysetuinspector.ui.components.Tone
import com.sujoy.aashraysetuinspector.ui.theme.AmberColor
import com.sujoy.aashraysetuinspector.ui.theme.SuccessColor
import com.sujoy.aashraysetuinspector.ui.theme.SuccessContainer

@Composable
fun InspectionScreen(
    viewModel: InspectionViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmLeave by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            viewModel.checkLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            viewModel.checkLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val checklistOpen =
        state.stage == InspectionStage.CHECKLIST && !state.isSubmitting

    val onBackRequest: () -> Unit = {
        if (checklistOpen) confirmLeave = true else onBack()
    }

    BackHandler(enabled = checklistOpen) {
        confirmLeave = true
    }

    if (confirmLeave) {
        ConfirmDialog(
            title = "Leave this inspection?",
            message = "Your scores will be lost and you will need to check " +
                    "in again.",
            confirmText = "Leave",
            dismissText = "Keep going",
            destructive = true,
            onConfirm = {
                confirmLeave = false
                onBack()
            },
            onDismiss = { confirmLeave = false }
        )
    }

    val home = state.home

    AppScaffold(
        title = "Inspection",
        onBack = if (state.stage != InspectionStage.DONE) onBackRequest else null
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoadingHome -> {
                    LoadingView(
                        modifier = Modifier.align(Alignment.Center),
                        message = "Loading home..."
                    )
                }

                state.homeError.isNotBlank() || home == null -> {
                    ErrorView(
                        message = state.homeError.ifBlank { "Home not found." },
                        onRetry = null,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.stage == InspectionStage.CHECK_IN -> {
                    CheckInStage(
                        home = home,
                        isLocating = state.isLocating,
                        checkIn = state.checkIn,
                        error = state.error,
                        onCheck = requestLocation,
                        onStart = { viewModel.startInspection() },
                        onNavigate = { openMap(context, home) }
                    )
                }

                state.stage == InspectionStage.CHECKLIST -> {
                    ChecklistStage(
                        home = home,
                        scores = state.scores,
                        comments = state.comments,
                        remarks = state.remarks,
                        isSubmitting = state.isSubmitting,
                        error = state.error,
                        onScore = viewModel::onScoreChange,
                        onComment = viewModel::onCommentChange,
                        onRemarks = viewModel::onRemarksChange,
                        onSubmit = viewModel::submit
                    )
                }

                else -> {
                    DoneStage(
                        homeName = home.name,
                        score = state.finalScore,
                        onDone = onDone
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Stage 1: GPS check-in
// ---------------------------------------------------------------------------

@Composable
private fun CheckInStage(
    home: CareHome,
    isLocating: Boolean,
    checkIn: CheckInResult?,
    error: String,
    onCheck: () -> Unit,
    onStart: () -> Unit,
    onNavigate: () -> Unit
) {
    val typeLabel =
        if (home.type == "ORPHAN") "Orphan ashram" else "Old age home"

    val verified = checkIn?.verified == true
    val limit = EvaluateCheckInUseCase.MAX_DISTANCE_METERS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(name = home.name, diameter = 52.dp)

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = home.name.ifBlank { "Unnamed home" },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "$typeLabel, ${home.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusChip(text = "1. Check in", tone = Tone.INFO)
                StatusChip(text = "2. Checklist", tone = Tone.NEUTRAL)
                StatusChip(text = "3. Submit", tone = Tone.NEUTRAL)
            }
        }

        AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Default.LocationOn,
                    tone = when {
                        checkIn == null -> Tone.INFO
                        verified -> Tone.GOOD
                        else -> Tone.BAD
                    }
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Check in at the home",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "You must be within $limit metres of the home. " +
                                "This proves the inspection was done on site. " +
                                "Your location is saved with the report.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (checkIn != null) {
                val inRange = checkIn.distanceMeters <= limit
                val meterColor = if (inRange) SuccessColor
                else MaterialTheme.colorScheme.error

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (verified) SuccessContainer
                    else MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = checkIn.message,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (verified) SuccessColor
                            else MaterialTheme.colorScheme.error
                        )

                        if (home.latitude != 0.0 || home.longitude != 0.0) {
                            Text(
                                text = "${checkIn.distanceMeters} m from the home " +
                                        "(limit $limit m)",
                                style = MaterialTheme.typography.bodySmall,
                                color = meterColor
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (checkIn.distanceMeters / limit.toFloat())
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = meterColor,
                                trackColor = Color.White
                            )
                        }
                    }
                }
            }

            if (error.isNotBlank()) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (verified) {
                SecondaryButton(
                    text = if (isLocating) "Finding your location..." else "Check again",
                    onClick = onCheck,
                    enabled = !isLocating,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = if (checkIn == null) "Check my location" else "Check again",
                    onClick = onCheck,
                    loading = isLocating,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        PrimaryButton(
            text = "Start inspection",
            onClick = onStart,
            enabled = verified,
            modifier = Modifier.fillMaxWidth()
        )

        SecondaryButton(
            text = "Navigate to the home",
            onClick = onNavigate,
            enabled = home.latitude != 0.0 || home.longitude != 0.0,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.navigationBarsPadding())
    }
}

// ---------------------------------------------------------------------------
// Stage 2: checklist
// ---------------------------------------------------------------------------

@Composable
private fun ChecklistStage(
    home: CareHome,
    scores: Map<String, Int>,
    comments: Map<String, String>,
    remarks: String,
    isSubmitting: Boolean,
    error: String,
    onScore: (String, Int) -> Unit,
    onComment: (String, String) -> Unit,
    onRemarks: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val total = InspectionChecklist.CATEGORIES.size
    val answered = InspectionChecklist.CODES.count { it in scores }
    val average = InspectionScoring.average(scores)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScoreRing(
                    score = average,
                    diameter = 80.dp,
                    strokeWidth = 8.dp,
                    caption = "average"
                )

                Spacer(Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = home.name.ifBlank { "Unnamed home" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Scored $answered of $total areas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { answered / total.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                }
            }

            Text(
                text = "Score each area from 1 (very poor) to 5 (excellent). " +
                        "Give a short comment for any score of " +
                        "${InspectionChecklist.LOW_SCORE} or below.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        InspectionChecklist.CATEGORIES.forEachIndexed { index, category ->
            CategoryCard(
                number = index + 1,
                category = category,
                score = scores[category.code],
                comment = comments[category.code].orEmpty(),
                enabled = !isSubmitting,
                onScore = { onScore(category.code, it) },
                onComment = { onComment(category.code, it) }
            )
        }

        AppCard {
            AppTextField(
                value = remarks,
                onValueChange = onRemarks,
                label = "Overall remarks (optional)",
                singleLine = false,
                minLines = 2,
                maxLines = 5,
                enabled = !isSubmitting
            )
        }

        if (error.isNotBlank()) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        PrimaryButton(
            text = "Submit inspection",
            onClick = onSubmit,
            enabled = answered == total,
            loading = isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun CategoryCard(
    number: Int,
    category: InspectionCategory,
    score: Int?,
    comment: String,
    enabled: Boolean,
    onScore: (Int) -> Unit,
    onComment: (String) -> Unit
) {
    AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$number",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = category.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (value in 1..5) {
                ScoreDot(
                    number = value,
                    selected = score == value,
                    enabled = enabled,
                    onClick = { onScore(value) }
                )
            }
        }

        if (score != null) {
            Text(
                text = InspectionChecklist.scoreLabel(score),
                style = MaterialTheme.typography.labelLarge,
                color = scoreColor(score)
            )
        }

        AnimatedVisibility(
            visible = score != null && score <= InspectionChecklist.LOW_SCORE
        ) {
            AppTextField(
                value = comment,
                onValueChange = onComment,
                label = "What is wrong? (required)",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                enabled = enabled
            )
        }
    }
}

@Composable
private fun ScoreDot(
    number: Int,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val color = scoreColor(number)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        label = "scoreDot$number"
    )

    Surface(
        modifier = Modifier
            .size(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (selected) color else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null
        else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun scoreColor(score: Int): Color = when {
    score <= InspectionChecklist.LOW_SCORE -> MaterialTheme.colorScheme.error
    score == 3 -> AmberColor
    else -> SuccessColor
}

// ---------------------------------------------------------------------------
// Stage 3: done
// ---------------------------------------------------------------------------

@Composable
private fun DoneStage(
    homeName: String,
    score: Double,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ScoreRing(
            score = score,
            diameter = 160.dp,
            strokeWidth = 14.dp,
            caption = "of 5"
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Inspection submitted",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = homeName,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "The home's Trust Score will update in a few seconds.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = "Back to my plan",
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

private fun openMap(context: Context, home: CareHome) {
    val uri = Uri.parse(
        "geo:${home.latitude},${home.longitude}" +
                "?q=${home.latitude},${home.longitude}(${Uri.encode(home.name)})"
    )
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No maps app found.", Toast.LENGTH_SHORT).show()
    }
}