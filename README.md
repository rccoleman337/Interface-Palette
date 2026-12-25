# <img src="icon.png" alt="" width="32" height="32"> Interface Palette

Change six interface text colors independently. Match your bank to a resource pack, turn orange headings white, or adjust the background behind prayer descriptions.

| Original colors | Custom palette |
| --- | --- |
| ![Account panel with orange labels and a red membership status](docs/before.png) | ![The same panel with blue labels and a white status](docs/after.png) |

The example uses blue and white to show two independent replacements. A fresh install changes only orange to white.

## Sidebar

<img src="docs/palette.png" alt="Interface Palette sidebar with six color rows, quest status protection, tooltip opacity, bank override and reset" width="208">

*Sidebar preview with the default settings. The appearance of controls depends on your RuneLite theme.*

## Start with one color

Open **Interface Palette** from the three gray lines in the RuneLite sidebar. Expand **Interface Elements**. Each dot shows the original color family. Check the row to enable it, then click its color button to choose a replacement. Uncheck it to bring back the game color without losing your choice.

If you prefer a quieter sidebar, turn off **Sidebar icon** under **Options**. You can turn it back on from the plugin settings gear.

| Color | Examples |
| --- | --- |
| Orange | Your Combat Lvl, interface titles, item names, quest headings and bank controls |
| Yellow | Skill numbers, NPC names, chat filters and journal headings |
| Cyan | Scenery names and cyan labels |
| Blue | Journal links, locations and blue interface labels |
| Green | Spell names, enabled chat filters and positive status text |
| Red | Disabled chat filters, warnings and unmet requirements |

## Keep the information you rely on

**Vanilla quest list colors** starts on. It preserves progress colors in the quest and Achievement Diary lists while allowing category headings and the journal pages themselves to use your palette. Turn it off to apply your colors to list progress too. Hover over Red or Green to see which status cues they can change.

The bottom chat tabs follow matching color settings. Chat messages, private messages and the typing field keep their colors. Player menu entries are skipped. NPC names can change while their separately colored combat levels stay intact.

## Tooltips

Enable **Tooltips** under **Interface Elements** to customize pale yellow game tooltips such as prayer descriptions and bank help. Adjust **Tooltip opacity** to see through the background while keeping the text solid. Try a light gray at 85% for dark lettering.

RuneLite draws its brown item overlays separately. Its **Overlay color** setting affects multiple overlays. Interface Palette leaves that shared setting alone.

## Bank

Bank labels and the line between used and available slots follow **Orange**. Enable **Bank override** to pick an independent bank color, even when Orange is off. The whole Bank Tags heading follows that choice, including the custom name. With both Orange and Bank override off, the entire tag heading uses the usual bank orange. Item names in menus still follow the general palette.

## Change your mind?

**Reset to defaults** asks for confirmation before restoring this plugin's settings. Reset turns orange labels and custom bank headings white. Disable Interface Palette to return to the original colors, including the red Bank Tags name. Reopen an existing right-click menu to refresh it.

## Coverage

The plugin matches specific text colors and tooltip fills. Artwork, stack-count sprites, overheads, independently drawn overlays and menu selection highlights can retain their original appearance. Other plugins that edit the same text may affect the result. No resource pack or external program is required.

Designed and field-tested by contxt. Implementation assistance from OpenAI Codex. For development and verification, see [REVIEW.md](REVIEW.md).
