# Compose UI kit

`com.codelabs.platform:uikit-compose:0.1.12` is an Android AAR for Compose apps with minSdk 24. Components are under `com.codelabs.platform.uikit.compose`. Shared utilities are under `com.codelabs.platform.uikit.utils`.

The [foundation specification](uikit-foundation.md) records the SDK review, implemented tokens and checks for consumer apps.

## Add the dependency

Publish to the SDK's local Maven repository with `./gradlew :uikit-compose:publishAllPublicationsToCandidateRepository` or `.\gradlew.bat :uikit-compose:publishAllPublicationsToCandidateRepository` on Windows. Point the consumer at `build/candidate-maven` as described in [consumer onboarding](consumer-onboarding.md).

```kotlin
dependencies {
    implementation("com.codelabs.platform:uikit-compose:0.1.12")
}
```

## Use the components

```kotlin
import androidx.compose.material3.MaterialTheme
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.theme.UiKitTokens
import com.codelabs.platform.uikit.compose.ui.atoms.button.PrimaryButton

CodelabsUiKitTheme(UiKitTokens(colorScheme = MaterialTheme.colorScheme)) {
    PrimaryButton(text = "Continue", loadingText = "Saving", isLoading = submitting, onClick = onSubmit)
}
```

Call `CodelabsUiKitTheme` inside the host theme to reuse its palette. Omit `colorScheme` to use the kit's light and dark defaults, or pass `dynamicColor = true` to opt into device colors. An explicit palette takes precedence over dynamic colors. Pass the host's resolved `darkTheme` when it uses an appearance setting.

`UiKitTokens` accepts Material 3 typography and shapes plus optional spacing and success/warning colors. Read standard roles from `MaterialTheme` and extended roles from `UiKitTheme`. The default screen inset changes from 16 dp to 24 dp at 600 dp window width. Type roles and the minimum 48 dp touch target stay consistent across widths. The original theme overload still accepts `Dimens` and `CustomTypography`. Its dimension presets now use fixed dp values, and built-in components use Material type roles.

The packages follow atomic design.

- `ui.atoms` contains buttons, status badges, images and progress indicators, including `CircularProgressRing`.
- `ui.molecules` composes atoms into `SectionHeader`, `MetricCard`, `ActionTile`, `DetailRow`, `StatePanel`, `LoadingOverlay`, notices, labeled checkbox rows, and `SwitchRow` (`ui.molecules.toggle`).
- `ui.organisms` contains `HeaderBar`, controlled `SearchField`, `ScrollableTabs`, forms, tables and lists.
- `ui.templates.dialog` contains reusable sheets and dialogs. The host provides pages, user-facing copy, navigation, state and business rules.

The host supplies text, business state, and callbacks. For remote `ImageSource.Url` images, configure Coil 3 with a network fetcher in the host, for example `io.coil-kt.coil3:coil-network-okhttp:3.1.0`, and declare internet access in the host manifest. Drawable sources work with the AAR alone.

## Host-controlled inputs and chrome (0.1.9)

- `CenteredHeaderBar` is the centered counterpart of `HeaderBar`. The back button appears only when `onNavigateBack` is set.
- `PlaceholderSearchField` shows a placeholder, runs `onSearch` on the keyboard action and accepts its own clear handler and description.
- `ToggleChip` and `SegmentedChoiceRow` hold no selection state. Update the value you pass in from their callbacks.
- `SelectableListItem` is a single-choice row. `ContentDialog` takes custom content and optional dismiss and confirm actions.
- `LinearLoadingBar` is the indeterminate bar. Use `LinearProgressIndicator` when the progress value is known.

Pass your own localized strings for text and content descriptions.

## Codelabs utilities

- Resolve localized `TextUi` with `asString()`. Use `htmlToAnnotatedText()` for formatted text. Supply a callback to enable HTTP and HTTPS links and let the host decide how to open them.
- Use `isWebUrl()`, `hasPdfExtension()` and `isLocalFileUri()` for lightweight classification. File validation and access permissions belong to the host.
- Use `rememberShimmerBrush()` for themed loading placeholders, `UiImage` for images and conditional composition for visibility. Use Material typography roles to style text.
- Show feedback through the host's Material 3 `SnackbarHostState`. The host owns the message, action and lifecycle. [Compose snackbar](https://developer.android.com/develop/ui/compose/components/snackbar)

Run `:uikit-compose:lintRelease` for static checks and `:uikit-compose:connectedDebugAndroidTest` on an emulator for the Compose instrumentation tests.
