package neutral;

import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.MenuAction;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.Point;
import net.runelite.api.events.BeforeMenuRender;

/** Only change the action while the standard menu is actually being drawn. */
final class MenuHover
{
    private boolean drawing;

    static int hovered(int x, int y, int width, int height, int count, int mouseX, int mouseY)
    {
        if (mouseX <= x || mouseX >= x + width || mouseY >= y + height) return -1;
        int dy = mouseY - y - 19;
        if (dy < 0 || dy % 15 == 14 || dy / 15 >= count) return -1;
        return count - 1 - dy / 15;
    }

    private static final String XP_TARGET = "<col=ff9040>Customizable XP drops settings</col>";

    void paint(Client client, BeforeMenuRender event, int color, int orange)
    {
        if (drawing || event.isConsumed() || (color < 0 && orange < 0) || client.isMenuScrollable()) return;
        Menu menu = client.getMenu();
        MenuEntry[] entries = menu.getMenuEntries();
        MenuEntry row = null;
        String original = null, styled = null, replacement = null;
        if (color >= 0)
        {
            Point mouse = client.getMouseCanvasPosition();
            int i = hovered(menu.getMenuX(), menu.getMenuY(), menu.getMenuWidth(), menu.getMenuHeight(),
                entries.length, mouse.getX(), mouse.getY());
            if (i >= 0)
            {
                original = entries[i].getOption();
                if (original != null && !original.isEmpty() && original.indexOf('<') < 0)
                {
                    row = entries[i];
                    styled = Palette.tag(color) + original + "</col>";
                }
            }
        }

        // Keep the plugin's original target intact outside the actual draw call.
        java.util.List<MenuEntry> changed = null;
        drawing = true;
        try
        {
            if (orange >= 0 && orange != 0xff9040) for (MenuEntry entry : entries)
            {
                if (entry.getType() != MenuAction.RUNELITE || entry.getParam1() != InterfaceID.Orbs.XP_DROPS
                    || !XP_TARGET.equals(entry.getTarget())
                    || !("Import".equals(entry.getOption()) || "Export".equals(entry.getOption()))) continue;
                if (changed == null)
                {
                    changed = new java.util.ArrayList<>(2);
                    replacement = Palette.tag(orange) + XP_TARGET.substring(12);
                }
                changed.add(entry);
                entry.setTarget(replacement);
            }
            if (row == null && changed == null) return;
            if (row != null) row.setOption(styled);
            client.drawOriginalMenu(255);
            event.consume();
        }
        finally
        {
            drawing = false;
            if (row != null && styled.equals(row.getOption())) row.setOption(original);
            if (changed != null) for (MenuEntry entry : changed)
                if (replacement.equals(entry.getTarget())) entry.setTarget(XP_TARGET);
        }
    }
}
