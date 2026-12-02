package com.sujoy.aashraysetu.Presentation.Screens.Detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Common.AppConstants
import com.sujoy.aashraysetu.Common.formatDate
import com.sujoy.aashraysetu.Common.formatDateTime
import com.sujoy.aashraysetu.Common.inspectionDaysAgo
import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus
import com.sujoy.aashraysetu.Domain.model.Review
import com.sujoy.aashraysetu.Presentation.State.CareHome.CareHomeDetailState
import com.sujoy.aashraysetu.Presentation.ViewModel.CareHomeDetailViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppScaffold
import com.sujoy.aashraysetu.ui.components.AppTextField
import com.sujoy.aashraysetu.ui.components.ErrorView
import com.sujoy.aashraysetu.ui.components.HeroAction
import com.sujoy.aashraysetu.ui.components.HeroHeader
import com.sujoy.aashraysetu.ui.components.IconBadge
import com.sujoy.aashraysetu.ui.components.LoadingView
import com.sujoy.aashraysetu.ui.components.PrimaryButton
import com.sujoy.aashraysetu.ui.components.ScoreRing
import com.sujoy.aashraysetu.ui.components.SecondaryButton
import com.sujoy.aashraysetu.ui.components.StatTile
import com.sujoy.aashraysetu.ui.components.StatusChip
import com.sujoy.aashraysetu.ui.components.Tone
import com.sujoy.aashraysetu.ui.theme.AmberColor
import com.sujoy.aashraysetu.ui.theme.SuccessColor
import java.util.Locale

