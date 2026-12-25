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

    @ConfigSection(name="Options", description="Manage the sidebar icon and quest progress colors", position=1)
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

    @ConfigItem(keyName="tipsEnabled", name="Tooltip background", description="Choose a light background for dark tooltip text", section=ELEMENTS, position=12)
    default boolean tipsEnabled() { return false; }

    @ConfigItem(keyName="tips", name="    \u21b3 Color", description="Choose a light background for dark tooltip text", section=ELEMENTS, position=13)
    default Color tips() { return Color.WHITE; }

    @ConfigItem(keyName="bankEnabled", name="Bank override", description="Set bank labels, tag titles and the divider independently of Orange", section=ELEMENTS, position=15)
    default boolean bankEnabled() { return false; }

    @ConfigItem(keyName="bank", name="    \u21b3 Color", description="Set bank labels, tag titles and the divider independently of Orange", section=ELEMENTS, position=16)
    default Color bank() { return Color.WHITE; }

    @net.runelite.client.config.Range(min=0, max=100)
    @ConfigItem(keyName="opacity", name="Tooltip opacity (%)", description="Change the background opacity while keeping text solid", section=ELEMENTS, position=14)
    default int opacity() { return 100; }

    @ConfigItem(keyName="sidebar", name="Sidebar icon", description="Show the compact palette next to the game", section=OPTIONS, position=0)
    default boolean sidebar() { return true; }

    @ConfigItem(keyName="questStatus", name="Vanilla quest list colors", description="Preserve progress colors in quest and Achievement Diary lists", section=OPTIONS, position=1)
    default boolean questStatus() { return true; }
}
