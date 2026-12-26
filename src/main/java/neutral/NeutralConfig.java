package neutral;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("neutralLabels")
public interface NeutralConfig extends Config
{
    @ConfigSection(name="Text Colors", description=Help.ELEMENTS_SECTION, position=0)
    String ELEMENTS = "interfaceElements";

    @ConfigSection(name="Tooltips", description=Help.TOOLTIPS_SECTION, position=1)
    String TOOLTIPS = "tooltips";

    @ConfigSection(name="Status Indicators", description=Help.STATUS_SECTION, position=2)
    String STATUS = "status";

    @ConfigSection(name="Options", description=Help.OPTIONS_SECTION, position=3)
    String OPTIONS = "options";

    @ConfigItem(keyName="textEnabled", name="Orange", description=Help.TEXT_ENABLED, section=ELEMENTS, position=0)
    default boolean textEnabled() { return true; }

    @ConfigItem(keyName="text", name="    \u21b3 Color", description=Help.TEXT, section=ELEMENTS, position=1)
    default Color text() { return Color.WHITE; }

    @ConfigItem(keyName="yellowEnabled", name="Yellow", description=Help.YELLOW_ENABLED, section=ELEMENTS, position=2)
    default boolean yellowEnabled() { return false; }

    @ConfigItem(keyName="yellow", name="    \u21b3 Color", description=Help.YELLOW, section=ELEMENTS, position=3)
    default Color yellow() { return Color.WHITE; }

    @ConfigItem(keyName="cyanEnabled", name="Cyan", description=Help.CYAN_ENABLED, section=ELEMENTS, position=4)
    default boolean cyanEnabled() { return false; }

    @ConfigItem(keyName="cyan", name="    \u21b3 Color", description=Help.CYAN, section=ELEMENTS, position=5)
    default Color cyan() { return Color.WHITE; }

    @ConfigItem(keyName="blueEnabled", name="Blue", description=Help.BLUE_ENABLED, section=ELEMENTS, position=6)
    default boolean blueEnabled() { return false; }

    @ConfigItem(keyName="blue", name="    \u21b3 Color", description=Help.BLUE, section=ELEMENTS, position=7)
    default Color blue() { return Color.WHITE; }

    @ConfigItem(keyName="greenEnabled", name="Green", description=Help.GREEN_ENABLED, section=ELEMENTS, position=8)
    default boolean greenEnabled() { return false; }

    @ConfigItem(keyName="green", name="    \u21b3 Color", description=Help.GREEN, section=ELEMENTS, position=9)
    default Color green() { return Color.WHITE; }

    @ConfigItem(keyName="redEnabled", name="Red", description=Help.RED_ENABLED, section=ELEMENTS, position=10)
    default boolean redEnabled() { return false; }

    @ConfigItem(keyName="red", name="    \u21b3 Color", description=Help.RED, section=ELEMENTS, position=11)
    default Color red() { return Color.WHITE; }

    @ConfigItem(keyName="overheadEnabled", name="Overhead Chat", description=Help.OVERHEAD_ENABLED, section=OPTIONS, position=6)
    default boolean overheadEnabled() { return false; }

    @ConfigItem(keyName="overhead", name="    ↳ Color", description=Help.OVERHEAD, section=OPTIONS, position=7)
    default Color overhead() { return Color.WHITE; }

    @ConfigItem(keyName="spellTipEnabled", name="Spellbook", description=Help.SPELL_TIP_ENABLED, section=TOOLTIPS, position=0)
    default boolean spellTipEnabled() { return false; }

    @ConfigItem(keyName="spellTipBackground", name="    ↳ Background", description=Help.BACKGROUND, section=TOOLTIPS, position=1)
    default Color spellTipBackground() { return Color.WHITE; }

    @ConfigItem(keyName="spellTipText", name="    ↳ Text", description=Help.LETTERS, section=TOOLTIPS, position=2)
    default Color spellTipText() { return Color.BLACK; }

    @net.runelite.client.config.Range(min=0, max=100)
    @ConfigItem(keyName="spellTipOpacity", name="    ↳ Opacity (%)", description=Help.OPACITY, section=TOOLTIPS, position=3)
    default int spellTipOpacity() { return 100; }

