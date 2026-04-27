package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun NavigationDrawerItems(
    modifier: Modifier,
    selected: Boolean,
    index: Int,
    label: String = "",
    icon: ImageVector,
    onItemClick: (Int) -> Unit
) {

    // Animation couleurs
    val bgColor by animateColorAsState(
        targetValue = if (selected)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        else
            Color.Transparent
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.onSurface
    )


    // Animation taille icône
    val iconSize by animateDpAsState(
        targetValue = if (selected) 32.dp else 22.dp
    )
    NavigationDrawerItem(
        shape = RectangleShape,
        label = {
            Text(
                text = label,
                style = if (selected) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold) else MaterialTheme.typography.bodySmall,
                color = contentColor,
            )
        },
        selected = selected,
        onClick = { onItemClick(index) },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = bgColor,
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier

    )
}