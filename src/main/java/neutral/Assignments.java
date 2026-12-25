package neutral;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

final class Assignments
{
    static Map<String,Integer> parse(String data)
    {
        Map<String,Integer> result = new TreeMap<>();
        if (data == null || data.isEmpty()) return result;
        for (String pair : data.split(","))
        {
            if (!pair.matches("[ino][0-9]{1,10}=[0-9a-fA-F]{6}")) continue;
            int split = pair.indexOf('=');
            result.put(pair.substring(0, split), Integer.parseInt(pair.substring(split + 1), 16));
        }
        return result;
    }

    static String save(String data, String key, int rgb)
    {
        Map<String,Integer> values = parse(data);
        if (rgb < 0) values.remove(key);
        else values.put(key, rgb & 0xffffff);
        return values.entrySet().stream().map(e -> e.getKey() + "=" + String.format("%06x", e.getValue()))
            .collect(Collectors.joining(","));
    }

    static String key(MenuEntry e)
    {
        MenuAction action = e.getType();
        if (action == null) return null;
        String a = action.name();
        if (a.startsWith("NPC_") || action == MenuAction.EXAMINE_NPC)
        {
            NPC npc = e.getNpc();
            return npc == null || npc.getId() < 0 ? null : "n" + npc.getId();
        }
        if (a.startsWith("GAME_OBJECT_") || action == MenuAction.EXAMINE_OBJECT)
            return e.getIdentifier() < 0 ? null : "o" + e.getIdentifier();
        if (a.startsWith("GROUND_ITEM_") || action == MenuAction.EXAMINE_ITEM_GROUND)
            return e.getIdentifier() < 0 ? null : "i" + e.getIdentifier();
        if (action != MenuAction.CC_OP && action != MenuAction.CC_OP_LOW_PRIORITY
            && action != MenuAction.WIDGET_TARGET && !a.startsWith("ITEM_") && action != MenuAction.EXAMINE_ITEM
            && !Menus.bankPlugin(action, e.getParam1())) return null;
        int group = e.getParam1() >>> 16;
        if (group == InterfaceID.CHATBOX || group == InterfaceID.PM_CHAT || group == InterfaceID.FRIENDS) return null;
        int id = e.getItemId();
        if (group == InterfaceID.WORNITEMS)
        {
            Widget w = e.getWidget();
            Widget child = w == null ? null : w.getChild(1);
            if (child != null && child.getItemId() > 0) id = child.getItemId();
        }
        if (id < 0 && (action == MenuAction.EXAMINE_ITEM || a.startsWith("ITEM_"))) id = e.getIdentifier();
        return id > 0 ? "i" + id : null;
    }

    static void add(Menu menu, MenuEntry[] entries, Palette palette, BiConsumer<String,Integer> action)
    {
        Map<String,String> targets = new LinkedHashMap<>();
        for (int i = entries.length - 1; i >= 0 && targets.size() < 20; i--)
        {
            MenuEntry e = entries[i];
            String target = e.getTarget();
            if (target == null || target.isEmpty() || target.contains(" -> ")) continue;
            String id = key(e);
            if (id != null) targets.putIfAbsent(id, target);
        }
        if (targets.isEmpty() || entries.length > 450) return;
        Menu parent = targets.size() > 1
            ? menu.createMenuEntry(1).setOption("Interface Palette").setType(MenuAction.RUNELITE).createSubMenu()
            : menu;
        targets.forEach((key, name) -> {
            int index = parent == menu ? 1 : -1;
            parent.createMenuEntry(index).setType(MenuAction.RUNELITE).setOption("Recolor").setTarget(name)
                .onClick(e -> action.accept(key, palette.individual.getOrDefault(key, 0xffffff)));
            if (palette.individual.containsKey(key))
                parent.createMenuEntry(index).setType(MenuAction.RUNELITE).setOption("Reset color").setTarget(name)
                    .onClick(e -> action.accept(key, -1));
        });
    }
}
