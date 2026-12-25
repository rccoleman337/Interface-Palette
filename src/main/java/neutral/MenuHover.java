package neutral;

import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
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

    void paint(Client client, BeforeMenuRender event, int color)
    {
        if (drawing || event.isConsumed() || color < 0 || client.isMenuScrollable()) return;
        Menu menu = client.getMenu();
        Point mouse = client.getMouseCanvasPosition();
        MenuEntry[] entries = menu.getMenuEntries();
        int i = hovered(menu.getMenuX(), menu.getMenuY(), menu.getMenuWidth(), menu.getMenuHeight(),
            entries.length, mouse.getX(), mouse.getY());
        if (i < 0) return;
        MenuEntry entry = entries[i];
        String original = entry.getOption();
        if (original == null || original.isEmpty() || original.indexOf('<') >= 0) return;
        String styled = Palette.tag(color) + original + "</col>";
        drawing = true;
        try
        {
            entry.setOption(styled);
            client.drawOriginalMenu(255);
            event.consume();
        }
        finally
        {
            drawing = false;
            if (styled.equals(entry.getOption())) entry.setOption(original);
        }
    }
}
