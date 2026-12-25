package neutral;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("neutralLabels")
public interface NeutralConfig extends Config
{
    @ConfigSection(name="Interface Elements", description="Adjust text colors, tooltip backgrounds and bank labels", position=0)
    String ELEMENTS = "interfaceElements";

    @ConfigSection(name="Status Indicators", description="Customize resource and list colors separately", position=1)
    String STATUS = "status";

    @ConfigSection(name="Options", description="Sidebar, individual colors and shortcut", position=2)
    String OPTIONS = "options";

    @ConfigItem(keyName="textEnabled", name="Orange", description="Headings, items and bank divider", section=ELEMENTS, position=0)
    default boolean textEnabled() { return true; }

    @ConfigItem(keyName="text", name="    \u21b3 Color", description="Headings, items and bank divider", section=ELEMENTS, position=1)
    default Color text() { return Color.WHITE; }

    @ConfigItem(keyName="yellowEnabled", name="Yellow", description="Skills, NPC names, chat filters and journals", section=ELEMENTS, position=2)
    default boolean yellowEnabled() { return false; }

    @ConfigItem(keyName="yellow", name="    \u21b3 Color", description="Skills, NPC names, chat filters and journals", section=ELEMENTS, position=3)
    default Color yellow() { return Color.WHITE; }

    @ConfigItem(keyName="cyanEnabled", name="Cyan", description="Scenery names and cyan labels", section=ELEMENTS, position=4)
    default boolean cyanEnabled() { return false; }

    @ConfigItem(keyName="cyan", name="    \u21b3 Color", description="Scenery names and cyan labels", section=ELEMENTS, position=5)
    default Color cyan() { return Color.WHITE; }

    @ConfigItem(keyName="blueEnabled", name="Blue", description="Blue labels and journal links", section=ELEMENTS, position=6)
    default boolean blueEnabled() { return false; }

    @ConfigItem(keyName="blue", name="    \u21b3 Color", description="Blue labels and journal links", section=ELEMENTS, position=7)
    default Color blue() { return Color.WHITE; }

    @ConfigItem(keyName="greenEnabled", name="Green", description="Also changes progress indicators and spell names", section=ELEMENTS, position=8)
    default boolean greenEnabled() { return false; }

    @ConfigItem(keyName="green", name="    \u21b3 Color", description="Also changes progress indicators and spell names", section=ELEMENTS, position=9)
    default Color green() { return Color.WHITE; }

    @ConfigItem(keyName="redEnabled", name="Red", description="Also changes warnings and unmet requirements", section=ELEMENTS, position=10)
    default boolean redEnabled() { return false; }

    @ConfigItem(keyName="red", name="    \u21b3 Color", description="Also changes warnings and unmet requirements", section=ELEMENTS, position=11)
    default Color red() { return Color.WHITE; }

    @ConfigItem(keyName="overheadEnabled", name="Overhead Chat", description="Color plain player speech. Existing formatting takes priority.", section=ELEMENTS, position=18)
    default boolean overheadEnabled() { return false; }

    @ConfigItem(keyName="overhead", name="    ↳ Color", description="Player overhead speech", section=ELEMENTS, position=19)
    default Color overhead() { return Color.WHITE; }

    @ConfigItem(keyName="tipsEnabled", name="Tooltips", description="Choose a light background for dark tooltip text", section=ELEMENTS, position=20)
    default boolean tipsEnabled() { return false; }

    @ConfigItem(keyName="tips", name="    \u21b3 Color", description="Choose a light background for dark tooltip text", section=ELEMENTS, position=21)
    default Color tips() { return Color.WHITE; }

    @ConfigItem(keyName="bankEnabled", name="Bank Override", description="Set bank labels, tag titles and the divider independently of Orange", section=ELEMENTS, position=23)
    default boolean bankEnabled() { return false; }

    @ConfigItem(keyName="bank", name="    \u21b3 Color", description="Set bank labels, tag titles and the divider independently of Orange", section=ELEMENTS, position=24)
    default Color bank() { return Color.WHITE; }

    @net.runelite.client.config.Range(min=0, max=100)
    @ConfigItem(keyName="opacity", name="Tooltip Opacity (%)", description="Change the background opacity while keeping text solid", section=ELEMENTS, position=22)
    default int opacity() { return 100; }

    @ConfigItem(keyName="sidebar", name="Sidebar Icon", description="Show the compact palette next to the game", section=OPTIONS, position=0)
    default boolean sidebar() { return true; }

    @ConfigItem(keyName="hoverEnabled", name="Menu Hover", description="Highlight the hovered action in standard right-click menus", section=ELEMENTS, position=16)
    default boolean hoverEnabled() { return false; }

    @ConfigItem(keyName="hover", name="    ↳ Color", description="Highlight the hovered action in standard right-click menus", section=ELEMENTS, position=17)
    default Color hover() { return new Color(0xb69bd9); }

    @ConfigItem(keyName="orbs", name="Resource Orbs", description="HP, prayer, run and special attack numbers at or above full. Lower values keep game colors.", section=STATUS, position=0)
    default boolean orbs() { return false; }

    @ConfigItem(keyName="full", name="    ↳ Full / Boosted", description="HP, prayer, run and special attack numbers at or above full. Lower values keep game colors.", section=STATUS, position=1)
    default Color full() { return Color.WHITE; }

    @ConfigItem(keyName="friends", name="Friends List", description="Only friend availability text", section=STATUS, position=6)
    default boolean friends() { return false; }

    @ConfigItem(keyName="offline", name="    ↳ Offline", description="Only friend availability text", section=STATUS, position=7)
    default Color offline() { return Color.RED; }

    @ConfigItem(keyName="otherWorld", name="    ↳ Different World", description="Only friend availability text", section=STATUS, position=8)
    default Color otherWorld() { return Color.YELLOW; }

    @ConfigItem(keyName="sameWorld", name="    ↳ Same World", description="Only friend availability text", section=STATUS, position=9)
    default Color sameWorld() { return Color.GREEN; }

    @ConfigItem(keyName="diaries", name="Achievement Diaries", description="Match area names and task counts by progress. Bars keep game colors.", section=STATUS, position=10)
    default boolean diaries() { return false; }

    @ConfigItem(keyName="diaryNew", name="    ↳ Not Started", description="Match area names and task counts by progress. Bars keep game colors.", section=STATUS, position=11)
    default Color diaryNew() { return Color.RED; }

    @ConfigItem(keyName="diaryActive", name="    ↳ In Progress", description="Match area names and task counts by progress. Bars keep game colors.", section=STATUS, position=12)
    default Color diaryActive() { return Color.YELLOW; }

    @ConfigItem(keyName="diaryDone", name="    ↳ Completed", description="Match area names and task counts by progress. Bars keep game colors.", section=STATUS, position=13)
    default Color diaryDone() { return new Color(0x0dc10d); }

    @ConfigItem(keyName="individual", name="Individual Recoloring", description="Shift + right-click to assign or reset colors for items, NPCs and objects", section=OPTIONS, position=1)
    default boolean individual() { return false; }

    @ConfigItem(keyName="toggle", name="Toggle Plugin", description="Temporarily suspend or resume all palette changes", section=OPTIONS, position=2)
    default net.runelite.client.config.Keybind toggle() { return net.runelite.client.config.Keybind.NOT_SET; }

    @ConfigItem(keyName="assignments", name="Assignments", description="Individual menu colors", hidden=true)
    default String assignments() { return ""; }
}
