package com.bedirhandroid.core.designsystem.component

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bedirhandroid.core.designsystem.R
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons
import com.bedirhandroid.core.designsystem.theme.SpaceNewsTheme

/**
 * Uygulama genelinde kullanilan TopAppBar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceNewsTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String? = null,
    onNavigationClick: () -> Unit = {},
    actions: @Composable () -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        modifier = modifier,
        navigationIcon = {
            if (navigationIcon != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = navigationIconContentDescription
                    )
                }
            }
        },
        actions = { actions() },
        colors = colors,
        scrollBehavior = scrollBehavior
    )
}

/**
 * Geri butonlu TopAppBar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceNewsDetailTopAppBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    SpaceNewsTopAppBar(
        title = title,
        modifier = modifier,
        navigationIcon = SpaceNewsIcons.Back,
        navigationIconContentDescription = stringResource(R.string.back),
        onNavigationClick = onBackClick,
        actions = actions,
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun SpaceNewsTopAppBarPreview() {
    SpaceNewsTheme {
        SpaceNewsTopAppBar(
            title = "Uzay Haberleri"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun SpaceNewsDetailTopAppBarPreview() {
    SpaceNewsTheme {
        SpaceNewsDetailTopAppBar(
            title = "Haber Detayi",
            onBackClick = {}
        )
    }
}
