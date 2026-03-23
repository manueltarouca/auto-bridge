# Auto Bridge

A proof-of-concept Android 16 app that exposes mock Jira and Home Assistant functions to Gemini via the [AppFunctions](https://developer.android.com/ai/appfunctions) framework.

> **Status: Archived** — The AppFunctions pipeline works end-to-end, but Gemini does not yet discover third-party AppFunctions. Google currently limits discovery to partner apps (Uber, DoorDash, OpenTable). This project is parked until Google opens access, expected around Google I/O May 2026.

## What This Proves

- Flutter project with a native Kotlin AppFunctions layer targeting API 36
- Three `@AppFunction` mock functions with `@AppFunctionSchemaDefinition` schemas
- KSP compiler generates metadata that Android 16 indexes at install time
- Functions are verified callable through `AppFunctionManager.executeAppFunction()`
- Includes a Flutter test harness that exercises the full system pipeline

## AppFunctions

| Function | Schema Category | Description |
|---|---|---|
| `getJiraTicketStatus` | productivity | Get the status of a Jira ticket by key |
| `getMyJiraTickets` | productivity | List Jira tickets assigned to the current user |
| `toggleSmartHomeDevice` | home | Turn a smart home device on or off via Home Assistant |

All functions return hardcoded mock data. The real Jira OAuth and Home Assistant integrations are planned for when Gemini access opens up.

## Architecture

```
Flutter UI (test harness)
    │
    ▼ MethodChannel
Native Kotlin (MainActivity)
    │
    ▼ AppFunctionManager.executeAppFunction()
Android 16 OS
    │
    ▼ Routes to generated AppFunctionService
@AppFunction implementations (mock responses)
```

## Building

**Requirements:** Android 16 device or emulator (API 36), Flutter SDK

```bash
flutter build apk --debug
adb install build/app/outputs/flutter-apk/app-debug.apk
```

## Verifying Indexing

```bash
# Confirm the OS indexed the functions
adb shell dumpsys app_function | grep com.example.auto_bridge

# Check schema metadata
adb shell dumpsys app_function | grep schemaName
```

## Key Dependencies

- `androidx.appfunctions:appfunctions:1.0.0-alpha08`
- `androidx.appfunctions:appfunctions-service:1.0.0-alpha08`
- `androidx.appfunctions:appfunctions-compiler:1.0.0-alpha08` (KSP)
- Kotlin `2.1.21` / KSP `2.1.21-2.0.1`

## Known Blockers

- **Gemini discovery** — Third-party AppFunctions are not surfaced in Gemini's connected apps or implicit function matching
- **`EXECUTE_APP_FUNCTIONS`** — Privileged permission; only system apps (like Gemini) can call AppFunctions on production devices
- **No public testing CLI** — Google's AppFunctions testing tool is not yet released despite being referenced in developer documentation

## References

- [Android AppFunctions overview](https://developer.android.com/ai/appfunctions)
- [AppFunctions Jetpack releases](https://developer.android.com/jetpack/androidx/releases/appfunctions)
- [AppFunctionsPilot sample project](https://github.com/FilipFan/AppFunctionsPilot)
