package com.vibecoding.android.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.navigation.Screen
import com.vibecoding.android.presentation.theme.GlassBorder
import com.vibecoding.android.presentation.theme.GlassWhiteStrong
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.util.rememberHaptics

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Tracker : BottomNavItem(Screen.Tracker.route, "Tracker", Icons.Default.Timer)
    data object Journal : BottomNavItem(Screen.Journal.route, "Journal", Icons.Default.Book)
    data object Vault : BottomNavItem(Screen.Vault.route, "Vault", Icons.Default.Folder)
    data object Objectives : BottomNavItem(Screen.Objectives.route, "Objectives", Icons.Default.TaskAlt)
    data object Dashboard : BottomNavItem(Screen.Dashboard.route, "Stats", Icons.Default.BarChart)
    data object Goals : BottomNavItem(Screen.Goals.route, "Goals", Icons.Default.Flag)
    data object Telemetry : BottomNavItem(Screen.Telemetry.route, "Telemetry", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    BottomNavItem.Tracker,
    BottomNavItem.Journal,
    BottomNavItem.Vault,
    BottomNavItem.Objectives,
    BottomNavItem.Dashboard,
    BottomNavItem.Goals,
    BottomNavItem.Telemetry
)

@Composable
fun VibeBottomBar(
    currentRoute: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(GlassWhiteStrong)
                .border(
                    width = 1.dp,
                    color = GlassBorder,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val selected = currentRoute == item.route
                NavItem(
                    item = item,
                    selected = selected,
                    onClick = {
                        haptics.lightClick()
                        onItemSelected(item.route)
                    }
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "nav_item_scale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "nav_item_color"
    )
    val alpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.7f,
        label = "nav_item_alpha"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .alpha(alpha)
            .clip(RoundedCornerShape(16.dp))
            .noRippleClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                modifier = Modifier.size(24.dp),
                tint = contentColor
            )
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Preview
@Composable
private fun VibeBottomBarPreview() {
    VibeCodingTheme {
        VibeBottomBar(
            currentRoute = Screen.Tracker.route,
            onItemSelected = {}
        )
    }
}
