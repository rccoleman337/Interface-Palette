# <img src="icon.png" alt="" width="32" height="32"> Interface Palette

Turn orange headings white, match your bank to a resource pack, or give a favorite NPC its own menu color. A fresh install changes only orange to white.

| Original colors | Custom palette |
| --- | --- |
| ![Account panel with orange labels and a red membership status](docs/before.png) | ![The same panel with blue labels and a white status](docs/after.png) |

## Getting Started

Click the **three gray lines** in the RuneLite sidebar and open **Text Colors**. Each colored square shows the original color. Check a row, then click its hex value to choose a replacement. Uncheck it to restore the game color and keep your choice for later.

| Default Settings | Tooltips and Status Indicators Enabled |
| --- | --- |
| <img src="docs/palette.png" width="212" alt="Default sidebar with Orange enabled"> | <img src="docs/status.png" width="212" alt="Expanded tooltips and color settings for orbs, friends, diaries, quests, collections, combat achievements, progress bars and music"> |

## Text Colors

| Color | Examples |
| --- | --- |
| Orange | Your Combat Lvl, interface titles, item names, quest headings and bank controls |
| Yellow | Skill numbers, NPC names, chat filters and journal headings |
| Cyan | Object names such as bank booths and doors |
| Blue | Quest journal directions, Show on Map links and typed bank or GE searches |
| Green | Spell names, enabled chat filters and positive status text |
| Red | Quest journal highlights, warnings, unmet requirements and disabled chat filters |

RuneLite Item Stats uses **Orange** for bonus headings, **Green** for positive changes, **Yellow** for capped boosts and **Red** for losses when those colors are enabled. Nonstandard Item Stats colors stay in place. Pick distinct colors for gains and losses.

## Tooltips

Enable any combination of **Spellbook**, **Prayerbook** and **Others**. Each has its own **Background**, **Text** and **Opacity**. Opacity affects the background only. At 0% the fill disappears and the lettering stays solid. At 100% the fill is opaque.

| Category | What changes |
| --- | --- |
| Spellbook | Spell title, description, rune counts and panel background. Icons and borders keep their appearance. |
| Prayerbook | Prayer descriptions and their backgrounds. |
| Others | Bank capacity, the incinerator, skill and emote descriptions, and other supported game panels with the same tooltip layout. Ordinary item hovers and right-click menus keep their own styling. |

Try a black spell background with lavender text at 50% background opacity and a white prayer background with black text at 85%. Pick contrasting colors for each panel. An enabled category overrides general text colors inside that tooltip. Uncheck it to return to normal palette behavior without losing your choices.

The sidebar reveals the controls when you enable a category. In RuneLite’s settings gear, expand **Tooltips** and use the percentage fields. Shared 0.6.5 settings carry over on first activation. If only text was enabled, the initial colors approximate the original game backgrounds.

## Status Indicators

Each category starts off. Enable one to reveal its colors in the sidebar. RuneLite’s settings gear always shows all rows.

| Setting | What changes |
| --- | --- |
| Orbs | **Full / Boosted** colors Hitpoints and Prayer at or above their base levels, plus run and special attack energy at 100%. Lower values, including zero, keep their usual colors. |
| Player Status | Choose **Offline**, **Different World** and **Same World**. World colors also apply to Friends Chat, Clan and Guest Clan. |
| Achievement Diaries | **Not Started**, **In Progress** and **Completed** color area names and task counts together. Locked entries keep their game colors. Each filled segment follows its own diary tier. A finished tier can show **Completed** while the area is still **In Progress**. |
| Quest List | Choose colors for quest and miniquest names. **Not Started** (red), **In Progress** (yellow), and **Completed** (green). |
| Collection Log | **Not Started**, **In Progress** and **Completed** color Obtained counts and overview fractions. The overview fills match their counts. Completed entries also use **Completed** in the category list. Other list entries keep the normal heading color. |
| Combat Achievements | Boss names, levels, tier titles, counts and segmented fills share a status color. Individual tasks use **Not Started** or **Completed**. |
| Music Player | **Locked** and **Unlocked** color the track list. **Playing** colors the current track both above the list and in it. Unavailable tracks keep their native color. |

The wide shaded bars always use **In Progress** from the category you are viewing, even when full. Try lavender for Combat Achievements and blue for Collection Log. The game controls the fill width, track, borders and text. Black and near-black selections retain a subtle charcoal highlight. Empty segments stay empty.

Collection Log progress starts over at each rank. At 100 logged items you just earned Bronze. The bar fills toward Iron over the next 200 items, reaching halfway at 200/300.

If you tested 0.6.8, the separate Progress Bars settings are retired. Your existing category colors now apply to their bars. **Orange** controls the active Collection Log tab and the active boss detail tab.

Turn on **Music Player** to customize track names. With it off, names follow your in-game music colors, even if you change Red or Green. Keep your native track colors distinct so the plugin can tell the states apart.

Quest rows the game marks unavailable share **Not Started**. The Quest List title, section headings, Completed and Quest Points totals still use **Orange**.

Quest List leaves your in-game settings intact. If two states share the same in-game color, the plugin leaves those names alone. Give them distinct colors in **All Settings** by searching for **quest text colour**.

### Inside a quest journal

Use **Text Colors** for the opened page. **Blue** changes the narrative and directions. **Red** changes highlighted words, counts and requirement text, including **None**. Enable both to recolor a mixed line, or set them to the same color for uniform text. Completed steps keep their strikethroughs.

## Options

**Bank Override** gives bank labels, tag names, the divider and supported bank menu names one color. With it off, **Orange** controls the heading and divider, and **Red** controls the red tag name. Disable either color to restore that part of the title independently.

**Menu Hover** changes the highlighted action in standard right-click menus. Try the default lavender, `#B69BD9`. Scrollable menus and menus drawn by other plugins may look different.

**Overhead Chat** changes plain player speech above characters. It skips existing color formatting and leaves NPC dialogue alone. If another plugin colors a message first, its color stays. Chatbox messages, private messages and the typing field keep their colors.

- **Individual Recoloring** lets you Shift + right-click an item, NPC or object and select **Recolor**. If several targets are available, open the **Interface Palette** submenu. Use **Reset color** to remove one assignment. Individual colors take priority over bank and general colors. Variants with different IDs may need separate assignments. Player names are excluded.
- **Toggle Plugin** assigns a hotkey to suspend and resume your palette without losing settings. Press Escape while binding to clear the shortcut.
- **Sidebar Icon** hides or shows the three gray lines. Restore the icon from the RuneLite plugin settings gear.

**Reset to Defaults** asks for confirmation and clears individual assignments. To see original colors temporarily, use the hotkey instead.

Designed and field-tested by contxt. Implementation assistance from OpenAI Codex. For development and verification, see [REVIEW.md](REVIEW.md).
