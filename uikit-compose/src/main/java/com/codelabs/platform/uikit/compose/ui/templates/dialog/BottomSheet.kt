package com.codelabs.platform.uikit.compose.ui.templates.dialog

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    title: String = "",
    titleTextAlign: TextAlign = TextAlign.Center,
    showDragHandler: Boolean = true,
    showDivider: Boolean = true,
    showCloseButton: Boolean = true,
    shape: RoundedCornerShape = RoundedCornerShape(
        topStart = MaterialTheme.shapes.extraLarge.topStart,
        topEnd = MaterialTheme.shapes.extraLarge.topEnd,
        bottomStart = CornerSize(0.dp),
        bottomEnd = CornerSize(0.dp),
    ),
    style: TextStyle = MaterialTheme.typography.titleLarge,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = UiKitTheme.spacing
    ModalBottomSheet(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = shape,
        dragHandle = if (showDragHandler) ({ BottomSheetDefaults.DragHandle() }) else null,
    ) {
        if (title.isNotBlank() || showCloseButton) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.cardPadding, vertical = spacing.compactGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showCloseButton && titleTextAlign == TextAlign.Center) {
                    Spacer(Modifier.width(spacing.minimumTouchTarget))
                }
                if (title.isBlank()) {
                    Spacer(Modifier.weight(1f))
                } else {
                    Text(
                        title,
                        modifier = Modifier.weight(1f).semantics { heading() },
                        textAlign = titleTextAlign,
                        style = style,
                    )
                }
                if (showCloseButton) {
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            painter = painterResource(R.drawable.codelabs_uikit_ic_close),
                            contentDescription = stringResource(R.string.codelabs_uikit_close),
                        )
                    }
                }
            }
            if (showDivider) HorizontalDivider()
        }
        content()
    }
}