    @ConfigItem(keyName="prayerTipEnabled", name="Prayerbook", description=Help.PRAYER_TIP_ENABLED, section=TOOLTIPS, position=4)
    default boolean prayerTipEnabled() { return false; }

    @ConfigItem(keyName="prayerTipBackground", name="    ↳ Background", description=Help.BACKGROUND, section=TOOLTIPS, position=5)
    default Color prayerTipBackground() { return Color.WHITE; }

    @ConfigItem(keyName="prayerTipText", name="    ↳ Text", description=Help.LETTERS, section=TOOLTIPS, position=6)
    default Color prayerTipText() { return Color.BLACK; }

    @net.runelite.client.config.Range(min=0, max=100)
    @ConfigItem(keyName="prayerTipOpacity", name="    ↳ Opacity (%)", description=Help.OPACITY, section=TOOLTIPS, position=7)
    default int prayerTipOpacity() { return 100; }

    @ConfigItem(keyName="otherTipEnabled", name="Others", description=Help.OTHER_TIP_ENABLED, section=TOOLTIPS, position=8)
    default boolean otherTipEnabled() { return false; }

    @ConfigItem(keyName="otherTipBackground", name="    ↳ Background", description=Help.BACKGROUND, section=TOOLTIPS, position=9)
    default Color otherTipBackground() { return Color.WHITE; }

    @ConfigItem(keyName="otherTipText", name="    ↳ Text", description=Help.LETTERS, section=TOOLTIPS, position=10)
    default Color otherTipText() { return Color.BLACK; }

    @net.runelite.client.config.Range(min=0, max=100)
    @ConfigItem(keyName="otherTipOpacity", name="    ↳ Opacity (%)", description=Help.OPACITY, section=TOOLTIPS, position=11)
    default int otherTipOpacity() { return 100; }

    @ConfigItem(keyName="bankEnabled", name="Bank Override", description=Help.BANK_ENABLED, section=OPTIONS, position=2)
    default boolean bankEnabled() { return false; }

    @ConfigItem(keyName="bank", name="    \u21b3 Color", description=Help.BANK, section=OPTIONS, position=3)
    default Color bank() { return Color.WHITE; }

    @ConfigItem(keyName="sidebar", name="Sidebar Icon", description=Help.SIDEBAR, section=OPTIONS, position=0)
    default boolean sidebar() { return true; }

    @ConfigItem(keyName="hoverEnabled", name="Menu Hover", description=Help.HOVER_ENABLED, section=OPTIONS, position=4)
    default boolean hoverEnabled() { return false; }

    @ConfigItem(keyName="hover", name="    ↳ Color", description=Help.HOVER, section=OPTIONS, position=5)
    default Color hover() { return new Color(0xb69bd9); }

    @ConfigItem(keyName="orbs", name="Orbs", description=Help.ORBS, section=STATUS, position=0)
    default boolean orbs() { return false; }

    @ConfigItem(keyName="full", name="    ↳ Full / Boosted", description=Help.FULL, section=STATUS, position=1)
    default Color full() { return Color.WHITE; }

    @ConfigItem(keyName="friends", name="Player Status", description=Help.FRIENDS, section=STATUS, position=6)
    default boolean friends() { return false; }

    @ConfigItem(keyName="offline", name="    ↳ Offline", description=Help.OFFLINE, section=STATUS, position=7)
    default Color offline() { return Color.RED; }

    @ConfigItem(keyName="otherWorld", name="    ↳ Different World", description=Help.OTHER_WORLD, section=STATUS, position=8)
    default Color otherWorld() { return Color.YELLOW; }

    @ConfigItem(keyName="sameWorld", name="    ↳ Same World", description=Help.SAME_WORLD, section=STATUS, position=9)
    default Color sameWorld() { return Color.GREEN; }

    @ConfigItem(keyName="diaries", name="Achievement Diaries", description=Help.DIARIES, section=STATUS, position=10)
    default boolean diaries() { return false; }

