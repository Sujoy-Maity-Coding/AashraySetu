package com.sujoy.aashraysetusuperadmin.Presentation.Screens.Inspector

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.ui.components.SelectRow

@Composable
fun HomeCheckList(
    homes: List<CareHome>,
    selected: Set<String>,
    enabled: Boolean,
    onToggle: (String) -> Unit
) {
    if (homes.isEmpty()) {
        Text(
            text = "No care homes yet. Add homes first.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        homes.forEach { home ->
            SelectRow(
                title = home.name.ifBlank { "Unnamed home" },
                subtitle = home.address,
                selected = home.id in selected,
                multi = true,
                enabled = enabled,
                onClick = { onToggle(home.id) }
            )
        }
    }
}