@Composable
fun CareHomeDetailScreen(
    viewModel: CareHomeDetailViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onEnquire: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val careHome = state.careHome

    LaunchedEffect(Unit) {
        viewModel.loadMyEnquiry()
    }

    if (careHome != null) {
        DetailContent(
            home = careHome,
            state = state,
            onBack = onBack,
            onCodeChange = viewModel::onVisitCodeChange,
            onLogVisit = viewModel::logVisit,
            onStarsChange = viewModel::onStarsChange,
            onCommentChange = viewModel::onReviewCommentChange,
            onSubmitReview = viewModel::submitReview,
            onEnquireClick = { onEnquire(careHome.id) }
        )
    } else {
        AppScaffold(title = "Care home", onBack = onBack) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                if (state.error.isNotBlank()) {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.loadCareHome() }
                    )
                } else {
                    LoadingView(message = "Loading home...")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    home: CareHome,
    state: CareHomeDetailState,
    onBack: () -> Unit,
    onCodeChange: (String) -> Unit,
    onLogVisit: () -> Unit,
    onStarsChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onSubmitReview: () -> Unit,
    onEnquireClick: () -> Unit
) {
    val context = LocalContext.current

    val daysAgo = inspectionDaysAgo(home.lastInspectionAt)
    val overdue =
        daysAgo != null && daysAgo > AppConstants.INSPECTION_OVERDUE_DAYS

    val typeLabel =
        if (home.type == "ORPHAN") "Orphan ashram" else "Old age home"

    val inspectionLabel = when {
        daysAgo == null -> "Not inspected yet"
        overdue -> "Inspection overdue"
        daysAgo == 0 -> "Inspected today"
        else -> "Inspected $daysAgo days ago"
    }

    val inspectionTone = when {
        daysAgo == null -> Tone.NEUTRAL
        overdue -> Tone.BAD
        else -> Tone.GOOD
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        HeroHeader(
            title = home.name.ifBlank { "Unnamed care home" },
            subtitle = "$typeLabel, ${home.address.ifBlank { "Address not provided" }}",
            icon = { HeroAction(text = "Back", onClick = onBack) }
        ) {
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(text = typeLabel, tone = Tone.INFO)
                StatusChip(
                    text = if (home.verified) "Verified by Aashray Setu"
                    else "Not verified yet",
                    tone = if (home.verified) Tone.GOOD else Tone.BAD
                )
            }

            Spacer(Modifier.height(28.dp))
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ---------------- Trust Score ----------------
            AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScoreRing(
                        score = home.trustScore,
                        diameter = 96.dp,
                        strokeWidth = 10.dp,
                        caption = "of 5"
                    )

                    Spacer(Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Trust Score",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (home.trustScore <= 0.0) {
                                "Not rated yet. It appears after the first inspection."
                            } else {
                                "Built from weekly inspections, family reviews " +
                                        "and quick complaint handling."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                ScoreBar(
                    label = "Weekly inspection (50%)",
                    value = "${one(home.inspectionScore)} / 5",
                    fraction = home.inspectionScore / 5.0
                )
                ScoreBar(
                    label = "Family reviews (30%)",
                    value = "${one(home.reviewRating)} / 5" +
                            if (home.reviewCount > 0) " (${home.reviewCount})" else "",
                    fraction = home.reviewRating / 5.0
                )
                ScoreBar(
                    label = "Complaints resolved (20%)",
                    value = "${home.complaintResolutionPercent.toInt()}%",
                    fraction = home.complaintResolutionPercent / 100.0
                )

                StatusChip(text = inspectionLabel, tone = inspectionTone)
            }

            // ---------------- Beds and fee ----------------
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    value = "${home.availableBeds}/${home.totalBeds}",
                    label = "Beds free",
                    modifier = Modifier.weight(1f),
                    tone = if (home.availableBeds > 0) Tone.GOOD else Tone.BAD
                )
                StatTile(
                    value = if (home.monthlyFee <= 0.0) "Free"
                    else "₹${home.monthlyFee.toLong()}",
                    label = if (home.monthlyFee <= 0.0) "No fee" else "per month",
                    modifier = Modifier.weight(1f),
                    tone = Tone.INFO
                )
            }

            Text(
                text = "You can visit any day. No booking is needed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // ---------------- Admission enquiry ----------------
            if (home.type == "ORPHAN") {
                AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        icon = Icons.Default.Info,
                        title = "Child admission and adoption"
                    )
                    Text(
                        text = "Children are admitted through the Child Welfare " +
                                "Committee (CWC) and adopted only through the " +
                                "legal CARA process. Please contact the ashram " +
                                "or your District Child Protection Unit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        icon = Icons.Default.Email,
                        title = "Admission enquiry",
                        subtitle = "Not a booking. The home will contact you."
                    )

                    val enquiry = state.myEnquiry

                    if (enquiry == null) {
                        Text(
                            text = "Send an enquiry for your parent. The home " +
                                    "arranges a meeting before any admission.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryButton(
                            text = "Send admission enquiry",
                            onClick = onEnquireClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "For ${enquiry.parentName}",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            StatusChip(
                                text = EnquiryStatus.label(enquiry.status),
                                tone = enquiryTone(enquiry.status)
                            )
                        }

                        Text(
                            text = "Sent on ${formatDate(enquiry.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        when (enquiry.status) {
                            EnquiryStatus.MEETING_SCHEDULED -> {
                                Text(
                                    text = "Meeting: ${formatDateTime(enquiry.meetingAt)}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (enquiry.adminNote.isNotBlank()) {
                                    Text(
                                        text = "Message from the home: ${enquiry.adminNote}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "Visit the home with your parent and " +
                                            "carry ID and medical papers.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            EnquiryStatus.DECLINED -> {
                                if (enquiry.adminNote.isNotBlank()) {
                                    Text(
                                        text = "Reason from the home: ${enquiry.adminNote}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                PrimaryButton(
                                    text = "Send a new enquiry",
                                    onClick = onEnquireClick,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            EnquiryStatus.ADMITTED ->
                                Text(
                                    text = "Admission is complete.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SuccessColor
                                )

                            else -> Unit
                        }
                    }
                }
            }

            // ---------------- Log your visit ----------------
            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Default.Place,
                    title = "Log your visit",
                    subtitle = "Ask the home staff for today's 6-digit code."
                )

                AppTextField(
                    value = state.visitCode,
                    onValueChange = onCodeChange,
                    label = "Visit code",
                    enabled = !state.isLoggingVisit,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                PrimaryButton(
                    text = "Log my visit",
                    onClick = onLogVisit,
                    enabled = state.visitCode.length == 6,
                    loading = state.isLoggingVisit,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.visitMessage.isNotBlank()) {
                    Text(
                        text = state.visitMessage,
                        color = SuccessColor,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (state.visitError.isNotBlank()) {
                    Text(
                        text = state.visitError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                StatusChip(
                    text = if (state.myVisitCount == 0) {
                        "No visits logged here yet"
                    } else {
                        "Your visits here: ${state.myVisitCount}. " +
                                "Last: ${formatDate(state.lastVisitAt)}"
                    },
                    tone = if (state.myVisitCount == 0) Tone.NEUTRAL else Tone.GOOD
                )
            }

            // ---------------- Rate this home ----------------
            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    icon = Icons.Default.Star,
                    title = "Rate this home",
                    subtitle = "Only families who visited can review."
                )

                if (state.lastVisitId.isBlank()) {
                    Text(
                        text = "Log a visit to this home first. Then you can " +
                                "share your rating here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    StarInput(
                        value = state.reviewStars,
                        onChange = onStarsChange,
                        enabled = !state.isSubmittingReview
                    )

                    AppTextField(
                        value = state.reviewComment,
                        onValueChange = onCommentChange,
                        label = "Your comment (optional)",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        enabled = !state.isSubmittingReview,
                        supportingText = "${state.reviewComment.length} / 500"
                    )

                    PrimaryButton(
                        text = "Submit review",
                        onClick = onSubmitReview,
                        enabled = state.reviewStars in 1..5,
                        loading = state.isSubmittingReview,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.reviewMessage.isNotBlank()) {
                        Text(
                            text = state.reviewMessage,
                            color = SuccessColor,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (state.reviewError.isNotBlank()) {
                        Text(
                            text = state.reviewError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "Submitting again updates your earlier review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ---------------- Family reviews ----------------
            AppCard(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeader(
                    icon = Icons.Default.Star,
                    title = "Family reviews",
                    subtitle = if (state.reviews.isEmpty()) null
                    else "${state.reviews.size} review" +
                            if (state.reviews.size == 1) "" else "s"
                )

                if (state.reviews.isEmpty()) {
                    Text(
                        text = "No reviews yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.reviews.take(10).forEach { review ->
                        ReviewRow(review)
                    }
                }
            }

            // ---------------- Facilities ----------------
            AppCard(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Default.Info, title = "Facilities")

                if (home.facilities.isEmpty()) {
                    Text(
                        text = "Not listed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        home.facilities.forEach { facility ->
                            StatusChip(text = facility, tone = Tone.INFO)
                        }
                    }
                }
            }

            // ---------------- Contact ----------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = "Call",
                    onClick = { openDialer(context, home.phone) },
                    enabled = home.phone.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Navigate",
                    onClick = { openMap(context, home) },
                    enabled = home.latitude != 0.0 || home.longitude != 0.0,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(8.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Small building blocks
// ---------------------------------------------------------------------------

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon = icon, diameter = 40.dp)

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScoreBar(label: String, value: String, fraction: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge
            )
        }

        LinearProgressIndicator(
            progress = { fraction.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun StarInput(
    value: Int,
    onChange: (Int) -> Unit,
    enabled: Boolean
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (star in 1..5) {
            val selected = star <= value
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.12f else 1f,
                label = "star$star"
            )

            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "$star stars",
                tint = if (selected) AmberColor
                else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .clickable(enabled = enabled) { onChange(star) }
                    .padding(5.dp)
            )
        }
    }
}

@Composable
private fun StarsRow(rating: Int, iconSize: Dp = 14.dp) {
    Row {
        for (star in 1..5) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (star <= rating) AmberColor
                else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun ReviewRow(review: Review) {
    val name = review.reviewerName.ifBlank { "Family member" }
    val initial = name.trim().firstOrNull()?.uppercase() ?: "F"

    Row(verticalAlignment = Alignment.Top) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initial,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = formatDate(review.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StarsRow(rating = review.rating.coerceIn(0, 5))

            if (review.comment.isNotBlank()) {
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun enquiryTone(status: String): Tone = when (status) {
    EnquiryStatus.PENDING -> Tone.INFO
    EnquiryStatus.MEETING_SCHEDULED -> Tone.WARN
    EnquiryStatus.ADMITTED -> Tone.GOOD
    EnquiryStatus.DECLINED -> Tone.BAD
    else -> Tone.NEUTRAL
}

private fun one(value: Double): String =
    String.format(Locale.US, "%.1f", value)

private fun openDialer(context: Context, phone: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}"))
        )
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No phone app found.", Toast.LENGTH_SHORT).show()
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