    @ConfigItem(keyName="diaryNew", name="    ↳ Not Started", description=Help.NOT_STARTED, section=STATUS, position=11)
    default Color diaryNew() { return Color.RED; }

    @ConfigItem(keyName="diaryActive", name="    ↳ In Progress", description=Help.IN_PROGRESS, section=STATUS, position=12)
    default Color diaryActive() { return Color.YELLOW; }

    @ConfigItem(keyName="diaryDone", name="    ↳ Completed", description=Help.COMPLETED, section=STATUS, position=13)
    default Color diaryDone() { return new Color(0x0dc10d); }

    @ConfigItem(keyName="quests", name="Quest List", description=Help.QUESTS, section=STATUS, position=14)
    default boolean quests() { return false; }

    @ConfigItem(keyName="questNew", name="    ↳ Not Started", description=Help.NOT_STARTED, section=STATUS, position=15)
    default Color questNew() { return Color.RED; }

    @ConfigItem(keyName="questActive", name="    ↳ In Progress", description=Help.IN_PROGRESS, section=STATUS, position=16)
    default Color questActive() { return Color.YELLOW; }

    @ConfigItem(keyName="questDone", name="    ↳ Completed", description=Help.COMPLETED, section=STATUS, position=17)
    default Color questDone() { return new Color(0x0dc10d); }


    @ConfigItem(keyName="collection", name="Collection Log", description=Help.COLLECTION, section=STATUS, position=19)
    default boolean collection() { return false; }
    @ConfigItem(keyName="collectionNew", name="    \u21b3 Not Started", description=Help.NOT_STARTED, section=STATUS, position=20)
    default Color collectionNew() { return new Color(0xff0000); }
    @ConfigItem(keyName="collectionActive", name="    \u21b3 In Progress", description=Help.MILESTONE, section=STATUS, position=21)
    default Color collectionActive() { return new Color(0xffff00); }
    @ConfigItem(keyName="collectionDone", name="    \u21b3 Completed", description=Help.COMPLETED, section=STATUS, position=22)
    default Color collectionDone() { return new Color(0x0dc10d); }

    @ConfigItem(keyName="combat", name="Combat Achievements", description=Help.COMBAT, section=STATUS, position=23)
    default boolean combat() { return false; }
    @ConfigItem(keyName="combatNew", name="    \u21b3 Not Started", description=Help.NOT_STARTED, section=STATUS, position=24)
    default Color combatNew() { return new Color(0x9f9f9f); }
    @ConfigItem(keyName="combatActive", name="    \u21b3 In Progress", description=Help.MILESTONE, section=STATUS, position=25)
    default Color combatActive() { return new Color(0xffff00); }
    @ConfigItem(keyName="combatDone", name="    \u21b3 Completed", description=Help.COMPLETED, section=STATUS, position=26)
    default Color combatDone() { return new Color(0x0dc10d); }

    @ConfigItem(keyName="music", name="Music Player", description=Help.MUSIC, section=STATUS, position=30)
    default boolean music() { return false; }

    @ConfigItem(keyName="locked", name="    \u21b3 Locked", description=Help.LOCKED, section=STATUS, position=31)
    default Color locked() { return Color.RED; }

    @ConfigItem(keyName="unlocked", name="    \u21b3 Unlocked", description=Help.UNLOCKED, section=STATUS, position=32)
    default Color unlocked() { return new Color(0x0dc10d); }

    @ConfigItem(keyName="playing", name="    \u21b3 Playing", description=Help.PLAYING, section=STATUS, position=33)
    default Color playing() { return new Color(0x3ce6e6); }

    @ConfigItem(keyName="individual", name="Individual Recoloring", description=Help.INDIVIDUAL, section=OPTIONS, position=1)
    default boolean individual() { return false; }

    @ConfigItem(keyName="toggle", name="Toggle Plugin", description=Help.TOGGLE, section=OPTIONS, position=8)
    default net.runelite.client.config.Keybind toggle() { return net.runelite.client.config.Keybind.NOT_SET; }

    @ConfigItem(keyName="assignments", name="Assignments", description="Individual menu colors", hidden=true)
    default String assignments() { return ""; }
}
