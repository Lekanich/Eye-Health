<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Eye Health Plugin Changelog

## Unreleased

### Added

- Show the "off" status bar icon while you are idle. The icon comes back when you move the mouse or press a key.
- Add "Postpone" to the break dialog. It replaces the "Ask Later" button. The button, ESC and the close of the window postpone the next break by "Duration to postpone" (in seconds). The setting "Allow postpone" turns it on. When it is off, the button reads "Close" and the next break comes after the full work time.

### Changed

- Show a new status bar icon when you clear "Enable" in Settings. The icon updates when you apply the setting.

### Deprecated

### Removed

### Fixed

- Run the start-up activity once for the application, not for each open project.
- Register the AWT idle listener once. Repeated registration ran the listener many times for each event.
- Stop the break countdown when the break dialog closes.
- Disconnect the status bar widget from the message bus when the widget is disposed.
- Start the break timer after settings are saved. The timer uses the new durations.
- Keep the idle state in memory. The idle check does not change "disable for today" any more, so that choice stays after an IDE restart.
- Check the settings when you press Apply. Duration of rest, duration between rest and idle time must be 1 or more. Idle time must be less than the duration between rest.
- Use up the lunch exercise only when the dialog is shown. A hidden dialog does not use it up for the day.
- Ignore blank lines in the exercise list. A missing or empty list now shows the fallback message.
- Return early from the lunch time check when no lunch time is set.
- Keep the breaks running after "off for today". Before, breaks could stop for good when you turned the plugin off and on in the settings.
- Start a new break timer when you change "Duration between rest". Before, the old time stayed in use for the next break.
- Show no lunch time as chosen on a new install. Before, the settings page always showed a change and saved 08:00 without your choice.
- Show breaks when the IDE is minimized and "Show when minimized" is on, also when you work in another application. The idle check does not skip these breaks any more.
- Stop the old break timer and the old idle listener when the plugin updates without an IDE restart.
- Start the breaks again on the next day after "off for today", also when the computer sleeps through the night. The first activity after midnight starts the break timer.

### Security

## 2025.1.6 - 2026-02-14

### Changed

- Update wording for exercises (#123 thank you for pointing).

## 2025.1.5 - 2026-01-31

### Added

- Add more lunchtime time slots

### Fixed

- Lunchtime is disabled when the UI option is turned off. (discovered during issue #121 investigation)
- Prevent lunchtime message from appearing at midnight. (issue #121, thank you for reporting)

## 2025.1.4 - 2025-06-23

### Changed

- Changed default setting value for the "Show when minimized" option to `false`. This will prevent the eye help panel from showing up when the IDE is minimized, which can be distracting. Users can still enable this option if they prefer to have the panel visible in minimized state.
- Disable and enable the lunchtime drop down list according to checkbox state
- Update labels for the checkboxes to improve responsiveness and clarity
- Move settings panel to tools

## 2025.1.3 - 2025-06-17

### Added

- Support Error Report Submitter

## 2025.1.2 - 2025-05-30

- Performance improvements: read files in the background

## 2025.1.1

- Update dependencies
- Cache exercise data to improve performance

## 2024.3.3

- Update dependencies
- Add EU icon

## 2024.1.1

- Update dependencies

## 2023.3.7

- Rewrite one exercise

## 2023.3.6

- Lunchtime feature. It's a special break that will appear in the special range.
- Update dependencies

## 2023.3.5

- Fix wording issue
- Fix rendering issue with a particular exercise
- Update dependencies

## 2023.3.4

- Update dependencies
