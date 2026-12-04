# Eye Health: Functionality

This document describes what the plugin does now.
For the structure of the code, read `overview.md`.
For the setting values, read `settings-reference.md`.

## 1. Break timer

1. The IDE starts. `PluginStartupActivity` loads the exercise list.
2. The activity publishes the first break event. The break starts after one work period.
3. `EyeHelpSingleton` schedules the call `showBreak`.
   A new schedule cancels the old schedule.
4. When the timer ends, `showBreak` checks the idle state.
5. If the user is active, the plugin shows the break dialog.

The default work period is 30 minutes.

## 2. Break dialog

The dialog has the title "Eye Helper". It is not modal and it is compact.
It has these parts:

- An HTML pane with one exercise.
- A label "Break timer" with a countdown in seconds.
- One button. The button text is "Postpone" or "Close".

The plugin picks the parent window in this order:

1. The frame of the active project.
2. The window that most recently had focus.
3. Any visible frame.

If no window is found, the plugin shows no dialog.
If the plugin is disabled, the plugin shows no dialog.
If an old dialog is visible, the plugin closes it first.

### 2.1 When the window appears

The dialog window appears in one of two cases:

- The parent window is active.
- The setting `showWhenMinimized` is true.

In other cases the plugin creates the dialog, but the window stays hidden.
The status event `ACTIVE` is published in both cases.

### 2.2 Countdown

- The countdown ticks one time each second.
- When it reaches 0, the dialog calls `finishBreak()`.
- `finishBreak()` schedules the next break after a full work period. Then it closes the dialog.
- When the dialog closes, the countdown stops.

The default break length is 30 seconds.
A lunch break is two times longer.

### 2.3 Theme

The HTML pane uses `exercise_darcula.css` in a dark theme.
The pane uses `exercise.css` in a light theme.

## 3. Postpone and Close

The button, the ESC key and the close box all run the same action.
The result depends on the setting `postpone`.

| `postpone` | Button text | Next break |
|---|---|---|
| true | Postpone | After the postpone time (default 2 minutes). |
| false | Close | After a full work period. |

## 4. Idle detection

`IdleListener` listens to these AWT events: mouse, mouse motion, mouse wheel, key and focus.
It saves the time of the last event.

When `showBreak` runs, the plugin checks the time gap since the last event.

- If the gap is longer than the idle time, the user is idle.
  The plugin publishes `IDLE`. It skips the break. It schedules no new break.
- If the gap is shorter, the plugin shows the dialog.

The next AWT event after an idle state does these steps:

1. It clears the idle flag.
2. It publishes `USER_BACK`.
3. It schedules a new break after a full work period.

The idle check does not run while the plugin is disabled.
The idle state is not saved. It stays in memory only.
The default idle time is 10 minutes.

## 5. Disable for today

The user can stop the breaks until midnight. Two methods exist:

- Click the eye icon in the status bar.
- Run the action "Temporary Disable Eye Help".

The plugin then does these steps:

1. It saves the end of the day in the property `stopUntilTheTime`.
2. It schedules the next break one work period after midnight.
3. It changes the icon to `EYE_OFF`.

The user can click the icon again to enable the breaks.
The action "Enable Eye Help" turns on a plugin that the user disabled in the settings.
When the dialog shows, `ACTIVE` clears the property and schedules a new break.

## 6. Status bar widget

The widget is an icon without text. Its id is `EyeHelpTemporaryDisable`.

| State | Icon |
|---|---|
| Active | The icon of the chosen `EyeType` |
| Disabled for today | `EYE_OFF` |
| Idle | `EYE_OFF` |

The tooltip is "Disable eye help until the end of the day" when the plugin is active.
The tooltip is "Enable eye help" when the plugin is disabled.
If the click handler throws an error, the widget shows an error message.

The available `EyeType` icon themes are:
Default, Autumn, Winter, Ukraine, USA, EU and China.

## 7. Lunch exercise

The user can turn on a special lunch exercise. The rules are:

- The current time must be 1 to 59 minutes after the lunch time.
- The plugin shows the lunch exercise one time each day.
- The plugin saves the date in `lastLunchDate` only when the dialog is really visible.
- The break is two times longer than a normal break.

The lunch exercise is `lunch.html`. It is not in `list.txt`.
The lunch time list has 25 values. The values are every 30 minutes from 08:00 to 20:00.

## 8. Exercises

`EyeExercise` reads the file `exercises/list.txt`. It splits the content at white space.
`ExerciseKeeper.getRandom()` picks one exercise at random.

The list has 10 exercises:
`eye-press`, `eye-roll`, `figure-eights`, `palm-eye`, `palming-title`, `rule-20-20-20`,
`simple`, `slow-blink`, `writing-messages-on-the-wall` and `zooming`.

If an exercise file is missing, the pane shows "Please report this to plugin provider".

## 9. Settings page

The page is in Settings, Tools, "Eye Help".
Read `settings-reference.md` for all fields and rules.

- `apply()` checks all fields before it changes any value.
- A new icon type publishes `ICON_CHANGE`.
- A change from disabled to enabled schedules a new break.
- A new work period applies after the next break.

## 10. Developer mode

Start the IDE with `-Deye.debug.run=true` to use the short times below.
The Gradle task `runIde` sets this property.

| Value | Debug time |
|---|---|
| Work period | 15 seconds |
| Idle time | 13 seconds |
| Break length | 10 seconds |
| Postpone time | 10 seconds |

In debug mode, `ExerciseKeeper.getRandom()` always picks the same exercise.

## 11. What the plugin does not do

- It does not show balloon notifications.
- It does not play sounds.
- It does not add a menu entry or a shortcut for its actions.
