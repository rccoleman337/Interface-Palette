# <img src="icon.png" alt="" width="32" height="32"> Interface Palette

Turn orange headings white, match your bank to a resource pack, or give a favorite NPC its own menu color. A fresh install changes only orange to white.

| Original colors | Custom palette |
| --- | --- |
| ![Account panel with orange labels and a red membership status](docs/before.png) | ![The same panel with blue labels and a white status](docs/after.png) |

## Getting Started

Click the **three gray lines** in the RuneLite sidebar and open **Interface Elements**. Each colored square shows the original color. Check a row, then click its hex value to choose a replacement. Uncheck it to restore the game color and keep your choice for later.

| Default Settings | Status Indicators Enabled |
| --- | --- |
| <img src="docs/palette.png" width="212" alt="Default sidebar with Orange enabled"> | <img src="docs/status.png" width="212" alt="Expanded color settings for resource orbs, friends and diaries"> |

## Interface Elements

| Color | Examples |
| --- | --- |
| Orange | Your Combat Lvl, interface titles, item names, quest headings and bank controls |
| Yellow | Skill numbers, NPC names, chat filters and journal headings |
| Cyan | Scenery names and cyan labels |
| Blue | Journal links, locations and blue interface labels |
| Green | Spell names, enabled chat filters and positive status text |
| Red | Disabled chat filters, warnings and unmet requirements |

**Bank Override** gives bank labels, the divider, and supported bank menu names their own color. It takes priority over Orange even when Orange is off. Turn both off to restore the original bank heading and the red Bank Tags name.

**Menu Hover** changes the highlighted action in standard right-click menus. Try the default lavender, `#B69BD9`. Scrollable menus and menus drawn by other plugins may look different.

**Overhead Chat** changes plain player speech above characters. It skips existing color formatting and leaves NPC dialogue alone. If another plugin colors a message first, its color stays. Chatbox messages, private messages and the typing field keep their colors.

**Tooltips** changes pale game tooltip backgrounds, including prayer descriptions. Try light gray at 85% **Tooltip Opacity**. The lettering stays solid.

## Status Indicators

Each category starts off. Enable one to reveal its colors in the sidebar. RuneLite’s settings gear always shows all rows.

| Setting | What changes |
| --- | --- |
| Resource Orbs | **Full / Boosted** colors Hitpoints and Prayer at or above their base levels, plus run and special attack energy at 100%. Lower values, including zero, keep their usual colors. |
| Friends List | Pick separate colors for **Offline**, **Different World** and **Same World**. Friend names stay unchanged. |
| Achievement Diaries | **Not Started**, **In Progress** and **Completed** color area names and task counts together. Progress bars and locked entries keep their game colors. |

For quest list progress, search **quest text colour** in the game’s **All Settings**. The general palette still applies to supported quest journal text.

## Options

- **Individual Recoloring** lets you Shift + right-click an item, NPC or object and select **Recolor**. If several targets are available, open the **Interface Palette** submenu. Use **Reset color** to remove one assignment. Individual colors take priority over bank and general colors. Variants with different IDs may need separate assignments. Player names are excluded.
- **Toggle Plugin** assigns a hotkey to suspend and resume your palette without losing settings. Press Escape while binding to clear the shortcut.
- **Sidebar Icon** hides or shows the three gray lines. Restore the icon from the RuneLite plugin settings gear.

**Reset to Defaults** asks for confirmation and clears individual assignments. To see original colors temporarily, use the hotkey instead.

Designed and field-tested by contxt. Implementation assistance from OpenAI Codex. For development and verification, see [REVIEW.md](REVIEW.md).
