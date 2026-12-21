package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.molecules.ShowcaseCardSkeleton
import com.codelabs.platform.uikit.compose.ui.organisms.wrapper.FixedGrid

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
    name = "Showcase Skeleton Grid"
)
@Composable
fun ShowcaseSkeletonGridPreview() {
    Column(
        modifier = Modifier
            .padding(MaterialTheme.dimens.distance16dp)
            .fillMaxWidth()
    ) {
        ShowcaseSkeletonGrid(modifier = Modifier.fillMaxWidth())
    }
}


@Composable
fun ShowcaseSkeletonGrid(
    modifier: Modifier = Modifier,
    itemCount: Int = 4,
) {
    FixedGrid(
        modifier = modifier,
        columns = 2,
        horizontalSpacing = MaterialTheme.dimens.distance12dp,
        verticalSpacing = MaterialTheme.dimens.distance12dp
    ) {
        repeat(times = itemCount) {
            ShowcaseCardSkeleton(
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
