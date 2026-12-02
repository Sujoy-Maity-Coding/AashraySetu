package com.sujoy.aashraysetuinspector.Presentation.Screens.Dashboard

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuinspector.Common.formatDate
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.model.HomeTask
import com.sujoy.aashraysetuinspector.Domain.model.InspectionStatus
import com.sujoy.aashraysetuinspector.Domain.model.StaffUser
import com.sujoy.aashraysetuinspector.Presentation.ViewModel.DashboardViewModel
import com.sujoy.aashraysetuinspector.ui.components.AppCard
import com.sujoy.aashraysetuinspector.ui.components.AppLogo
import com.sujoy.aashraysetuinspector.ui.components.EmptyView
import com.sujoy.aashraysetuinspector.ui.components.ErrorView
import com.sujoy.aashraysetuinspector.ui.components.HeroAction
import com.sujoy.aashraysetuinspector.ui.components.HeroHeader
import com.sujoy.aashraysetuinspector.ui.components.IconBadge
import com.sujoy.aashraysetuinspector.ui.components.InitialAvatar
import com.sujoy.aashraysetuinspector.ui.components.LoadingView
import com.sujoy.aashraysetuinspector.ui.components.PrimaryButton
import com.sujoy.aashraysetuinspector.ui.components.SecondaryButton
import com.sujoy.aashraysetuinspector.ui.components.StatusChip
import com.sujoy.aashraysetuinspector.ui.components.Tone

@Composable
fun DashboardScreen(
    user: StaffUser,
    onInspect: (String) -> Unit,
    onHistory: (String) -> Unit,
    onOpenFollowUps: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(user.assignedHomeIds) {
        viewModel.start(user.assignedHomeIds)
    }

    val plan = state.plan
    val firstName = user.name.ifBlank { "Inspector" }.substringBefore(" ")
    val hasHomes = user.assignedHomeIds.isNotEmpty()
    val ready = hasHomes && !state.isLoading && state.error.isBlank()

    val subtitle = when {
        !hasHomes -> "No homes assigned yet"
        state.isLoading -> "Loading your plan..."
        plan.needNow > 0 ->
            "${plan.needNow} " +
                    (if (plan.needNow == 1) "home needs" else "homes need") +
                    " inspection now"
        plan.dueSoon > 0 -> "${plan.dueSoon} due soon"
        else -> "All your homes are up to date"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeroHeader(
                title = "Hello, $firstName",
                subtitle = subtitle,
                icon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppLogo(size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Inspector",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                topActions = {
                    HeroAction(text = "Log out", onClick = onLogout)
                }
            ) {
                if (ready) {
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroStat(
                            value = "${plan.needNow}",
                            label = "Inspect now",
                            highlight = plan.needNow > 0,
                            modifier = Modifier.weight(1f)
                        )
                        HeroStat(
                            value = "${plan.dueSoon}",
                            label = "Due soon",
                            modifier = Modifier.weight(1f)
                        )
                        HeroStat(
                            value = "${plan.upToDate}",
                            label = "Up to date",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }

        if (hasHomes) {
            item {
                AppCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = onOpenFollowUps
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            icon = Icons.Default.CheckCircle,
                            tone = if (state.fixesToVerify > 0) Tone.WARN else Tone.INFO
                        )

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Follow-ups",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (state.fixesToVerify > 0) {
                                    "${state.fixesToVerify} " +
                                            (if (state.fixesToVerify == 1) "fix is" else "fixes are") +
                                            " waiting for your check"
                                } else {
                                    "Check fixes reported by home admins"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (state.fixesToVerify > 0) {
                            StatusChip(
                                text = "${state.fixesToVerify}",
                                tone = Tone.WARN
                            )
                        } else {
                            Text(
                                text = ">",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        when {
            !hasHomes -> {
                item {
                    EmptyView(
                        title = "No homes assigned yet",
                        message = "Contact the system owner to get homes assigned.",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            state.error.isNotBlank() -> {
                item {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.retry() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            state.isLoading -> {
                item {
                    LoadingView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        message = "Loading your homes..."
                    )
                }
            }

            else -> {
                item {
                    Text(
                        text = "Every home must be inspected at least once " +
                                "every 7 days. The most urgent homes are at " +
                                "the top.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                items(items = plan.tasks, key = { it.home.id }) { task ->
                    TaskCard(
                        task = task,
                        onCall = { dial(context, task.home.phone) },
                        onNavigate = { openMap(context, task.home) },
                        onInspect = { onInspect(task.home.id) },
                        onHistory = { onHistory(task.home.id) }
                    )
                }
            }
        }

        item {
            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(12.dp)
            )
        }
    }
}

@Composable
private fun HeroStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) Color.White else Color.White.copy(alpha = 0.16f),
        contentColor = if (highlight) MaterialTheme.colorScheme.primary else Color.White
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: HomeTask,
    onCall: () -> Unit,
    onNavigate: () -> Unit,
    onInspect: () -> Unit,
    onHistory: () -> Unit
) {
    val home = task.home
    val typeLabel =
        if (home.type == "ORPHAN") "Orphan ashram" else "Old age home"

    AppCard(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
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

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusChip(text = statusText(task), tone = statusTone(task.status))

            if (home.lastInspectionAt > 0L) {
                StatusChip(
                    text = "Last: ${formatDate(home.lastInspectionAt)}",
                    tone = Tone.NEUTRAL
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(
                text = "Call",
                onClick = onCall,
                enabled = home.phone.isNotBlank(),
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "Navigate",
                onClick = onNavigate,
                enabled = home.latitude != 0.0 || home.longitude != 0.0,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "History",
                onClick = onHistory,
                modifier = Modifier.weight(1f)
            )
        }

        PrimaryButton(
            text = "Start inspection",
            onClick = onInspect,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun statusTone(status: InspectionStatus): Tone = when (status) {
    InspectionStatus.NEVER, InspectionStatus.OVERDUE -> Tone.BAD
    InspectionStatus.DUE_SOON -> Tone.WARN
    InspectionStatus.OK -> Tone.GOOD
}

private fun statusText(task: HomeTask): String = when (task.status) {
    InspectionStatus.NEVER -> "Never inspected"

    InspectionStatus.OVERDUE ->
        "Overdue: last inspected ${task.daysSince ?: 0} days ago"

    InspectionStatus.DUE_SOON -> when (task.daysLeft ?: 0) {
        0 -> "Due today"
        1 -> "Due in 1 day"
        else -> "Due in ${task.daysLeft} days"
    }

    InspectionStatus.OK ->
        if ((task.daysSince ?: 0) == 0) "Inspected today"
        else "Inspected ${task.daysSince} days ago"
}

private fun dial(context: Context, phone: String) {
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