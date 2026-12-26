package neutral;

import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.InterfaceID;

final class Status
{
    private static final Pattern TAG = Pattern.compile("(?i)<col=[0-9a-f]{1,8}>");
    private static final Pattern TIP_COLORS = Pattern.compile(
        "(?i)<col=(?:0x|#)?[0-9a-f]{1,8}>|@(?:red|gre|blu|yel|cya|mag|whi|bla|dre|dbl|dma|lre|or[1-4]|gr[1-3])@");
    private static final Pattern AREA = Pattern.compile(
        "(?i)Ardougne|Desert|Falador|Fremennik|Kandarin|Karamja|Kourend(?: (&|and) Kebos)?|Lumbridge(?: (&|and) Draynor)?|Morytania|Varrock|Western Provinces|Wilderness");
    private static final Pattern COUNT = Pattern.compile("[0-9]{1,3} */ *[0-9]{1,3}");
    int hp, prayer, world;

    private int unstarted = 0xff0000, active = 0xffff00, complete = 0x0dc10d, unavailable = 0x9f9f9f;

    // Quest list scripts store RGB + 1. Zero selects the built-in color.
    private static int nativeColor(int setting, int fallback)
    {
        return setting > 0 && setting <= 0x1000000 ? setting - 1 : fallback;
    }

    void readQuests(Client client)
    {
        unstarted = nativeColor(client.getVarpValue(VarPlayerID.QUESTLIST_COLOUR_NOT_STARTED), 0xff0000);
        active = nativeColor(client.getVarpValue(VarPlayerID.QUESTLIST_COLOUR_IN_PROGRESS), 0xffff00);
        complete = nativeColor(client.getVarpValue(VarPlayerID.QUESTLIST_COLOUR_COMPLETED), 0x0dc10d);
        unavailable = nativeColor(client.getVarpValue(VarPlayerID.QUESTLIST_COLOUR_UNAVAILABLE), 0x9f9f9f);
    }

    int questColor(Palette p, int source)
    {
        int rgb = source & 0xffffff;
        // Don't guess when two native states have the same source color.
        int matches = (rgb == unstarted ? 1 : 0) + (rgb == active ? 1 : 0)
            + (rgb == complete ? 1 : 0) + (rgb == unavailable ? 1 : 0);
        if (matches != 1) return Palette.OFF;
        if (rgb == unstarted) return p.questNew;
        if (rgb == active) return p.questActive;
        return rgb == complete ? p.questDone : p.questNew;
    }

    private int musicLocked = 0xff0000, musicUnlocked = 0x0dc10d;
    private int musicPlaying = 0x3ce6e6, musicUnavailable = 0x9f9f9f;

    static boolean musicName(int id)
    {
        return id == InterfaceID.Music.JUKEBOX || id == InterfaceID.Music.NOW_PLAYING_TEXT;
    }

    void readMusic(Client client)
    {
        musicLocked = nativeColor(client.getVarpValue(VarPlayerID.MUSIC_PLAYER_COLOUR_LOCKED), 0xff0000);
        musicUnlocked = nativeColor(client.getVarpValue(VarPlayerID.MUSIC_PLAYER_COLOUR_UNLOCKED), 0x0dc10d);
        musicPlaying = nativeColor(client.getVarpValue(VarPlayerID.MUSIC_PLAYER_COLOUR_PLAYING), 0x3ce6e6);
        musicUnavailable = nativeColor(client.getVarpValue(VarPlayerID.MUSIC_PLAYER_COLOUR_UNAVAILABLE), 0x9f9f9f);
    }

    int musicColor(int id, Palette p, int source)
    {
        int rgb = source & 0xffffff;
        if (id == InterfaceID.Music.NOW_PLAYING_TEXT)
            return rgb == musicPlaying ? p.playing : Palette.OFF;
        if (rgb == musicUnavailable) return Palette.OFF;
        int matches = (rgb == musicLocked ? 1 : 0) + (rgb == musicUnlocked ? 1 : 0)
            + (rgb == musicPlaying ? 1 : 0);
        if (matches != 1) return Palette.OFF;
        if (rgb == musicPlaying) return p.playing;
        return rgb == musicLocked ? p.locked : p.unlocked;
    }

    void read(Client client)
    {
        hp = client.getRealSkillLevel(Skill.HITPOINTS);
        prayer = client.getRealSkillLevel(Skill.PRAYER);
        world = client.getWorld();
    }

    static boolean isOrb(int id)
    {
        switch (id >>> 16)
        {
            case InterfaceID.ORBS:
            case InterfaceID.ORBS_NOMAP:
            case InterfaceID.ORBS_OSM:
            case InterfaceID.ORBS_OSM_NOMAP: return true;
            default: return false;
        }
    }

