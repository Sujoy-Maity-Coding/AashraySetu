package com.sujoy.aashraysetu.Presentation.Screens.Home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetu.Common.AppConstants
import com.sujoy.aashraysetu.Common.formatDistance
import com.sujoy.aashraysetu.Common.formatFee
import com.sujoy.aashraysetu.Common.inspectionDaysAgo
import com.sujoy.aashraysetu.Domain.UseCase.Recommendation.SmartHomeRecommendation
import com.sujoy.aashraysetu.Domain.model.HomeFilter
import com.sujoy.aashraysetu.Domain.model.HomeSort
import com.sujoy.aashraysetu.Presentation.ViewModel.CareHomeViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppLogo
import com.sujoy.aashraysetu.ui.components.AppChip
import com.sujoy.aashraysetu.ui.components.EmptyView
import com.sujoy.aashraysetu.ui.components.ErrorView
import com.sujoy.aashraysetu.ui.components.HeroAction
import com.sujoy.aashraysetu.ui.components.HeroHeader
import com.sujoy.aashraysetu.ui.components.LoadingView
import com.sujoy.aashraysetu.ui.components.ScoreRing
import com.sujoy.aashraysetu.ui.components.StatusChip
import com.sujoy.aashraysetu.ui.components.Tone
import com.sujoy.aashraysetu.Notifications.NotificationSetupEffect
import com.sujoy.aashraysetu.Presentation.Components.MeetingReminderBanner

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: CareHomeViewModel = hiltViewModel(),
    onCareHomeClick: (String) -> Unit,
    onMyActivityClick: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    NotificationSetupEffect()
    val state by viewModel.careHomeState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted =
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val requestLocation: () -> Unit = {
        if (hasLocationPermission(context)) {
            viewModel.fetchLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        if (state.careHomes.isEmpty()) {
            viewModel.getCareHomes()
        }
        if (state.userLocation == null) {
            requestLocation()
        }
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
                title = "Find a trusted care home",
                subtitle = "Every home is inspected weekly by our team.",
                icon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppLogo(size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Aashray Setu",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                },
                topActions = {
                    HeroAction(text = "My activity", onClick = onMyActivityClick)
                    Spacer(Modifier.width(8.dp))
                    HeroAction(text = "Log out", onClick = onLogout)
                }
            ) {
                Spacer(Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    state.isLocating -> "Finding your location..."
                                    state.userLocation != null ->
                                        "Distances from your location"
                                    else ->
                                        "Distances from ${AppConstants.DEFAULT_LOCATION_NAME}"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (state.locationError.isNotBlank()) {
                                Text(
                                    text = state.locationError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFFE0E0)
                                )
                            }
                        }

                        TextButton(
                            onClick = requestLocation,
                            enabled = !state.isLocating,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                            )
                        ) {
                            Text(
                                text = if (state.userLocation != null) "Refresh"
                                else "Use my location"
                            )
                        }
                    }
                }
            }
        }

        item {
            MeetingReminderBanner(
                onOpen = onCareHomeClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        stickyHeader {
            FilterBar(
                filter = state.filter,
                onChange = viewModel::updateFilter
            )
        }

        when {
            state.isLoading -> {
                item {
                    LoadingView(
                        modifier = Modifier
                            .fillParentMaxWidth()
                            .height(220.dp),
                        message = "Finding care homes..."
                    )
                }
            }

            state.error.isNotBlank() -> {
                item {
                    ErrorView(
                        message = state.error,
                        onRetry = { viewModel.getCareHomes() },
                        modifier = Modifier.fillParentMaxWidth()
                    )
                }
            }

            state.careHomes.isEmpty() -> {
                item {
                    EmptyView(
                        title = "No care homes yet",
                        message = "Homes will appear here as soon as they are added.",
                        modifier = Modifier.fillParentMaxWidth()
                    )
                }
            }

            state.recommendations.isEmpty() -> {
                item {
                    EmptyView(
                        title = "No homes match your filters",
                        message = "Try removing a filter to see more homes.",
                        modifier = Modifier.fillParentMaxWidth(),
                        actionText = "Clear filters",
                        onAction = { viewModel.updateFilter(HomeFilter()) }
                    )
                }
            }

            else -> {
                items(
                    items = state.recommendations,
                    key = { it.careHome.id }
                ) { rec ->
                    HomeCard(
                        item = rec,
                        onClick = { onCareHomeClick(rec.careHome.id) }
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

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

@Composable
private fun FilterBar(
    filter: HomeFilter,
    onChange: (HomeFilter) -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppChip(
                    label = "All",
                    selected = filter.type == null,
                    onClick = { onChange(filter.copy(type = null)) }
                )
                AppChip(
                    label = "Old age homes",
                    selected = filter.type == "OLD_AGE",
                    onClick = { onChange(filter.copy(type = "OLD_AGE")) }
                )
                AppChip(
                    label = "Orphan ashrams",
                    selected = filter.type == "ORPHAN",
                    onClick = { onChange(filter.copy(type = "ORPHAN")) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppChip(
                    label = "Free",
                    selected = filter.freeOnly,
                    onClick = { onChange(filter.copy(freeOnly = !filter.freeOnly)) }
                )
                AppChip(
                    label = "Beds available",
                    selected = filter.bedsAvailableOnly,
                    onClick = {
                        onChange(
                            filter.copy(bedsAvailableOnly = !filter.bedsAvailableOnly)
                        )
                    }
                )
                AppChip(
                    label = "Trust 4+",
                    selected = filter.minTrustScore >= 4.0,
                    onClick = {
                        onChange(
                            filter.copy(
                                minTrustScore =
                                if (filter.minTrustScore >= 4.0) 0.0 else 4.0
                            )
                        )
                    }
                )
                AppChip(
                    label = "Best match",
                    selected = filter.sort == HomeSort.BEST_MATCH,
                    onClick = { onChange(filter.copy(sort = HomeSort.BEST_MATCH)) }
                )
                AppChip(
                    label = "Nearest",
                    selected = filter.sort == HomeSort.NEAREST,
                    onClick = { onChange(filter.copy(sort = HomeSort.NEAREST)) }
                )
            }
        }
    }
}

@Composable
private fun HomeCard(
    item: SmartHomeRecommendation.Recommendation,
    onClick: () -> Unit
) {
    val home = item.careHome
    val daysAgo = inspectionDaysAgo(home.lastInspectionAt)
    val overdue =
        daysAgo != null && daysAgo > AppConstants.INSPECTION_OVERDUE_DAYS

    val typeLabel =
        if (home.type == "ORPHAN") "Orphan ashram" else "Old age home"

    AppCard(
        modifier = Modifier.padding(horizontal = 16.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScoreRing(
                score = home.trustScore,
                diameter = 64.dp,
                strokeWidth = 7.dp,
                caption = "trust"
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = home.name.ifBlank { "Unnamed care home" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$typeLabel, ${home.address.ifBlank { "Address not provided" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusChip(
                text = formatDistance(item.distanceKm),
                tone = Tone.NEUTRAL
            )

            if (home.availableBeds > 0) {
                StatusChip(text = "${home.availableBeds} beds free", tone = Tone.GOOD)
            } else {
                StatusChip(text = "No beds free", tone = Tone.BAD)
            }

            StatusChip(text = formatFee(home.monthlyFee), tone = Tone.INFO)

            if (home.verified) {
                StatusChip(text = "Verified", tone = Tone.GOOD)
            }
        }

        StatusChip(
            text = when {
                daysAgo == null -> "Not inspected yet"
                overdue -> "Inspection overdue"
                daysAgo == 0 -> "Inspected today"
                else -> "Inspected $daysAgo days ago"
            },
            tone = when {
                daysAgo == null -> Tone.NEUTRAL
                overdue -> Tone.BAD
                else -> Tone.GOOD
            }
        )
    }
}