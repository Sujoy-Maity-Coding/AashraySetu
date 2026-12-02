package com.sujoy.aashraysetuadmin.Presentation.Screens.Dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Common.formatDateTime
import com.sujoy.aashraysetuadmin.Common.formatFee
import com.sujoy.aashraysetuadmin.Domain.model.CareHome
import com.sujoy.aashraysetuadmin.Domain.model.StaffUser
import com.sujoy.aashraysetuadmin.Domain.model.VisitCode
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.DashboardViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppLogo
import com.sujoy.aashraysetuadmin.ui.components.ConfirmDialog
import com.sujoy.aashraysetuadmin.ui.components.ErrorView
import com.sujoy.aashraysetuadmin.ui.components.HeroAction
import com.sujoy.aashraysetuadmin.ui.components.HeroHeader
import com.sujoy.aashraysetuadmin.ui.components.IconBadge
import com.sujoy.aashraysetuadmin.ui.components.InitialAvatar
import com.sujoy.aashraysetuadmin.ui.components.LoadingView
import com.sujoy.aashraysetuadmin.ui.components.PrimaryButton
import com.sujoy.aashraysetuadmin.ui.components.ScoreRing
import com.sujoy.aashraysetuadmin.ui.components.SecondaryButton
import com.sujoy.aashraysetuadmin.ui.components.StatTile
import com.sujoy.aashraysetuadmin.ui.components.StatusChip
import com.sujoy.aashraysetuadmin.ui.components.Tone
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun DashboardScreen(
    user: StaffUser,
    onOpenEnquiries: () -> Unit,
    onOpenResidents: () -> Unit,
    onOpenActions: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(user.careHomeId) {
        viewModel.start(user.careHomeId)
    }

    // Refreshes every 30 seconds so an expired code is shown as expired.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val home = state.home
    val firstName = user.name.ifBlank { "Home Admin" }.substringBefore(" ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        HeroHeader(
            title = "Hello, $firstName",
            subtitle = home?.name ?: "Your care home",
            icon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLogo(size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Home Admin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            topActions = {
                HeroAction(text = "Log out", onClick = onLogout)
            }
        ) {
            Spacer(Modifier.height(28.dp))
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                state.error.isNotBlank() -> {
                    AppCard {
                        ErrorView(
                            message = state.error,
                            onRetry = { viewModel.retry() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                state.isLoading || home == null -> {
                    AppCard {
                        LoadingView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            message = "Loading your home..."
                        )
                    }
                }

                else -> {
                    VisitCodeCard(
                        visitCode = state.visitCode,
                        now = now,
                        isGenerating = state.isGenerating,
                        message = state.codeMessage,
                        error = state.codeError,
                        onGenerate = { viewModel.generateCode() }
                    )

                    HomeCard(home = home, now = now)

                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )

                    ManageCard(
                        icon = Icons.Default.Email,
                        title = "Admission enquiries",
                        subtitle = "Schedule meetings and reply to families",
                        onClick = onOpenEnquiries
                    )

                    if (home.type == "OLD_AGE") {
                        ManageCard(
                            icon = Icons.Default.Person,
                            title = "Residents and rooms",
                            subtitle = "Admit, place and discharge residents",
                            onClick = onOpenResidents
                        )
                    } else {
                        AppCard {
                            Text(
                                text = "Children's records are not kept in this " +
                                        "app. Admission and adoption go through " +
                                        "the Child Welfare Committee.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    ManageCard(
                        icon = Icons.Default.Warning,
                        title = "Corrective actions",
                        subtitle = "Respond to issues found by inspectors",
                        onClick = onOpenActions
                    )
                }
            }

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(8.dp)
            )
        }
    }
}

@Composable
private fun VisitCodeCard(
    visitCode: VisitCode?,
    now: Long,
    isGenerating: Boolean,
    message: String,
    error: String,
    onGenerate: () -> Unit
) {
    val active = visitCode != null && visitCode.expiresAt > now
    var confirm by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    if (confirm) {
        ConfirmDialog(
            title = "Create a new code?",
            message = "The current code will stop working straight away. " +
                    "Families who already logged a visit today are not affected.",
            confirmText = "Create new code",
            onConfirm = {
                confirm = false
                onGenerate()
            },
            onDismiss = { confirm = false }
        )
    }

    AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = Icons.Default.Lock, diameter = 40.dp)

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    text = "Today's visit code",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Families type this code to log their visit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (active && visitCode != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = visitCode.code,
                        style = MaterialTheme.typography.displaySmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 8.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Valid until ${formatDateTime(visitCode.expiresAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(
                    text = "Copy code",
                    onClick = {
                        clipboard.setText(AnnotatedString(visitCode.code))
                        Toast.makeText(context, "Code copied.", Toast.LENGTH_SHORT)
                            .show()
                    },
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = if (isGenerating) "Creating..." else "New code",
                    onClick = { confirm = true },
                    enabled = !isGenerating,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Text(
                text = "No active code",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = if (visitCode != null) {
                    "The last code expired at " +
                            formatDateTime(visitCode.expiresAt) + "."
                } else {
                    "Create today's code so families can log their visits."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PrimaryButton(
                text = "Create today's code",
                onClick = onGenerate,
                loading = isGenerating,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (message.isNotBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (error.isNotBlank()) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun HomeCard(home: CareHome, now: Long) {
    val typeLabel =
        if (home.type == "ORPHAN") "Orphan ashram" else "Old age home"

    val daysSince =
        if (home.lastInspectionAt > 0L) {
            ((now - home.lastInspectionAt) / 86_400_000L).toInt().coerceAtLeast(0)
        } else {
            null
        }

    AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialAvatar(name = home.name, diameter = 48.dp)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = home.name.ifBlank { "Unnamed home" },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$typeLabel, ${home.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusChip(
                text = if (home.verified) "Verified" else "Not verified yet",
                tone = if (home.verified) Tone.GOOD else Tone.BAD
            )
            StatusChip(
                text = when {
                    daysSince == null -> "Not inspected yet"
                    daysSince == 0 -> "Inspected today"
                    daysSince > 7 -> "Inspection overdue"
                    else -> "Inspected $daysSince days ago"
                },
                tone = when {
                    daysSince == null -> Tone.NEUTRAL
                    daysSince > 7 -> Tone.BAD
                    else -> Tone.GOOD
                }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            ScoreRing(
                score = home.trustScore,
                diameter = 88.dp,
                strokeWidth = 9.dp,
                caption = "trust"
            )

            Spacer(Modifier.width(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreBar(
                    label = "Inspection (50%)",
                    value = "${one(home.inspectionScore)} / 5",
                    fraction = home.inspectionScore / 5.0
                )
                ScoreBar(
                    label = "Reviews (30%)",
                    value = "${one(home.reviewRating)} / 5" +
                            if (home.reviewCount > 0) " (${home.reviewCount})" else "",
                    fraction = home.reviewRating / 5.0
                )
                ScoreBar(
                    label = "Complaints resolved (20%)",
                    value = "${home.complaintResolutionPercent.toInt()}%",
                    fraction = home.complaintResolutionPercent / 100.0
                )
            }
        }

        Text(
            text = "The score is calculated automatically and cannot be edited.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                value = "${home.availableBeds}/${home.totalBeds}",
                label = "Free beds",
                modifier = Modifier.weight(1f),
                tone = if (home.availableBeds > 0) Tone.GOOD else Tone.BAD
            )
            StatTile(
                value = if (home.monthlyFee <= 0.0) "Free"
                else "₹${home.monthlyFee.toLong()}",
                label = if (home.monthlyFee <= 0.0) "No fee"
                else formatFee(home.monthlyFee).substringAfter("/ "),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ScoreBar(label: String, value: String, fraction: Double) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
            Spacer(Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium
            )
        }

        LinearProgressIndicator(
            progress = { fraction.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun ManageCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon)

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = ">",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun one(value: Double): String =
    String.format(Locale.US, "%.1f", value)