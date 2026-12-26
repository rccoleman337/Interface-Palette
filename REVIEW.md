# Interface Palette 0.6.10 verification

Extract the complete project to a fresh folder and open PowerShell beside gradlew.bat with a JDK 21 installation. Use a separate RuneLite profile for testing. Avoid running a second copy of Interface Palette from the Plugin Hub in the same development client.

```powershell
.\gradlew.bat clean build run
```

The Gradle 8.10 wrapper runs verifyLabels during check and starts the development client with run. Use clean build alone for automated checks. The src/test directory includes the launcher and tests. Keep all project files together.

## Progress audit and remaining live checks

The live 0.6.7 Widget Inspector showed Collection Log group 621, header text 621.20, child 1. With Red set to white the widget contained `Obtained: <col=ffffff>0/9</col>`. The active tab still looked orange. This establishes the header structure and shows why a screenshot alone cannot identify the original ink. The 0.6.8 recording at 06:00 showed mismatched boss titles, counters and bars. Around 07:35 a full diary tier still awaited a reward. The later Collection Log comparison supported preserving the distinction for completed list entries. The 0.6.9 recording at 02:46 shows 100/300 with the palette off. Scripts 7800 and 7809 select 100 and 300 as the bounds and subtract the lower bound before scaling the fill.

## 0.6.10 live checks

- Compare a new rank, partial rank and near-full rank in Collection Log. Keep the width identical when changing In Progress.
- Check boss levels through filters and completion. Check Player Status across Friends, Friends Chat, Clan and Guest Clan. Hover names on Friends and Ignore.
- Compare bank Swap, Notes and the bank and GE search inputs. Open a private message afterwards and verify ordinary chat is unchanged.
- Hover equipment and a Saradomin brew. Try distinct green, red, yellow and orange values. Check the Customizable XP drops menu with Menu Hover on and off.
- Verify unavailable quest rows share Not Started. The native quest picker still has a separate unavailable ink.

Live verification of 0.6.10 is pending.

## 0.6.9 test plan

1. Give each category distinct colors. Verify toggling a category affects only its own bars. The previous bars switch should be absent in both settings views. Check full and partial diary tiers in the same area. A full but unclaimed tier should follow the game’s flag, independently of area progress.
2. Compare boss and difficulty cards after scrolling, filtering and reopening. Scripts 4800 and 4806 create names separately from script 4807 counters. Pair by original position, allowing cards without counters to keep normal text. Check that levels follow the card and icons remain unchanged.
3. Set Combat Achievements In Progress to lavender and Collection Log In Progress to blue. Inspect all five locations below. Watch the initial fill animation. Switch colors with the panel open, then suspend and resume. Try black and white. The midpoint of a black fill has a dark gray highlight so the profile remains visible.
4. The local cache supplied a 1 by 27 tile with 13 distinct brightness levels for sprite 3391. A separate probe ran the tint on those actual rows and confirmed symmetry and 13 shades for six samples. Automated widget tests check styling and restoration with simulated client APIs. Verify actual rendering and frame time in RuneLite before publication. Test resource packs both on and off. A widget override from another plugin takes priority.


| Surface | Evidence and scope | Verify in the development client |
| --- | --- | --- |
| Collection Log | Script 2731 and the header use distinct roles. Obtained fractions use red #FF0000, yellow #FFFF00 and green #0DC10D. The active tab uses #FFA82F. | Switch through all five tabs. Compare empty, partial and full logs. Check the selected tab, green list names, kill counts, item quantities and hover restoration. |
| Search and latest entries | Scripts 4099 and 7809–7810. A gray search heading alone does not establish progress. Item icons and timestamps have no new progress rule. | Search for hat and an owned item. Check search, back, the empty view and populated Latest Collections. Compare silhouettes and quantity text with the palette suspended. |
| Combat Achievements | Scripts 4800, 4806–4807, 4843–4848 and 5244. Task names use #9F9F9F or #0DC10D. Completed boss names use #0DC10D. Boss detail labels and tabs use Orange. | Filter by tier, type, monster and completion. Scroll, expand tasks and switch Overview and Difficulty on two bosses. Check Combat Level and Kill Count separately. Compare rewards before and after an unlock when available. |
| Segmented fills | Scripts 4807 and 7817 use four fills. Empty counters use #9E9E9E, partial yellow and complete green. Only positive-width filled rectangles five pixels high in recognized containers qualify. | Check the five collection categories, six difficulty tiers and scrolling boss cards. Change a category color with all general text recolors off. Compare widths, tracks, dividers and totals at zero, partial and full progress. |
| Diaries | Scripts 2195 and 2197–2201. Each tier has its own fill. Partial color varies from red toward amber. A separate completion flag supplies #37B514. | Compare locked, empty, mixed-tier and complete areas. Test a finished tier beside a partial one. Confirm the original shading returns on disable. |
| Wide milestone bars | Scripts 4782 and 7809 tile sprite 3391 over track 3392. Only the fill gets a private tinted copy. The game keeps control of size and clipping. | Compare Collection Log milestones, including the small green edge at zero, with the palette off and on. Repeat on combat Overview, Tasks, Rewards and a boss detail page. |
| Remaining text | Script 4397 uses #0DC10D for guest clan actions. Scripts 1039 and 1042 use #FF9040 for XP drops. RuneLite 1.13.10 queues the next combat level heading separately. | Check Find and Chat, Show and Hide XP drops, the right-click menu and next combat level hover. Test with Mouse Highlight and Combat Level enabled and disabled. Verify the numeric lines keep their formatting. |

For each panel, use distinct replacement colors. Toggle the category, suspend, resume, then disable the plugin while the panel is open. Reopen the panel and compare against the original. Repeat with another plugin drawing tooltips. Check frame time while scrolling the boss grid. The top-left menu issue attributed to Clean Visuals is outside this change.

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
4. Use the native quest color picker, including orange, and try all friend states. Check Friends List names and world changes. Compare an incomplete and completed Achievement Diary area, including Ardougne. Verify the area name and count change together. With Achievement Diaries off, the bars revert to game colors.
5. Try Edit-tags, Remove-tag and bank item actions with Orange and Bank Override set differently. Check a tag title and divider, ordinary backpack names and tooltip opacity. Check menu hover on the first and last rows, with menu styling plugins both active and inactive. Verify clicks and menu swaps work normally.
6. Shift + right-click a weapon in inventory, bank and equipment. Pick a color, reopen the menu and check persistence across a restart. Try Reset color. Check ground loot with Ground Items, an NPC with a combat level, scenery, stacked targets and an alternate NPC form. Individual entries should never change left-click actions.
7. Bind the shortcut. Check suspend, resume, shortcut removal, plugin disable and world hopping. Try a normal message, a heart, red: and wave: prefixes and the other overhead plugin's Others toggle. Check both startup orders. Verify silent handoff and automatic recovery.
8. Check frame time in a crowded area and test switching profiles. Capture the original and modified colors, menu context and enabled plugins if reporting unexpected behavior.

Automated checks use simulated widgets, players and menus, the RuneLite event bus and a headless sidebar. They cannot establish live widget IDs, menu renderer behavior or compatibility with every third-party plugin. Do not publish until live testing is complete.
