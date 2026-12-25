# Interface Palette 0.5.2

## Build and verify

Use JDK 21. From the directory containing the Gradle wrapper, run `./gradlew clean build --no-build-cache` on Linux or macOS, or `.\gradlew.bat clean build --no-build-cache` in PowerShell. The project targets Java 11. The wrapper checks the Gradle 8.10 distribution against its pinned SHA-256.

The local Gradle build runs `verifyLabels` as part of `check`. Look for **156 checks passed** and **BUILD SUCCESSFUL**. The tests exercise simulated widgets, menus and a Swing panel. They do not log in to the game. To launch the development client separately, use the wrapper's `run` task.

The Plugin Hub uses its standard build. Run the local checks when preparing updates because the Hub replaces the project's Gradle scripts.

## Verification scope

- Automated tests exercise text and inline color replacements, filters, quest status, menu targets, bank titles, reset controls, opacity and restoration. A 1,000-row case checks repeated writes across 100 passes. It does not measure frame rate.
- The author reported live checks of the six colors, chat exclusions, combat levels, quest and diary status, Bank Tags, disabling, settings persistence and performance. The screenshots show the same account panel under two settings, cropped above the account name.
- The Java package and configuration group retain their earlier names to preserve saved preferences.

## Review notes

The six production Java files use RuneLite APIs and Swing. The plugin registers a sidebar, stores preferences through the RuneLite configuration manager and updates visible widgets and menu target strings. No direct network calls, file operations, external processes, input automation or extra runtime dependencies were found in the plugin code. The client launcher and simulated widgets are test-only.

- Widget edits are restored only while the tracked ID, type and edited value still match. Menu restoration checks the entry identity, action, parameter, identifier and target text. A second plugin writing exactly the same value can be indistinguishable from the original edit.
- Tooltip matching uses a filled rectangle with a specific pale yellow color. An unrelated rectangle with that fill can also match. Red and green replacements can obscure warnings. Those options start disabled.
- The render handler walks visible widgets when a replacement is active. With all switches off it checks only the bank title to normalize the Bank Tags span. Disabling the plugin restores the original tag color.
- The tests use several numeric widget IDs. Recheck those fixtures and the bank title prefix after upstream interface changes.

Designed and live-tested by contxt with implementation and review assistance from OpenAI Codex.
