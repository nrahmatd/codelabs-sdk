package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.utils.rememberShimmerBrush

@Preview
@Composable
private fun SkeletonLinePreview() {
    Column {

        SkeletonLine(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.dimens.distance12dp)
                .fillMaxWidth(fraction = 0.4f)
        )

        Spacer(Modifier.height(height = MaterialTheme.dimens.distance8dp))

        SkeletonLine(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.dimens.distance12dp)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(height = MaterialTheme.dimens.distance4dp))

        SkeletonLine(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.dimens.distance12dp)
                .fillMaxWidth(fraction = 0.7f)
        )

        Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))

        SkeletonLine(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.dimens.distance12dp)
                .fillMaxWidth(fraction = 0.3f)
        )
    }
}

@Composable
fun SkeletonLine(
    modifier: Modifier,
    height: Dp = MaterialTheme.dimens.distance12dp,
    targetValue: Float = 3000f
) {
    val shimmerBrush = rememberShimmerBrush(targetValue = targetValue)

    Box(
        modifier = modifier
            .height(height)
            .background(
                brush = shimmerBrush,
                shape = RoundedCornerShape(size = MaterialTheme.dimens.distance4dp)
            )
    )
}
