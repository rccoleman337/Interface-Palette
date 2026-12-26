# Interface Palette 0.6.7 verification

Extract the complete project to a fresh folder and open PowerShell beside gradlew.bat with a JDK 21 installation. Use a separate RuneLite profile for testing. Avoid running a second copy of Interface Palette from the Plugin Hub in the same development client.

```powershell
.\gradlew.bat clean build run
```

The Gradle 8.10 wrapper runs verifyLabels during check and starts the development client with run. Use clean build alone for automated checks. The src/test directory includes the launcher and tests. Keep all project files together.

## Sidebar and bank titles

- Check all four sections at narrow and normal widths. Confirm the square swatches and full hex values remain visible. Compare hover help over labels, checkboxes, pickers and sliders with the settings gear.
- Open a Bank Tags tab. Choose distinct Orange, Red and Bank Override colors. With Bank Override off, toggle Orange and Red separately and confirm the prefix and tag name change independently. Enable Bank Override and confirm both use that color. Change tabs, suspend, then resume.

## Tooltips and Music Player

- Set Spellbook to black with lavender text at 50%, Prayerbook to white with black text at 85%, and Others to a contrasting pair at 100%. Compare a prayer, spells on each spellbook and the bank incinerator. Change each percentage separately, including 0% and 100%. Only the corresponding background should change.
- Check spell borders and icons, line breaks, ordinary item hovers and right-click menus. Toggle one category at a time. Suspend and resume while hovering. Confirm text, rune counts and icons stay solid. Verify both the gear and the sidebar preserve values when sections collapse.
- On a disposable profile with 0.6.5 settings, verify initial colors and opacity, then change one category, restart, and confirm the new selection persists. Check Reset to Defaults and restart again.
- Compare locked and unlocked tracks. Start a different track and check its name above the list and in the list. Check hover, filters, unavailable rows, native custom colors, status toggle and full restoration. Confirm the Playing label and the count still use Orange.
- Confirm the Orbs switch retains existing settings after the label change.

## Quest regressions

The client registers `@qj_normal@`, `@qj_highlight@` and `@qj_done@` as color aliases. Automated tests cover mixed numeric and named spans, marker-only text, reset markers, disabled families, non-cascading replacements and exact restoration. Quest names use the native RGB plus one settings with zero for game defaults. The plugin only reads these settings.

### Live checks

- On Mudfoot's Big Adventure, compare Captain Harlan and Lumbridge Castle (Red), north of (Blue) and both None entries (Red).
- On In Search of Knowledge, check the tome names, dungeon, counts, blue sentences and struck-through completed text. Close and reopen both pages. Check Red alone, Blue alone, both and neither.
- Enable Quest List below Achievement Diaries. Check all available states, hover and unhover, sort, filter and reopen the list. Confirm the title, section headings and both footer totals still use Orange. Disable the category and compare native colors. Include a custom native orange name and two identical native colors.

## Regression checklist

1. Confirm the four sidebar sections at normal and stretched sizes. Enable and disable each status category and look for gaps or clipping. Test the settings gear with the sidebar hidden. Check reset cancellation first. Use a disposable profile for confirmed reset.
2. Set Orange to white, Blue to green, Green to white, and Red to lavender. Original blue should stay green. Check the two quest pages In Search of Knowledge and Mudfoot's Big Adventure for mixed dark ink, links and strikethroughs. Compare against the shortcut with the palette suspended.
3. Compare HP, Prayer, run and special energy at full, boosted where possible, just below full and zero during regular play. Zero should match the game. Check chat messages, PMs, typing and colored boss warnings for unwanted changes.
4. Use the native quest color picker, including orange, and try all friend states. Check Friends List names and world changes. Compare an incomplete and completed Achievement Diary area, including Ardougne. Verify the area name and count change together. Bars stay unchanged.
5. Try Edit-tags, Remove-tag and bank item actions with Orange and Bank Override set differently. Check a tag title and divider, ordinary backpack names and tooltip opacity. Check menu hover on the first and last rows, with menu styling plugins both active and inactive. Verify clicks and menu swaps work normally.
6. Shift + right-click a weapon in inventory, bank and equipment. Pick a color, reopen the menu and check persistence across a restart. Try Reset color. Check ground loot with Ground Items, an NPC with a combat level, scenery, stacked targets and an alternate NPC form. Individual entries should never change left-click actions.
7. Bind the shortcut. Check suspend, resume, shortcut removal, plugin disable and world hopping. Try a normal message, a heart, red: and wave: prefixes and the other overhead plugin's Others toggle. Check both startup orders. Verify silent handoff and automatic recovery.
8. Check frame time in a crowded area and test switching profiles. Capture the original and modified colors, menu context and enabled plugins if reporting unexpected behavior.

Automated checks use simulated widgets, players and menus, the RuneLite event bus and a headless sidebar. They cannot establish live widget IDs, menu renderer behavior or compatibility with every third-party plugin. Do not publish until live testing is complete.
