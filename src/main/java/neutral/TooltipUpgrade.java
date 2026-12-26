package neutral;

import java.awt.Color;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.runelite.client.config.ConfigManager;

/** Seed the independent controls once from the shared 0.6.5 settings. */
final class TooltipUpgrade
{
    private static final String GROUP = "neutralLabels";
    private static final String DONE = "tooltipSplitV1";

    static void run(ConfigManager manager)
    {
        migrate(key -> manager.getConfiguration(GROUP, key),
            (key, value) -> manager.setConfiguration(GROUP, key, value));
    }

    static void migrate(Function<String, String> read, BiConsumer<String, String> write)
    {
        if ("true".equals(read.apply(DONE))) return;
        boolean background = Boolean.parseBoolean(read.apply("tipsEnabled"));
        boolean text = Boolean.parseBoolean(read.apply("tipTextEnabled"));
        String fill = read.apply("tips");
        String ink = read.apply("tipText");
        String opacity = read.apply("opacity");
        if (background || text || fill != null || ink != null || opacity != null)
        {
            for (String prefix : new String[]{"spellTip", "prayerTip", "otherTip"})
            {
                boolean spell = prefix.equals("spellTip");
                boolean textOnly = text && !background;
                int base = spell ? 0 : 0xffffa0;
                int rgb = textOnly ? base : number(fill, -1) & 0xffffff;
                int letters = text || (!background && ink != null) ? number(ink, 0) : Palette.contrast(rgb);
                int percent = textOnly ? (spell ? 84 : 100) : number(opacity, 100);
                put(read, write, prefix + "Background", new Color(rgb).getRGB(), Color.WHITE.getRGB());
                put(read, write, prefix + "Text", new Color(letters).getRGB(), Color.BLACK.getRGB());
                put(read, write, prefix + "Opacity", Math.max(0, Math.min(100, percent)), 100);
                put(read, write, prefix + "Enabled", background || text, false);
            }
        }
        write.accept(DONE, "true");
    }

    private static int number(String value, int fallback)
    {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static void put(Function<String, String> read, BiConsumer<String, String> write,
        String key, Object value, Object initial)
    {
        // RuneLite may populate configuration defaults before starting the plugin.
        String current = read.apply(key);
        if ((current == null || initial.toString().equals(current)) && !value.equals(initial))
            write.accept(key, value.toString());
    }
}
