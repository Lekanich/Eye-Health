# Eye Health: Architecture Overview

## 1. Purpose

Eye Health is a plugin for JetBrains IDEs. It shows a short eye exercise at fixed times.
The user rests the eyes while the work continues.

The plugin id is `lekanich.eye-health`.
The plugin depends only on `com.intellij.modules.platform`.
Because of this, it runs in all JetBrains IDEs.

## 2. Build facts

| Item | Value |
|---|---|
| Language | Java 21 |
| Build tool | Gradle with the IntelliJ Platform Gradle Plugin |
| Minimum IDE build | 242 (IDE version 2024.2) |
| Maximum IDE build | Not set |
| Helper libraries | Lombok, JUnit 4 |
| Code style check | Checkstyle |

The build reads the plugin description from `README.md`.
The description is between the `<!-- Plugin description -->` markers.
The build reads the change notes from `CHANGELOG.md`.

## 3. Package map

All source files are in `src/main/java`.

| Package or class | Responsibility |
|---|---|
| `icons.EyeHelpIcons` | Load the SVG icons. Define the `EyeType` icon themes. |
| `lekanich.DeveloperUtil` | Read the `eye.debug.run` system property. |
| `lekanich.eye.EyeBundle` | Give access to the text in `messages/EyeBundle.properties`. |
| `lekanich.eye.PluginStartupActivity` | Start the plugin. Run one time for each application. |
| `lekanich.eye.EyeHelpTemporaryStatusBarWidgetFactory` | Create the status bar widget. |
| `lekanich.eye.EyeTemporaryStatusBarWidget` | Show the eye icon. Handle the click. |
| `lekanich.eye.action` | Two actions: enable the plugin, and disable it until the end of the day. |
| `lekanich.eye.exercise` | Load the exercise text. Choose an exercise. |
| `lekanich.eye.listener` | Schedule the breaks. Detect idle time. Define the two message bus topics. |
| `lekanich.eye.logic.ExerciseTuple` | Decide which exercise and which break length to use. |
| `lekanich.eye.settings` | Keep the persistent state. Show the settings page. |
| `lekanich.eye.ui` | Show the break dialog and its countdown. |

## 4. Registration in `plugin.xml`

| Extension point | Class | Purpose |
|---|---|---|
| `postStartupActivity` | `PluginStartupActivity` | Start the first break timer. |
| `statusBarWidgetFactory` | `EyeHelpTemporaryStatusBarWidgetFactory` | Add the widget with id `EyeHelpTemporaryDisable`. |
| `applicationService` | `PluginSettings` | Keep the settings. |
| `applicationConfigurable` | `PluginSettingsPage` | Add the page "Eye Help" in the group Tools. |
| `errorHandler` | `JetBrainsMarketplaceErrorReportSubmitter` | Send error reports. |

The plugin has two actions. Neither action has a menu entry or a shortcut.
The user finds them with the Find Action command.

| Action id | Text | Enabled when |
|---|---|---|
| `lekanich.eyeHelp` | Enable Eye Help | The plugin is disabled. |
| `lekanich.eyeHelp.temporary.disable` | Temporary Disable Eye Help | The plugin is not disabled for today. |

## 5. Message bus topics

The plugin uses two application-level topics.
Each topic has one helper class. Use the helper class and not the topic.

| Topic | Helper class | Subscriber | Purpose |
|---|---|---|---|
| Break | `EyeHelpEvents` | `EyeHelpSingleton` | Schedule the next break. |
| Status | `EyeHelpStatusEvents` | Status bar widgets | Change the icon and the disable state. |

The status topic has five values:
`ACTIVE`, `TEMPORARY_DISABLED`, `ICON_CHANGE`, `IDLE` and `USER_BACK`.

`EyeHelpEvents` offers three publish methods:

- `publishNextRestEvent()` schedules a break after one work period.
- `publishNextRestEventWithDelay(delay)` adds the delay to the work period.
- `publishRestEventIn(delay)` schedules a break after the delay only.

Each method does nothing when the `enable` setting is false.

## 6. Component diagram

```mermaid
flowchart LR
    Start[PluginStartupActivity] -->|first break| Events[EyeHelpEvents]
    Events -->|scheduleEyeHelp| Single[EyeHelpSingleton]
    Idle[IdleListener] -->|checkIdle| Single
    AWT[AWT events] --> Idle
    Single -->|showBreak| Dialog[EyeHelpDialog]
    Dialog --> Panel[EyeHelpPanel]
    Panel --> Tuple[ExerciseTuple]
    Tuple --> Keeper[ExerciseKeeper]
    Dialog -->|postpone or finish| Events
    Idle -->|user back| Events
    Dialog -->|ACTIVE| Status[EyeHelpStatusEvents]
    Idle -->|IDLE, USER_BACK| Status
    Status --> Widget[EyeTemporaryStatusBarWidget]
    Widget -->|reactivate or deactivate| Settings[PluginSettings]
    Settings --> Events
    Page[PluginSettingsPage] --> Settings
```

## 7. Break cycle

```mermaid
sequenceDiagram
    participant S as PluginStartupActivity
    participant E as EyeHelpEvents
    participant G as EyeHelpSingleton
    participant I as IdleListener
    participant D as EyeHelpDialog
    S->>E: publishNextRestEvent()
    E->>G: scheduleEyeHelp(work period)
    Note over G: Timer runs on the EDT executor
    G->>I: checkIdle(idle time)
    alt User is idle
        I-->>G: true
        Note over G: Skip the break. Wait for user input.
    else User is active
        I-->>G: false
        G->>D: showForProject()
        D->>D: Show the exercise and countdown
        alt Countdown reaches zero
            D->>E: publishNextRestEvent()
        else User presses Postpone or Close
            D->>E: publishRestEventIn(postpone time) or publishNextRestEvent()
        end
    end
```

## 8. Threading

- The scheduler runs `showBreak` on the EDT scheduled executor.
- The countdown ticks on the EDT one time each second.
- `IdleListener` keeps its state in `volatile` fields.
- `scheduleEyeHelp` is `synchronized`. It cancels the old schedule before it makes a new one.
- `PluginStartupActivity` uses an `AtomicBoolean`. This makes sure it runs one time for each application.

## 9. Known issues

These items are in the code at this time. They do not stop the plugin from working.

1. **Debug values in getters.** In debug mode, the getters of `PluginAppState` return fixed values.
   They ignore the values of the user. The settings page then shows the debug values.
   The effect on the saved settings file is not verified.
2. **Unused property.** The dialog writes `lastTimeEyeHelpWereShown`. No code reads it.
3. **Repeated widget logic.** Each open project frame has one widget.
   Each widget handles the `ACTIVE` and `TEMPORARY_DISABLED` events. With N frames, the logic runs N times.
   The repeated calls are harmless. They only schedule the same break again.
4. **Old comment.** A code comment says the lunch list starts at 11:00. The list starts at 08:00.

## 10. Test coverage

Tests cover only `ExerciseTuple` and `EyeExercise.parseList`.
No tests cover scheduling, idle detection, settings validation, the dialog or the widget.
