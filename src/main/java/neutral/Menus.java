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
        if (action == null || target == null || target.isEmpty() || target.charAt(0) != '<') return target;
        String name = action.name();
        boolean widget = action == MenuAction.CC_OP || action == MenuAction.CC_OP_LOW_PRIORITY
            || name.startsWith("ITEM_") && name.endsWith("_OPTION")
            || name.equals("ITEM_USE") || name.equals("EXAMINE_ITEM")
            || action == MenuAction.WIDGET_TARGET || name.startsWith("WIDGET_") && name.endsWith("_OPTION");
        if (widget && !p.accepts(param)) return target;
        Matcher m = FIRST.matcher(target);
        if (!m.find()) return target;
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
            if (color == 0xffff00) to = p.yellow;
        }
        else if (name.startsWith("GAME_OBJECT_") || action == MenuAction.EXAMINE_OBJECT)
        {
            if (color == 0xffff) to = p.cyan;
            if (color == 0xff) to = p.blue;
        }
        else if (widget || name.startsWith("GROUND_ITEM_") || action == MenuAction.EXAMINE_ITEM_GROUND)
        {
            if (color == 0xff9040 || color == Palette.ORANGE || color == 0xff9933) to = p.orange;
            if (widget && color == 0xff) to = p.blue;
            if (widget && color == 0xffff) to = p.cyan;
            if (widget && color == 0xff00) to = p.green;
            if (widget && color == 0xff0000) to = p.red;
            if (Palette.combatText(target)) return target;
        }
        return to == Palette.OFF || color == to ? target : Palette.tag(to) + target.substring(m.end());
    }

    void update(MenuEntry[] entries, Palette p)
    {
        restore(entries);
        if (p.inactive()) return;
        for (MenuEntry entry : entries)
        {
            String before = entry.getTarget();
            String after = recolor(entry.getType(), entry.getParam1(), before, p);
            if (before != after)
            {
                last.put(entry, new Change(entry, before, after));
                entry.setTarget(after);
            }
        }
    }

    void clear()
    {
        last.clear();
    }

    void restore(MenuEntry[] current)
    {
        for (MenuEntry entry : current)
        {
            Change change = last.get(entry);
            if (change != null && change.matches(entry)) entry.setTarget(change.before);
        }
        last.clear();
    }

    private static final class Change
    {
        final String before, after;
        final MenuAction action;
        final int param, id;
        Change(MenuEntry entry, String before, String after)
        {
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
                && entry.getIdentifier() == id && after.equals(entry.getTarget());
        }
    }
}
