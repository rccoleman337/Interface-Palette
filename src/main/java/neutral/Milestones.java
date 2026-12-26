package neutral;

import java.util.IdentityHashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/** Only swap the tiled fill. The track shares its widget ID, so a widget-wide override is unsafe. */
final class Milestones
{
    static final int FILL = 3391;
    private final IdentityHashMap<Widget, Tint> active = new IdentityHashMap<>();
    private final Tint combat = new Tint(0x49500000);
    private final Tint collection = new Tint(0x4c000000);
    private SpritePixels original;

    private static final class Tint
    {
        final int first;
        int id, color = -1;
        SpritePixels sprite;
        Tint(int first) { this.first = first; }

        void clear(Map<Integer, SpritePixels> overrides)
        {
            if (sprite != null) overrides.remove(id, sprite);
            sprite = null;
            color = -1;
        }
    }

    static int color(int id, Palette p)
    {
        switch (id)
        {
            case InterfaceID.CaOverview.PROGRESS_BAR:
            case InterfaceID.CaBoss.PROGRESS_BAR:
            case InterfaceID.CaRewards.PROGRESS_BAR:
            case InterfaceID.CaTasks.PROGRESS_BAR: return p.combatActive;
            case InterfaceID.CollectionOverview.PROGRESS_BAR: return p.collectionActive;
            default: return Palette.OFF;
        }
    }

    // Preserve the native brightness curve. The brightest row takes the chosen RGB.
    // Zero is transparent in SpritePixels. Give near-black selections a small specular highlight.
    static int[] shade(int[] pixels, int color)
    {
        int peak = 0;
        for (int rgb : pixels) peak = Math.max(peak, brightness(rgb));
        int[] result = new int[pixels.length];
        if (peak == 0) return result;
        for (int i = 0; i < pixels.length; ++i)
        {
            if (pixels[i] == 0) continue;
            int light = brightness(pixels[i]);
            int shine = Math.max(0, 32 - brightness(color)) * light * light / (peak * peak);
            int rgb = 0;
            for (int shift = 0; shift <= 16; shift += 8)
                rgb |= ((((color >> shift) & 255) * light + peak / 2) / peak + shine) << shift;
            result[i] = Math.max(1, rgb);
        }
        return result;
    }

    private static int brightness(int rgb)
    {
        return Math.max((rgb >> 16) & 255, Math.max((rgb >> 8) & 255, rgb & 255));
    }

    void apply(Client client, Widget w, int id, int color)
    {
        Tint old = active.get(w);
        int current = w.getSpriteId();
        if (old != null && current != old.id) active.remove(w);
        if (current != FILL && (old == null || current != old.id)) return;
        if (!w.getSpriteTiling() || w.getOriginalHeight() != 27 || client.getWidgetSpriteOverrides().containsKey(id))
        {
            restore(w);
            return;
        }
        Tint tint = id == InterfaceID.CollectionOverview.PROGRESS_BAR ? collection : combat;
        Map<Integer, SpritePixels> map = client.getSpriteOverrides();
        if (tint.sprite == null || tint.color != color || map.get(tint.id) != tint.sprite)
        {
            if (original == null)
            {
                SpritePixels[] sprites = client.getSprites(client.getIndexSprites(), FILL, 0);
                if (sprites == null || sprites.length == 0 || sprites[0] == null
                    || sprites[0].getWidth() != 1 || sprites[0].getHeight() != 27) return;
                original = sprites[0];
            }
            // Include RGB in the private key so a cached sprite can never show the previous color.
            int key = tint.first + color;
            if (map.containsKey(key)) { restore(w); return; }
            tint.clear(map);
            tint.sprite = client.createSpritePixels(shade(original.getPixels(), color), 1, 27);
            tint.id = key;
            tint.color = color;
            map.put(key, tint.sprite);
        }
        if (current != tint.id) w.setSpriteId(tint.id);
        active.put(w, tint);
    }

    private void restore(Widget w)
    {
        Tint tint = active.remove(w);
        if (tint != null && w.getSpriteId() == tint.id) w.setSpriteId(FILL);
    }

    void finish(Client client, IdentityHashMap<Widget, Boolean> seen)
    {
        if (active.isEmpty() && combat.sprite == null && collection.sprite == null) return;
        active.entrySet().removeIf(entry -> {
            Widget w = entry.getKey();
            if (seen != null && seen.containsKey(w) && !w.isSelfHidden()
                && w.getSpriteId() == entry.getValue().id) return false;
            if (w.getSpriteId() == entry.getValue().id) w.setSpriteId(FILL);
            return true;
        });
        if (!active.containsValue(combat)) combat.clear(client.getSpriteOverrides());
        if (!active.containsValue(collection)) collection.clear(client.getSpriteOverrides());
    }
}
