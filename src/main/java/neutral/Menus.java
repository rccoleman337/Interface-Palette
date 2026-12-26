package neutral;

import java.util.IdentityHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.gameval.InterfaceID;

// Only the leading target tag is eligible. Later tags can encode combat levels.
final class Menus
{
    private static final Pattern FIRST = Pattern.compile("^<col=([0-9a-f]{1,6})>", Pattern.CASE_INSENSITIVE);
    private final IdentityHashMap<MenuEntry, Change> last = new IdentityHashMap<>();

    static String recolor(MenuAction action, int param, String target, Palette p)
    {
        return recolor(action, param, target, p, null);
    }

    static boolean bankPlugin(MenuAction action, int param)
    {
        return Palette.bankWidget(param) && (action == MenuAction.RUNELITE || action == MenuAction.RUNELITE_LOW_PRIORITY);
    }

    private static String recolor(MenuAction action, int param, String target, Palette p, Integer individual)
    {
        if (action == null || target == null || target.isEmpty() || target.charAt(0) != '<') return target;
        if (param == InterfaceID.Orbs.XP_DROPS && p.orange != Palette.OFF
            && target.equals("<col=ff9040>XP drops</col>"))
            return Palette.tag(p.orange) + "XP drops</col>";
        String name = action.name();
        boolean widget = action == MenuAction.CC_OP || action == MenuAction.CC_OP_LOW_PRIORITY
            || name.startsWith("ITEM_") && name.endsWith("_OPTION")
            || name.equals("ITEM_USE") || name.equals("EXAMINE_ITEM")
            || action == MenuAction.WIDGET_TARGET || name.startsWith("WIDGET_") && name.endsWith("_OPTION");
        boolean bank = (Palette.bankWidget(param) && widget) || bankPlugin(action, param);
        if (widget && (!p.accepts(param)
            || param >>> 16 == InterfaceID.QUESTLIST || param >>> 16 == InterfaceID.AREA_TASK
            || Status.isOrb(param))) return target;
        Matcher m = FIRST.matcher(target);
        if (!m.find() || target.contains(" -> ")) return target;
        int color = Integer.parseInt(m.group(1), 16);
        int to = Palette.OFF;
        if (name.startsWith("NPC_") || action == MenuAction.EXAMINE_NPC)
        {
            // A shared name/level color cannot safely be replaced.
            if (Palette.combatText(target))
            {
                int split = target.toLowerCase(java.util.Locale.ROOT).indexOf("<col=", m.end());
                if (split < 0 || !Palette.combatText(target.substring(split))) return target;
            }
            if (color == 0xffff00) to = individual != null ? individual : p.yellow;
        }
        else if (name.startsWith("GAME_OBJECT_") || action == MenuAction.EXAMINE_OBJECT)
        {
            if (color == 0xffff) to = individual != null ? individual : p.cyan;
            if (color == 0xff) to = individual != null ? individual : p.blue;
        }
        else if (bank || widget || name.startsWith("GROUND_ITEM_") || action == MenuAction.EXAMINE_ITEM_GROUND)
        {
            if (Palette.orangeInk(color))
                to = individual != null ? individual : (bank ? p.bankColor() : p.orange);
            if (widget && color == 0xff) to = p.blue;
            if (widget && color == 0xffff) to = p.cyan;
            if (widget && color == 0xff00) to = p.green;
            if (widget && color == 0xff0000) to = p.red;
            if (individual != null && widget && (color == 0xffffff || color == 0 || color == 0xff
                || color == 0xffff || color == 0xff00 || color == 0xff0000)) to = individual;
            if (Palette.combatText(target)) return target;
        }
        return to == Palette.OFF || color == to ? target : Palette.tag(to) + target.substring(m.end());
    }

    // Scripts 287 and 290 put the colored word in the action, leaving the target empty.
    static String bankOption(String option, int ink)
    {
        if (ink == Palette.OFF || option == null) return option;
        switch (option)
        {
            case "Enable <col=ff9040>Swap":
            case "Enable <col=ff9040>Insert":
            case "Enable <col=ff9040>Copy":
            case "Enable <col=ff9040>Notes":
            case "Disable <col=ff9040>Notes":
                return option.replace("<col=ff9040>", Palette.tag(ink));
            default: return option;
        }
    }

    private Palette lastPalette;

    boolean needsRefresh(Palette p)
    {
        return lastPalette != p;
    }

    void update(MenuEntry[] entries, Palette p)
    {
        restore(entries);
        lastPalette = p;
        if (p.inactive() && p.individual.isEmpty()) return;
        for (MenuEntry entry : entries)
        {
            String before = entry.getTarget();
            if (Palette.bankWidget(entry.getParam1()) && (entry.getType() == MenuAction.CC_OP
                || entry.getType() == MenuAction.CC_OP_LOW_PRIORITY))
            {
                String option = entry.getOption();
                String adjusted = bankOption(option, p.bankColor());
                if (adjusted != option)
                {
                    last.put(entry, new Change(entry, option, adjusted, true));
                    entry.setOption(adjusted);
                    continue;
                }
            }
            if (before == null || before.isEmpty()) continue;
            String key = p.individual.isEmpty() ? null : Assignments.key(entry);
            Integer custom = key == null ? null : p.individual.get(key);
            String after = recolor(entry.getType(), entry.getParam1(), before, p, custom);
            if (before != after)
            {
                last.put(entry, new Change(entry, before, after, false));
                entry.setTarget(after);
            }
        }
    }

    void clear()
    {
        last.clear();
        lastPalette = null;
    }

    void restore(MenuEntry[] current)
    {
        for (MenuEntry entry : current)
        {
            Change change = last.get(entry);
            if (change != null && change.matches(entry))
            {
                if (change.option) entry.setOption(change.before);
                else entry.setTarget(change.before);
            }
        }
        last.clear();
        lastPalette = null;
    }

    private static final class Change
    {
        final String before, after;
        final MenuAction action;
        final int param, id;
        final boolean option;
        Change(MenuEntry entry, String before, String after, boolean option)
        {
            this.option = option;
            action = entry.getType();
            param = entry.getParam1();
            id = entry.getIdentifier();
            this.before = before;
            this.after = after;
        }

        // RuneLite can reuse an entry for a different target on a later tick.
        boolean matches(MenuEntry entry)
        {
            return entry.getType() == action && entry.getParam1() == param
                && entry.getIdentifier() == id && after.equals(option ? entry.getOption() : entry.getTarget());
        }
    }
}
