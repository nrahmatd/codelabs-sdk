# Codelabs UI Kit foundation

The Codelabs UI Kit implements this foundation in `0.1.5`. Hosts supply their own branding, navigation, domain states and user-facing copy.

## Review of the current SDK

The optional AAR, Material 3 theme, system font, host-supplied palette, and existing lint and emulator smoke checks are a usable starting point. The following issues affect adoption as a shared design system.

| Priority | Finding | Required change |
| --- | --- | --- |
| High | Compact typography reads its sizes from spacing units. `bodyLarge` becomes 14.2 sp and `labelSmall` becomes 8.8 sp, while inputs read a second typography scale. | Use Material roles as the single type scale. Keep font sizes in sp and adapt layout density independently. [Type.kt](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/typography/Type.kt#L81) · [Dimens.kt](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/theme/Dimens.kt#L108) |
| High | The checkbox removes Material's minimum component size and separates the label from the toggle. The dark default checkmark and fill have 1.46:1 contrast. The tri-state version also keeps its own state after the host changes its input. | Make the whole labeled row one 48 dp toggle target. Accept `ToggleableState` from the caller and use paired `primary` and `onPrimary` roles for the checked state. [CheckBox.kt](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/molecules/checkbox/CheckBox.kt#L41) · [Compose semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics) |
| High | Hiding a bottom sheet drag handle also hides its title and close control. The top bar back action and sheet close action lack accessible labels. | Keep the heading, dismiss action and handle independent. Use labeled icon buttons and apply the external modifier to the outer component. [BottomSheet.kt](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/templates/dialog/BottomSheet.kt#L59) · [HeaderBar.kt](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/organisms/HeaderBar.kt#L48) |
| High | Some paging wrappers force-unwrap an exception message and omit an append retry. The OTP key handler treats every key-down as a delete and rejects multi-character paste. | Fix these before those components are adopted. Make loading/error/empty precedence explicit and test keyboard, paste and autofill paths for OTP. [Paging list](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/organisms/wrapper/LazyPagingItems.kt#L110) · [OTP field](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/organisms/textfield/OtpTextField.kt#L89) |
| Medium | Components still use fixed colors for some production surfaces. The extended Material icons AAR is 35.7 MB in the local dependency cache. | Use semantic roles in component defaults. Keep icons required by the public components and measure the resulting release artifact. [Paging background](../uikit-compose/src/main/java/com/codelabs/platform/uikit/compose/ui/organisms/wrapper/LazyPagingColumnWrapper.kt#L211) · [Dependency catalog](../gradle/libs.versions.toml#L24) |

The findings above describe the pre-foundation audit. Version `0.1.5` separates spacing from type, adopts Material shapes and tested color pairs, and updates the checkbox and sheet. Foundation tests exercise contrast, responsive spacing at 200% font scale, a controlled toggle, the sheet header and a diagnostic component flow. Full TalkBack, keyboard/paste and paging recovery QA are separate from this foundation verification.

## Color tokens

Use Material 3 `ColorScheme` for standard roles. Add a small, immutable set of success and warning pairs for status feedback. Brand gradients belong to the host. The light primary below replaces `#087DB7` so white button labels have 5.83:1 contrast instead of 4.54:1. Hosts can inject a different scheme through the same token contract.

| Container / foreground role | Light | Dark | Contrast light / dark |
| --- | --- | --- | --- |
| Background / onBackground | `#F4F7FA` / `#13253A` | `#101922` / `#EAF2F9` | 14.43 / 15.68 |
| Surface / onSurface | `#FFFFFF` / `#13253A` | `#192632` / `#EAF2F9` | 15.52 / 13.61 |
| Surface variant / onSurfaceVariant | `#E9F0F5` / `#526579` | `#223342` / `#A7B9CB` | 5.22 / 6.45 |
| Primary / onPrimary | `#066B9E` / `#FFFFFF` | `#73D1FC` / `#092B40` | 5.83 / 8.56 |
| Primary container / onPrimaryContainer | `#D9EFFB` / `#065D8C` | `#164159` / `#B2E5FF` | 5.99 / 8.04 |
| Secondary / onSecondary | `#405D74` / `#FFFFFF` | `#A8C6DD` / `#1B3447` | 6.92 / 7.24 |
| Secondary container / onSecondaryContainer | `#DDEBF5` / `#1D4059` | `#28465C` / `#D6E9F6` | 8.95 / 7.94 |
| Tertiary / onTertiary | `#0A665C` / `#FFFFFF` | `#86DBC9` / `#07392F` | 6.84 / 7.94 |
| Tertiary container / onTertiaryContainer | `#D1F4EC` / `#075247` | `#184C43` / `#B7F2E4` | 7.74 / 7.82 |
| Success container / onSuccessContainer | `#E2F4E9` / `#16734F` | `#1A3E33` / `#82DFB1` | 5.10 / 7.38 |
| Warning container / onWarningContainer | `#FFF1D8` / `#9A5B06` | `#493821` / `#F7CE82` | 4.86 / 7.54 |
| Error container / onErrorContainer | `#FCE7E7` / `#B43B3B` | `#4C2B32` / `#FFABAB` | 4.88 / 6.87 |

Use `outline` (`#8294A6` light, `#6B8296` dark) for essential input borders, with 3.12:1 and 3.85:1 contrast against the corresponding surfaces. Use `outlineVariant` (`#DDE6EE` light, `#314555` dark) for decorative dividers. Pair meaningful status colors with text and an icon where useful. The ratios apply to the listed pairs and must be rechecked for custom palettes, overlays and rendered states. [WCAG text contrast](https://www.w3.org/WAI/WCAG21/Understanding/contrast-minimum) · [WCAG non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast)

## Typography, spacing and shape

Use `MaterialTheme.typography`, the system font and the device's font scale. Map custom component styles to the corresponding roles so a host override reaches forms, dialogs and dashboard text together. Use selectable monospace for IP, MAC, CIDR and terminal output. Use tabular numerals for changing metrics.

| Role | Default size / line height | Weight |
| --- | --- | --- |
| Screen or hero heading `headlineMedium` | 24 / 30 sp | Semibold |
| App bar or panel title `titleLarge` | 20 / 26 sp | Semibold |
| Section heading `titleMedium` | 16 / 22 sp | Semibold |
| Row title `titleSmall` | 14 / 20 sp | Semibold |
| Body `bodyLarge`, `bodyMedium`, `bodySmall` | 16 / 24, 14 / 20, 12 / 16 sp | Regular |
| Action / status `labelLarge`, `labelMedium`, `labelSmall` | 14 / 20, 12 / 16, 11 / 16 sp | Medium or semibold |
| Prominent metric `headlineSmall` | 24 / 30 sp | Semibold |

Use the spacing scale `4, 8, 12, 16, 20, 24, 32, 40, 48 dp`. Define separate semantic tokens for screen inset, card padding, section gap, item gap and touch target. Default screen inset is 16 dp below 600 dp and 24 dp at 600 dp and above. At 840 dp and above, use additional columns or panes where the content benefits. Keep the type scale and 48 × 48 dp touch targets at every width. Use 8 dp for small shapes, 12 dp for controls, 16 dp for cards, 24 dp for hero panels and a pill shape for badges. Use 0–2 dp elevation. Keep transitions purposeful and respect the system animation scale. [Material 3 theming](https://developer.android.com/develop/ui/compose/designsystems/material3) · [Adaptive windows](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes) · [Scalable content](https://developer.android.com/develop/ui/compose/accessibility/scalable-content)

## Foundation acceptance

- Verify light, dark, compact and expanded layouts with normal text and 130% and 200% font scaling. Let labels and cards grow or wrap before truncating critical content.
- Verify keyboard focus, IME, TalkBack role and actionable labels, 48 dp touch areas, and visible focus/selection independent of color.
- Keep caller-controlled values and callbacks on inputs, selection and async actions. Apply the public `modifier` once to the root and use slots for optional UI.
- Run the SDK lint and Compose tests, then build an independent consumer against the published AAR. Test the host's screen states before rolling out the UI.