    static boolean roster(int id)
    {
        return id == InterfaceID.ChatchannelCurrent.LIST || id == InterfaceID.ClansSidepanel.PLAYERLIST
            || id == InterfaceID.ClansGuestSidepanel.PLAYERLIST;
    }

    static boolean special(int id, Palette p)
    {
        return isOrb(id) || roster(id) || id == InterfaceID.Friends.LIST || (p.questStatus && id == InterfaceID.AreaTask.TASKBOX);
    }

    private int maximum(int id)
    {
        switch (id)
        {
            case InterfaceID.Orbs.HEALTH_TEXT:
            case InterfaceID.OrbsNomap.HEALTH_TEXT:
            case InterfaceID.OrbsOsm.HEALTH_TEXT:
            case InterfaceID.OrbsOsmNomap.HEALTH_TEXT:
                return hp;
            case InterfaceID.Orbs.PRAYER_TEXT:
            case InterfaceID.OrbsNomap.PRAYER_TEXT:
            case InterfaceID.OrbsOsm.PRAYER_TEXT:
            case InterfaceID.OrbsOsmNomap.PRAYER_TEXT:
                return prayer;
            case InterfaceID.Orbs.RUNENERGY_TEXT:
            case InterfaceID.OrbsNomap.RUNENERGY_TEXT:
            case InterfaceID.OrbsOsm.RUNENERGY_TEXT:
            case InterfaceID.OrbsOsmNomap.RUNENERGY_TEXT:
                return 100;
            case InterfaceID.Orbs.SPECENERGY_TEXT:
            case InterfaceID.OrbsNomap.SPECENERGY_TEXT:
            case InterfaceID.OrbsOsm.SPECENERGY_TEXT:
            case InterfaceID.OrbsOsmNomap.SPECENERGY_TEXT:
                return 100;
            default: return 0;
        }
    }

    static String tooltipText(String value, int color)
    {
        if (value.indexOf('<') < 0 && value.indexOf('@') < 0) return value;
        return TIP_COLORS.matcher(value).replaceAll(Palette.tag(color));
    }

    static String replaceTags(String value, int color)
    {
        return value.indexOf('<') < 0 ? value : TAG.matcher(value).replaceAll(Palette.tag(color));
    }

    private static int number(String text)
    {
        if (text.isEmpty() || text.length() > 5) return -1;
        int n = 0;
        for (int i = 0; i < text.length(); i++)
        {
            int v = text.charAt(i) - '0';
            if (v < 0 || v > 9) return -1;
            n = n * 10 + v;
        }
        return n;
    }

    int color(int id, String text, Palette p, int source)
    {
        if (text == null || text.isEmpty()) return -1;
        // Scripts 1658 and 4399 use a separate W### column. A player may be named W301.
        if (roster(id))
        {
            if (source == 0x0dc10d || source == 0xffff64)
            {
                if (!text.startsWith("W") || number(text.substring(1)) <= 0) return Palette.OFF;
                return source == 0x0dc10d ? p.sameWorld : p.otherWorld;
            }
            return Palette.OFF;
        }
        if (isOrb(id) && p.full < 0 || id == InterfaceID.Friends.LIST && p.offline < 0
            || id == InterfaceID.AreaTask.TASKBOX && p.diaryNew < 0) return -1;
        String plain = text.indexOf('<') < 0 ? text : text.replaceAll("<[^>]*>", "");
        plain = plain.replace('\u00a0', ' ').trim();
        if (id == InterfaceID.Friends.LIST)
        {
            if (source == 0xffffff) return Palette.OFF;
            if (plain.equalsIgnoreCase("Offline")) return p.offline;
            if (plain.startsWith("Classic ") && number(plain.substring(8)) > 0) return p.otherWorld;
            if (!plain.startsWith("World ")) return -1;
            int server = number(plain.substring(6));
            if (server <= 0 || world <= 0) return -1;
            return server == world ? p.sameWorld : p.otherWorld;
        }
        if (id == InterfaceID.AreaTask.TASKBOX)
        {
            if (!AREA.matcher(plain).matches() && !COUNT.matcher(plain).matches()) return -1;
            switch (source & 0xffffff)
            {
                case 0xff0000: return p.diaryNew;
                case 0xffff00: return p.diaryActive;
                case 0x0dc10d: case 0x00ff00: return p.diaryDone;
                default: return -1;
            }
        }
        int max = maximum(id);
        if (plain.endsWith("%")) plain = plain.substring(0, plain.length()-1);
        return max > 0 && number(plain) >= max ? p.full : -1;
    }
}
