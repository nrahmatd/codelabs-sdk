package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codelabs.platform.uikit.utils.rememberShimmerBrush

@Composable
fun Modifier.shimmerEffect(): Modifier = background(rememberShimmerBrush())
