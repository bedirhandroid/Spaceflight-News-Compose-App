package com.bedirhandroid.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bedirhandroid.core.designsystem.theme.SpaceNewsTheme
import com.bedirhandroid.core.designsystem.R
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons

/**
 * Animasyonlu favori butonu.
 */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val description = contentDescription ?: if (isFavorite) {
        stringResource(R.string.remove_from_favorites)
    } else {
        stringResource(R.string.add_to_favorites)
    }
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val tint by animateColorAsState(
        targetValue = if (isFavorite) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "tint"
    )

    IconButton(
        onClick = onClick,
        modifier = modifier.scale(scale)
    ) {
        Icon(
            imageVector = if (isFavorite) {
                SpaceNewsIcons.FavoriteSelected
            } else {
                SpaceNewsIcons.FavoriteUnselected
            },
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteButtonUnselectedPreview() {
    SpaceNewsTheme {
        FavoriteButton(
            isFavorite = false,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteButtonSelectedPreview() {
    SpaceNewsTheme {
        FavoriteButton(
            isFavorite = true,
            onClick = {}
        )
    }
}
