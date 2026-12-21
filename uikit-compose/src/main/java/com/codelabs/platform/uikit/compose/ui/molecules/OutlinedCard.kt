package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.LocalAppDimens

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border: BorderStroke = BorderStroke(
        width = LocalAppDimens.current.distance1dp,
        color = MaterialTheme.colorScheme.outlineVariant
    ),
    elevation: CardElevation = CardDefaults.cardElevation(
        defaultElevation = LocalAppDimens.current.distance0dp
    ),
    content: @Composable (ColumnScope.() -> Unit)
) {
    Card(
        modifier = modifier,
        shape = shape,
        colors = colors,
        border = border,
        elevation = elevation,
        content = content
    )

}

@Composable
fun OutlinedCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    shape: Shape = MaterialTheme.shapes.large,
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border: BorderStroke = BorderStroke(
        width = LocalAppDimens.current.distance1dp,
        color = MaterialTheme.colorScheme.outlineVariant
    ),
    elevation: CardElevation = CardDefaults.cardElevation(
        defaultElevation = LocalAppDimens.current.distance0dp
    ),
    content: @Composable (ColumnScope.() -> Unit)
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = shape,
        colors = colors,
        border = border,
        elevation = elevation,
        content = content
    )
}

@Preview(
    name = "Outlined Card Sample Implementation",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5,
    group = "Components"
)
@Composable
private fun PreviewOutlinedCardGallery() {
    Column(
        modifier = Modifier
            .padding(LocalAppDimens.current.distance16dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.distance16dp)
    ) {
        Text(stringResource(R.string.codelabs_uikit_prev_text_basic_usage_static), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.codelabs_uikit_prev_text_content_static_card),
                modifier = Modifier.padding(LocalAppDimens.current.distance16dp)
            )
        }

        Text(stringResource(R.string.codelabs_uikit_prev_text_title_clickable_version_with_ripple), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { /* Action Here */ }
        ) {
            Row(
                modifier = Modifier
                    .padding(LocalAppDimens.current.distance16dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.codelabs_uikit_prev_text_content_click_me_ripple_effect))
                Icon(painterResource(R.drawable.codelabs_uikit_ic_chevron_end), contentDescription = null)
            }
        }

        Text(
            stringResource(R.string.codelabs_uikit_prev_text_title_medium_complexity),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { /* Action Here */ }
        ) {
            Row(
                modifier = Modifier.padding(LocalAppDimens.current.distance16dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(LocalAppDimens.current.distance40dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.padding(LocalAppDimens.current.distance8dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(LocalAppDimens.current.distance12dp))

                Column {
                    Text(
                        text = stringResource(R.string.codelabs_uikit_prev_text_named_sample),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.codelabs_uikit_prev_text_id_sample),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }

        Text(
            stringResource(R.string.codelabs_uikit_prev_text_super_complex_title),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = LocalAppDimens.current.distance8dp)
        )

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { /* Action */ },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.outlineVariant)
                        .padding(LocalAppDimens.current.distance16dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(LocalAppDimens.current.distance48dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(LocalAppDimens.current.distance12dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.codelabs_uikit_prev_text_named_sample),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            stringResource(R.string.codelabs_uikit_prev_text_id_sample),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        painter = painterResource(R.drawable.codelabs_uikit_ic_chevron_end),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(LocalAppDimens.current.distance16dp),
                    horizontalArrangement = Arrangement.spacedBy(LocalAppDimens.current.distance12dp)
                ) {
                    OutlinedCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(LocalAppDimens.current.distance12dp)) {
                            Text(stringResource(R.string.codelabs_uikit_prev_text_today_target), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(LocalAppDimens.current.distance4dp))
                            Text(stringResource(R.string.codelabs_uikit_prev_text_amount_sample), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    OutlinedCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(LocalAppDimens.current.distance12dp)) {
                            Text(stringResource(R.string.codelabs_uikit_prev_text_total_visits), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(LocalAppDimens.current.distance4dp))
                            Text(stringResource(R.string.codelabs_uikit_prev_text_total_visit), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
