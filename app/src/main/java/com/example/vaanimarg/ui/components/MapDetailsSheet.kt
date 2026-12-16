package com.example.vaanimarg.ui.components

import androidx.compose.runtime.Composable
import com.example.vaanimarg.ui.VaaniMargViewModel

@Composable
fun MapDetailsSheet(
    viewModel: VaaniMargViewModel,
    onDismiss: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    MapLayersSheet(
        viewModel = viewModel,
        onDismiss = onDismiss,
        modifier = modifier
    )
}
