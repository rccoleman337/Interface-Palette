package neutral;

import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InterfaceID;

final class Status
{
    private static final Pattern TAG = Pattern.compile("(?i)<col=[0-9a-f]{1,8}>");
    private static final Pattern AREA = Pattern.compile(
        "(?i)Ardougne|Desert|Falador|Fremennik|Kandarin|Karamja|Kourend(?: (&|and) Kebos)?|Lumbridge(?: (&|and) Draynor)?|Morytania|Varrock|Western Provinces|Wilderness");
    private static final Pattern COUNT = Pattern.compile("[0-9]{1,3} */ *[0-9]{1,3}");
    int hp, prayer, world;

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

    static boolean special(int id, Palette p)
    {
        return isOrb(id) || id == InterfaceID.Friends.LIST || (p.questStatus && id == InterfaceID.AreaTask.TASKBOX);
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
        if (isOrb(id) && p.full < 0 || id == InterfaceID.Friends.LIST && p.offline < 0
            || id == InterfaceID.AreaTask.TASKBOX && p.diaryNew < 0) return -1;
        String plain = text.indexOf('<') < 0 ? text : text.replaceAll("<[^>]*>", "");
        plain = plain.replace('\u00a0', ' ').trim();
        if (id == InterfaceID.Friends.LIST)
        {
            if (plain.equalsIgnoreCase("Offline")) return p.offline;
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
