Implement reusable Jetpack Compose settings UI building blocks: the control model (`DropdownOption` and `SettingControl`), `SettingsEntry`, and `SettingsCategoryHeader`. Delete the current SettingsManager in dev.ayanw.interlude.util and create a new interlude.ui.settings package for this. remember that all settings must be pesisted using datastore.preferences. 

### Scope
- **Do** create the control model, `SettingsEntry`, and `SettingsCategoryHeader` following the repository's existing package structure and UI component conventions.
- **Do NOT** implement, refactor, or wire up the Settings screen/page itself, nor add ViewModel state, persistence, theme/accent enums, or navigation (refactor the existing settings)

### Step 1: Inspect the repository first
Before writing code, check:
1. Where shared/reusable Compose UI components live and what naming, package, padding, typography, and `MaterialTheme.colorScheme` conventions the repo uses (including any existing Settings screen styling so these match seamlessly).
2. How icons are supplied in this project (`Painter` via drawable resources vs `ImageVector` via Material Icons) and whether the trailing icons below already exist:
   - dropdown arrow down
   - checkmark (selected menu item)
   - chevron right (internal link)
   - open-in-new (external link)
   Adapt the icon parameter type (`Painter` vs `ImageVector`) to match the codebase convention, and reuse existing icons or add minimal vector drawables only for any that are missing.
3. The Compose Material 3 version in use (to confirm `HorizontalDivider` and `Switch`/`DropdownMenu` APIs).

### Step 2: Implement the API

#### 1. Control model
- `DropdownOption<T>`:
  - `value: T`
  - `label: String`
  - `swatch: Color? = null`
- `sealed interface SettingControl`:
  - `Dropdown<T>(options: List<DropdownOption<T>>, selected: T, onSelect: (T) -> Unit)`
- Layout: `Row` filling width with horizontal padding matching the repo (default `20.dp`), generous top spacing (`20.dp`) and smaller bottom spacing (`8.dp`), `verticalAlignment = Alignment.CenterVertically`, spaced by `12.dp`.
  - `Toggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit)`
  - `Action(icon: <Painter or ImageVector>, onClick: () -> Unit)`
  - `Link(isExternal: Boolean = false, onClick: () -> Unit)`

#### 2. `SettingsCategoryHeader`
- Parameters: `title: String`, `modifier: Modifier = Modifier`.
- Content:
  - `Text` (`labelLarge`, `onSurfaceVariant`) with `Modifier.semantics { heading() }`.
  - `HorizontalDivider` with `Modifier.weight(1f)`, `thickness = 1.dp`, `color = outlineVariant`.
  - Visual result: `<title> ─────────`.

#### 3. `SettingsEntry`
- Parameters:
  - `title: String`
  - `icon: <Painter or ImageVector>` -> androidx.compose.material.icons
  - `control: SettingControl`
  - `modifier: Modifier = Modifier`
  - `subtitle: String? = null`
  - `enabled: Boolean = true`
- Layout & styling:
  - Full-width `Row`, `heightIn(min = 64.dp)`, matching horizontal padding (`20.dp`) and vertical padding (`12.dp`), `verticalAlignment = Alignment.CenterVertically`.
  - Leading icon (`24.dp`, `contentDescription = null`), `16.dp` spacer, `Column(Modifier.weight(1f))` with single-line ellipsized `title` (`bodyLarge`) and optional `subtitle` (`bodySmall`, `onSurfaceVariant`), `16.dp` spacer, trailing control.
  - Disabled state: apply `0.38f` alpha to icon, text, swatches, and trailing visuals using `MaterialTheme.colorScheme` tokens (no hardcoded dark-theme hex colors); block interaction and prevent the dropdown from opening when `enabled == false`.
- Per-variant behavior & accessibility (single touch target and TalkBack node per row):
  - **`Dropdown<T>`**: `Modifier.clickable(enabled = enabled, role = Role.DropdownList)` on the `Row` opens a `DropdownMenu` via internal `remember { mutableStateOf(false) }` state (`expanded = dropdownExpanded && enabled`). Extract a private generic composable `DropdownTrailing<T>` to avoid Kotlin star-projection issues on `SettingControl.Dropdown<*>`. Show optional circular color swatch + selected label (use `firstOrNull` safely) + chevron-down on the row. In each `DropdownMenuItem`, show optional swatch, label (SemiBold when selected), and trailing checkmark when selected; dismiss before/when invoking `control.onSelect(option.value)`.
  - **`Toggle`**: `Modifier.toggleable(value = control.checked, enabled = enabled, role = Role.Switch, onValueChange = control.onCheckedChange)` on the `Row`, and pass `onCheckedChange = null` to `Switch` so there are no duplicate focus targets.
  - **`Action`**: `Modifier.clickable(enabled = enabled, role = Role.Button, onClick = control.onClick)` on the `Row`. Render a compact trailing pill `Box` (`CircleShape`, `secondaryContainer` background, `horizontal = 18.dp, vertical = 8.dp` padding) containing the `18.dp` icon tinted `onSecondaryContainer`. Do NOT use a nested `IconButton`.
  - **`Link`**: `Modifier.clickable(enabled = enabled, role = Role.Button, onClick = control.onClick)` on the `Row`. Trailing `20.dp` icon tinted `onSurfaceVariant`: open-in-new if `isExternal`, chevron-right otherwise.
- Avoid redundant/unreachable branches in `when` expressions and avoid unchecked casts.

### Step 3: Verify
- In your final summary, list the files created/modified, the icon type choice (`Painter` vs `ImageVector`), and any missing trailing icon drawables you added or need me to supply.
