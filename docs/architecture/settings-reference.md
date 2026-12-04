# Eye Health: Settings Reference

## 1. Where to find the settings

Open Settings. Select Tools, then "Eye Help".

## 2. Settings table

The plugin saves all durations in seconds.
The settings page shows some values in minutes.

| Setting (field) | Page unit | Default | Rule |
|---|---|---|---|
| `enable` | Check box | true | Master switch. |
| `postpone` | Check box | true | Shows "Postpone" when true. Shows "Close" when false. |
| `durationBreak` | Seconds | 30 | Must be 1 or more. |
| `durationWorkBeforeBreak` | Minutes | 30 minutes (1800 s) | Must be 1 or more. |
| `durationPostpone` | Seconds | 120 | Must be 1 or more. |
| `idleTime` | Minutes | 10 minutes (600 s) | Must be 1 or more. Must be less than the work period. |
| `eyeType` | List | DEFAULT | Icon theme of the status bar widget. |
| `showWhenMinimized` | Check box | false | Shows the dialog when the IDE window is not active. |
| `enableLunchTime` | Check box | false | Turns on the lunch exercise. |
| `lunchTimeInMinutes` | List | -1 | -1 means not set. The value counts minutes from the start of the day. |
| `lastLunchDate` | Not shown | null | ISO date of the last lunch exercise. The plugin writes it. |

## 3. Validation

`PluginSettingsPage.apply()` checks all fields before it saves any value.
If one field is not valid, the plugin saves nothing.

1. Each duration must be 1 or more.
2. The idle time in minutes must be less than the work period in minutes.

## 4. Effects of a change

| Change | Effect |
|---|---|
| `eyeType` | The plugin publishes `ICON_CHANGE`. The widget updates its icon. |
| `enable` from false to true | The plugin schedules a new break. |
| `durationWorkBeforeBreak` while enabled | The new value applies after the next break. |

## 5. Storage

| Data | Storage | Key |
|---|---|---|
| All settings in the table above | File `lekanich.eye-help.xml` | State name `EyeHelpSettings` |
| End of the day for "disable for today" | `PropertiesComponent` | `stopUntilTheTime` |
| Time the dialog was last shown | `PropertiesComponent` | `lastTimeEyeHelpWereShown` |

The value of `stopUntilTheTime` is the next midnight in epoch seconds.
The code builds the value from the local date and treats it as UTC.
`isTemporaryDisabled()` uses the same rule for the current time. The two values stay consistent.

No code reads `lastTimeEyeHelpWereShown` at this time.

## 6. Debug override

When `eye.debug.run=true`, four getters ignore the saved values.
Read `functionality.md`, section 10, for the debug values.
