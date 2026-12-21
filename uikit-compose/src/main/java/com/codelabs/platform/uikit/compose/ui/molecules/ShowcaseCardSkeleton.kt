package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.SkeletonLine
import com.codelabs.platform.uikit.utils.rememberShimmerBrush

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
)
@Composable
fun ShowcaseCardSkeletonPreview() {
    ShowcaseCardSkeleton(
        modifier = Modifier
            .padding(all = MaterialTheme.dimens.distance16dp)
            .fillMaxWidth()
    )
}

@Composable
fun ShowcaseCardSkeleton(
    modifier: Modifier = Modifier,
    imageHeight: Dp = MaterialTheme.dimens.distance98dp,
    cornerRadius: Dp = MaterialTheme.dimens.distance16dp,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(size = cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = MaterialTheme.dimens.distance1dp,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = MaterialTheme.dimens.distance0dp)
    ) {
        Column {

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))

            Box(
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.dimens.distance12dp)
                    .fillMaxWidth()
                    .height(imageHeight)
                    .background(
                        brush = rememberShimmerBrush(targetValue = 3000f),
                        shape = RoundedCornerShape(size = MaterialTheme.dimens.distance8dp)
                    )
            )

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = MaterialTheme.dimens.distance1dp
            )

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))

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

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))
        }
    }
}
