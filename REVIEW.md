# 0.6.2 release candidate

Extract the complete project to a fresh folder and open PowerShell beside gradlew.bat with a JDK 21 installation. Use a separate RuneLite profile for testing. Avoid running a second copy of Interface Palette from the Plugin Hub in the same development client.

```powershell
.\gradlew.bat clean build run
```

The Gradle 8.10 wrapper runs verifyLabels during check and starts the development client with run. Use clean build alone for automated checks. The src/test directory includes the launcher and tests. Keep all project files together.

## Regression checklist

1. Confirm the three sidebar sections at normal and stretched sizes. Enable and disable each status category and look for gaps or clipping. Test the settings gear with the sidebar hidden. Check reset cancellation first. Use a disposable profile for confirmed reset.
2. Set Orange to white, Blue to green, Green to white, and Red to lavender. Original blue should stay green. Check the two quest pages The Frozen Door and Mudfoot's Big Adventure for mixed dark ink, links and strikethroughs. Compare against the shortcut with the palette suspended.
3. Compare HP, Prayer, run and special energy at full, boosted where possible, just below full and zero during regular play. Zero should match the game. Check chat messages, PMs, typing and colored boss warnings for unwanted changes.
4. Use the native quest color picker, including orange, and try all friend states. Check Friends List names and world changes. Compare an incomplete and completed Achievement Diary area, including Ardougne. Verify the area name and count change together. Bars stay unchanged.
5. Try Edit-tags, Remove-tag and bank item actions with Orange and Bank Override set differently. Check a tag title and divider, ordinary backpack names and tooltip opacity. Check menu hover on the first and last rows, with menu styling plugins both active and inactive. Verify clicks and menu swaps work normally.
6. Shift + right-click a weapon in inventory, bank and equipment. Pick a color, reopen the menu and check persistence across a restart. Try Reset color. Check ground loot with Ground Items, an NPC with a combat level, scenery, stacked targets and an alternate NPC form. Individual entries should never change left-click actions.
7. Bind the shortcut. Check suspend, resume, shortcut removal, plugin disable and world hopping. Try a normal message, a heart, red: and wave: prefixes and the other overhead plugin's Others toggle. Check both startup orders. Verify silent handoff and automatic recovery.
8. Check frame time in a crowded area and test switching profiles. Capture the original and modified colors, menu context and enabled plugins if reporting unexpected behavior.

Automated checks use simulated widgets, players and menus, the RuneLite event bus and a headless sidebar. They cannot establish live widget IDs, menu renderer behavior or compatibility with every third-party plugin. Do not publish until live testing is complete.
