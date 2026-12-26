package neutral;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/** Apply scoped changes to this frame's queued RuneLite tooltips. */
final class HoverHeadings extends Overlay
{
    private final TooltipManager tips;
    private final Supplier<Palette> palette;
    private static final String LEVEL = "<col=ff981f>Next combat level:";
    private static final String XP = "<col=ff9040>XP drops</col>";

    HoverHeadings(TooltipManager tips, Supplier<Palette> palette)
    {
        this.tips = tips;
        this.palette = palette;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
        setPriority(PRIORITY_HIGHEST);
    }

    static String recolor(String text, int color)
    {
        if (text == null || color == Palette.OFF) return text;
        if (text.startsWith(LEVEL) && (text.startsWith("</br></col>", LEVEL.length())
            || text.startsWith("</col>", LEVEL.length())))
            return Palette.tag(color) + text.substring(12);
        if (text.length() == 5 + XP.length() && text.endsWith(XP) && (text.startsWith("Hide ") || text.startsWith("Show ")))
            return text.substring(0, 5) + Palette.tag(color) + "XP drops</col>";
        return text;
    }

    // Match RuneLite Item Stats rows. Leave user-defined inks and neutral values alone.
    private static final Pattern STATS = Pattern.compile(
        "(?i)<col=(33ee33|9cee33|eeee33|ee3333)>(?=[+0-9(./-])|<col=ff9040>(?=(?:Attack|Defence) Bonus</br>)");
    private static final Pattern ROW = Pattern.compile(
        "(?:Attack|Strength|Defence|Ranged|Magic|Hitpoints|Prayer|Energy|Agility|Herblore|Fishing|"
        + "Cooking|Woodcutting|Mining|Smithing|Farming|Crafting|Thieving|Fletching|Firemaking|"
        + "Runecraft|Hunter|Slayer|Construction|Sailing|Run Energy|Stab|Slash|Crush|Range|Weight|"
        + "Speed|Melee Str|Range Str|Magic Dmg)(?:</br>|: )");

    static String style(String text, Palette p)
    {
        if (text == null || !text.contains("<col=")) return text;
        String result = recolor(text, p.orange);
        if (result != text) return result;
        if (!text.contains("</br>")) return Menus.bankOption(text, p.bankColor());
        if (!ROW.matcher(text).find()) return text;
        Matcher m = STATS.matcher(text);
        StringBuilder out = null;
        while (m.find())
        {
            int rgb = m.group(1) == null ? 0xff9040 : Integer.parseInt(m.group(1), 16);
            int ink = rgb == 0xff9040 ? p.orange : rgb == 0xee3333 ? p.red : rgb == 0xeeee33 ? p.yellow : p.green;
            if (ink < 0 || ink == rgb) continue;
            if (out == null) out = new StringBuilder();
            m.appendReplacement(out, Palette.tag(ink));
        }
        return out == null ? text : m.appendTail(out).toString();
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        Palette p = palette.get();
        if (p == null || (p.orange < 0 && p.bank < 0 && p.red < 0 && p.green < 0 && p.yellow < 0)) return null;
        for (Tooltip tip : tips.getTooltips())
        {
            String original = tip.getText();
            String replacement = style(original, p);
            if (replacement != original) tip.setText(replacement);
        }
        return null;
    }
}
