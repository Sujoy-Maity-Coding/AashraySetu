package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import com.sujoy.aashraysetusuperadmin.Presentation.ViewModel.DashboardViewModel
import com.sujoy.aashraysetusuperadmin.ui.components.AppCard
import com.sujoy.aashraysetusuperadmin.ui.components.AppLogo
import com.sujoy.aashraysetusuperadmin.ui.components.ErrorView
import com.sujoy.aashraysetusuperadmin.ui.components.HeroAction
import com.sujoy.aashraysetusuperadmin.ui.components.HeroHeader
import com.sujoy.aashraysetusuperadmin.ui.components.IconBadge
import com.sujoy.aashraysetusuperadmin.ui.components.LoadingView
import com.sujoy.aashraysetusuperadmin.ui.components.StatTile
import com.sujoy.aashraysetusuperadmin.ui.components.StatusChip
import com.sujoy.aashraysetusuperadmin.ui.components.Tone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    user: StaffUser,
    onOpenCareHomes: () -> Unit,
    onOpenHomeAdmins: () -> Unit,
    onOpenInspectors: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stats = state.stats

    val firstName = user.name.ifBlank { "Super Admin" }.substringBefore(" ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        HeroHeader(
            title = "Hello, $firstName",
            subtitle = "Here is how your network is doing today.",
            icon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLogo(size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Super Admin",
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
                            onRetry = { viewModel.load() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                state.isLoading -> {
                    AppCard {
                        LoadingView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            message = "Loading your dashboard..."
                        )
                    }
                }

                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "${stats.totalHomes}",
                            label = "Care homes",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = "${stats.verifiedHomes}",
                            label = "Verified homes",
                            modifier = Modifier.weight(1f),
                            tone = Tone.GOOD
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "${stats.totalBeds}",
                            label = "Total beds",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = "${stats.freeBeds}",
                            label = "Free beds",
                            modifier = Modifier.weight(1f),
                            tone = if (stats.freeBeds > 0) Tone.GOOD else Tone.WARN
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "${stats.occupancyPercent}%",
                            label = "Occupancy",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = "${stats.activeAdmins}",
                            label = "Active home admins",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "${stats.activeInspectors}",
                            label = "Active inspectors",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            value = "${stats.homesWithoutInspector}",
                            label = "Homes with no inspector",
                            modifier = Modifier.weight(1f),
                            tone = if (stats.homesWithoutInspector > 0) Tone.BAD
                            else Tone.GOOD
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            value = "${stats.overdueInspections}",
                            label = "Overdue inspections",
                            modifier = Modifier.weight(1f),
                            tone = if (stats.overdueInspections > 0) Tone.BAD
                            else Tone.GOOD
                        )
                        StatTile(
                            value = "${stats.neverInspected}",
                            label = "Never inspected",
                            modifier = Modifier.weight(1f),
                            tone = if (stats.neverInspected > 0) Tone.WARN
                            else Tone.GOOD
                        )
                    }

                    Text(
                        text = "Old age homes: ${stats.oldAgeHomes}, " +
                                "Orphan ashrams: ${stats.orphanHomes}" +
                                if (stats.disabledAdmins > 0) {
                                    ", Disabled admins: ${stats.disabledAdmins}"
                                } else {
                                    ""
                                },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = if (stats.attention.isEmpty()) Icons.Default.CheckCircle
                                else Icons.Default.Warning,
                                tone = if (stats.attention.isEmpty()) Tone.GOOD else Tone.WARN,
                                diameter = 40.dp
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Needs attention",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (stats.attention.isEmpty()) "All clear"
                                    else "${stats.attention.size} home" +
                                            if (stats.attention.size == 1) "" else "s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (stats.attention.isEmpty()) {
                            StatusChip(text = "Everything looks good", tone = Tone.GOOD)
                        } else {
                            stats.attention.forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = item.homeName,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        item.issues.forEach { issue ->
                                            StatusChip(text = issue, tone = Tone.BAD)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Manage",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            ManageCard(
                icon = Icons.Default.Home,
                title = "Care homes and rooms",
                subtitle = "Add homes, set fees, rooms and beds",
                onClick = onOpenCareHomes
            )
            ManageCard(
                icon = Icons.Default.Person,
                title = "Home admins",
                subtitle = "Create and control home admin accounts",
                onClick = onOpenHomeAdmins
            )
            ManageCard(
                icon = Icons.Default.CheckCircle,
                title = "Inspectors",
                subtitle = "Create inspectors and assign their homes",
                onClick = onOpenInspectors
            )

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(8.dp)
            )
        }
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