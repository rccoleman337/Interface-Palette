package neutral;

import java.util.IdentityHashMap;
import java.util.Map;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;

final class Labels
{
    private final IdentityHashMap<Widget, Edit> edits = new IdentityHashMap<>();
    private final IdentityHashMap<Widget, Boolean> seen = new IdentityHashMap<>();
    private Palette palette;
    final Status status = new Status();

    private final CardTitles cards = new CardTitles();
    private final Milestones milestones = new Milestones();
    private net.runelite.api.Client client;

    void update(Widget[] roots, Palette next)
    {
        update(roots, next, null);
    }

    void update(Widget[] roots, Palette next, net.runelite.api.Client context)
    {
        client = context;
        if (palette != next)
        {
            restore();
            palette = next;
        }
        try
        {
            visit(roots, false);
            // Scripts 300 and 750 share this input with PMs and other prompts.
            if (client != null && palette.blue >= 0)
            {
                int mode = client.getVarcIntValue(net.runelite.api.gameval.VarClientID.MESLAYERMODE);
                if (mode == 11 || mode == 14)
                {
                    Widget input = client.getWidget(InterfaceID.Chatbox.MES_TEXT2);
                    if (input != null && !input.isHidden() && input.getType() == WidgetType.TEXT)
                    {
                        seen.put(input, Boolean.TRUE);
                        applyInk(input, input.getId());
                    }
                }
            }
            edits.entrySet().removeIf(entry -> {
                if (seen.containsKey(entry.getKey())) return false;
                entry.getValue().undo(entry.getKey());
                return true;
            });
        }
        finally
        {
            milestones.finish(client, seen);
            cards.clear();
            seen.clear();
        }
    }

    // Standard tooltips create sibling widgets under one component. Check the
    // original fill even after our own color has been applied on earlier frames.
    private int tooltipGroup(Widget[] group)
    {
        if (palette.other == Palette.Tooltip.NONE || group.length < 3) return -1;
        Widget fill = group[0], border = group[1], text = group[2];
        if (fill == null || fill.getType() != WidgetType.RECTANGLE || !fill.isFilled()
            || border == null || border.getType() != WidgetType.RECTANGLE || border.isFilled()
            || text == null || text.getType() != WidgetType.TEXT
            || fill.getId() != border.getId() || fill.getId() != text.getId()) return -1;
        Edit edit = edits.get(fill);
        int color = fill.getTextColor();
        if (edit != null && color == edit.applied) color = edit.original;
        return color == 0xffffa0 ? fill.getId() : -1;
    }

    private void visit(Widget[] group, boolean chatTree)
    {
        if (group == null) return;
        int tooltip = tooltipGroup(group);
        for (Widget w : group)
        {
            if (w == null || seen.put(w, Boolean.TRUE) != null) continue;
            int id = w.getId();
            boolean chat = id >>> 16 == InterfaceID.CHATBOX;
            if (chatTree && !chat || id >>> 16 == InterfaceID.PM_CHAT
                || chat && (id > InterfaceID.Chatbox.CHAT_TRADE_FILTER || id == InterfaceID.Chatbox.CONTROLS_BACKGROUND)
                || w.isSelfHidden())
            {
                release(w);
                continue;
            }
            int type = w.getType();
            if (type == WidgetType.GRAPHIC && client != null)
            {
                int color = Milestones.color(id, palette);
                if (color != Palette.OFF) milestones.apply(client, w, id, color);
            }
            boolean line = id == InterfaceID.Bankmain.UNIVERSE_LINE4 && type == WidgetType.LINE;
            if (type == WidgetType.RECTANGLE && (Progress.segmented(id) || id == InterfaceID.AreaTask.TASKBOX))
            {
                if (w.isFilled() && w.getOriginalHeight() == 5
                    && w.getOriginalWidth() > 0) applyInk(w, id);
                else release(w);
                continue;
            }
            boolean tip = type == WidgetType.RECTANGLE
                && palette.tooltip(id) != Palette.Tooltip.NONE
                && w.isFilled();
            if ((line || tip || type == WidgetType.TEXT) && palette.accepts(id))
                apply(w, id, type, id == tooltip);
            else release(w);
            if (!chat) visit(w.getChildren(), false);
            if (type == WidgetType.LAYER)
            {
                visit(w.getStaticChildren(), chat);
                if (!chat) visit(w.getNestedChildren(), false);
            }
        }
    }

    private void applyInk(Widget w, int id)
    {
        Edit e = edits.get(w);
        int type = w.getType();
        if (e != null && (e.type != type || e.id != id))
        {
            edits.remove(w);
            e = null;
        }
        int current = w.getTextColor();
        int source = e != null && e.applied == current ? e.original : current;
        int target = id == InterfaceID.Chatbox.MES_TEXT2
            ? (source == 0x80 ? palette.blue : Palette.OFF) : Progress.fill(id, source, palette);
        if (target == Palette.OFF || target == source)
        {
            release(w);
            return;
        }
        if (e == null) edits.put(w, e = new Edit(id, type));
        e.original = source;
        e.applied = target;
        if (target != current) w.setTextColor(target);
    }

    private void apply(Widget w, int id, int type, boolean standardTip)
    {
        Edit e = edits.get(w);
        if (e != null && (e.type != type || e.id != id))
        {
            edits.remove(w);
            e = null;
        }
        String value = type == WidgetType.TEXT ? w.getText() : null;
        // Only quest names have actions. Section headings share the list ID.
        boolean quest = palette.questStatus && (id == InterfaceID.Questlist.LIST
            || id == InterfaceID.Questlist.TEXT_CONTAINER) && w.getActions() != null;
        boolean tooltipText = palette.tooltip(id) != Palette.Tooltip.NONE && (standardTip
            || id == InterfaceID.Prayerbook.TOOLTIP || id == InterfaceID.Bankmain.TOOLTIP
            || id == InterfaceID.MagicSpellbook.TOOLTIP);
        boolean music = Status.musicName(id);
        boolean level = client != null && palette.combatActive >= 0 && id == InterfaceID.CaBosses.BOSSES_DESCRIPTION
            && value != null && (e != null && value.equals(e.output) ? e.input : value)
                .startsWith("<col=ff9933>Level:</col>");
        int levelColor = level ? cards.color(client, w, id, palette, edits) : Palette.OFF;
        if (level && levelColor < 0 && e != null && e.lastTarget >= 0)
        {
            release(w);
            e = null;
            value = w.getText();
        }
        if (type == WidgetType.TEXT && (levelColor >= 0 || tooltipText || quest || music || Status.special(id, palette)))
        {
            // Re-evaluate values even if only the number changed this frame.
            int color = w.getTextColor();
            String raw = e != null && value != null && value.equals(e.output) ? e.input : value;
            int source = e != null && color == e.applied ? e.original : color;
            int target = levelColor >= 0 ? levelColor : tooltipText ? palette.tooltip(id).text
                : quest ? status.questColor(palette, source)
                : music ? status.musicColor(id, palette, source)
                : status.color(id, raw, palette, source);
            if (target == Palette.OFF)
            {
                release(w);
                return;
            }
            if (e == null) edits.put(w, e = new Edit(id, type));
            e.original = source;
            e.applied = target;
            if (color != target) w.setTextColor(target);
            if (raw != null && !quest && !music && (e.output == null || !e.output.equals(value) || e.lastTarget != target))
            {
                String out = tooltipText ? Status.tooltipText(raw, target) : Status.replaceTags(raw, target);
                e.input = raw;
                e.output = out;
                e.lastTarget = target;
                if (!out.equals(value)) w.setText(out);
            }
            return;
        }
        // Our own combat tab is an ordinary label. Other levels retain threat colors.
        if (id != InterfaceID.CombatInterface.LEVEL && id != InterfaceID.CaBoss.CA_BOSS_STATS
            && id != InterfaceID.CaBosses.BOSSES_DESCRIPTION && !Palette.tagTitle(id, value) && Palette.combatText(value))
        {
            release(w);
            return;
        }
        int color = w.getTextColor();
        if (type == WidgetType.RECTANGLE)
        {
            // The spell summary uses a filled black layer and two unfilled borders.
            boolean spell = id == InterfaceID.MagicSpellbook.TOOLTIP;
            int source = e != null && color == e.applied ? e.original : color;
            if (source != (spell ? 0 : 0xffffa0))
            {
                if (e != null) e.applied = Palette.OFF;
                release(w);
                return;
            }
            int target = palette.tooltip(id).background;
            int opacity = palette.tooltip(id).transparency;
            int old = w.getOpacity();
            if (color == target && old == opacity) return;
            if (e == null) edits.put(w, e = new Edit(id, type));
            if (color != target)
            {
                e.original = source;
                e.applied = target;
                w.setTextColor(target);
            }
            if (old != opacity)
            {
                e.oldOpacity = old;
                e.newOpacity = opacity;
                w.setOpacity(opacity);
            }
            return;
        }
        if (type == WidgetType.TEXT && (Progress.segmented(id) || id == InterfaceID.CaTasks.TASKS_NAME
            || id == InterfaceID.CaBosses.BOSSES_NAME || id == InterfaceID.CaOverview.CA_TIER_NAME
            || Progress.collectionRow(id)))
        {
            int source = e != null && color == e.applied ? e.original : color;
            int target = Progress.text(id, value, source, palette);
            if (client != null && palette.combatActive >= 0
                && (id == InterfaceID.CaBosses.BOSSES_NAME || id == InterfaceID.CaOverview.CA_TIER_NAME))
            {
                int mapped = cards.color(client, w, id, palette, edits);
                if (mapped >= 0) target = mapped;
            }
            if (target == Palette.OFF) target = palette.label(id, source);
            if (target == Palette.OFF || target == source)
            {
                release(w);
                return;
            }
            if (e == null) edits.put(w, e = new Edit(id, type));
            e.original = source;
            e.applied = target;
            if (target != color) w.setTextColor(target);
            return;
        }
        if (e == null || color != e.applied)
        {
            if (e != null) e.applied = Palette.OFF;
            int to = type == WidgetType.LINE ? (Palette.orangeInk(color) ? palette.bankColor() : Palette.OFF)
                : palette.label(id, color);
            if (to != Palette.OFF && color != to)
            {
                if (e == null) edits.put(w, e = new Edit(id, type));
                e.original = color;
                e.applied = to;
                w.setTextColor(to);
            }
        }
        if (type == WidgetType.TEXT)
        {
            if (e == null || e.output == null || !e.output.equals(value))
            {
                if (e != null) e.input = e.output = null;
                String result = palette.inline(id, value);
                if (result != value)
                {
                    if (e == null) edits.put(w, e = new Edit(id, type));
                    e.input = value;
                    e.output = result;
                    w.setText(result);
                }
            }
        }
        if (e != null && e.applied == Palette.OFF && e.output == null && e.newOpacity == -1) edits.remove(w);
    }

    private void release(Widget w)
    {
        Edit e = edits.remove(w);
        if (e != null) e.undo(w);
    }

    void restore()
    {
        for (Map.Entry<Widget, Edit> entry : edits.entrySet()) entry.getValue().undo(entry.getKey());
        milestones.finish(client, null);
        edits.clear();
    }

    // Scripts 4800, 4806 and 4807 put titles and counters in separate parallel layers.
    // Join by card position, since filtered bosses without tasks have no counter.
    private static final class CardTitles
    {
        private final java.util.HashMap<Long, Integer> colors = new java.util.HashMap<>();
        private int layer = -1;

        void clear()
        {
            if (layer != -1) colors.clear();
            layer = -1;
        }

        private static long key(int x, int y)
        {
            return ((long)x << 32) | (y & 0xffffffffL);
        }

        int color(net.runelite.api.Client client, Widget title, int id, Palette p, IdentityHashMap<Widget, Edit> edits)
        {
            boolean level = id == InterfaceID.CaBosses.BOSSES_DESCRIPTION;
            boolean boss = level || id == InterfaceID.CaBosses.BOSSES_NAME;
            int progress = boss ? InterfaceID.CaBosses.BOSSES_PROGRESS : InterfaceID.CaOverview.CA_PROGRESS;
            if (layer != progress)
            {
                clear();
                layer = progress;
                Widget parent = client.getWidget(progress);
                Widget[] children = parent == null ? null : parent.getChildren();
                if (children != null) for (Widget w : children)
                {
                    if (w == null || w.getType() != WidgetType.TEXT || w.isSelfHidden()) continue;
                    int ink = w.getTextColor();
                    Edit e = edits.get(w);
                    if (e != null && ink == e.applied) ink = e.original;
                    int target = Progress.text(progress, w.getText(), ink, p);
                    if (target >= 0) colors.put(key(w.getOriginalX(), w.getOriginalY()), target);
                }
            }
            return colors.getOrDefault(key(title.getOriginalX() + (level ? 8 : boss ? 5 : 9),
                title.getOriginalY() + (level ? 21 : boss ? 44 : 38)), Palette.OFF);
        }
    }

    private static final class Edit
    {
        final int id, type;
        int oldOpacity, newOpacity = -1;
        int lastTarget = -1;
        int original, applied = Palette.OFF;
        String input, output;

        Edit(int id, int type)
        {
            this.id = id;
            this.type = type;
        }

        void undo(Widget w)
        {
            if (w.getType() != type || w.getId() != id) return;
            if (newOpacity != -1 && w.getOpacity() == newOpacity) w.setOpacity(oldOpacity);
            if (applied != Palette.OFF && w.getTextColor() == applied) w.setTextColor(original);
            if (output != null && output.equals(w.getText()) && !output.equals(input)) w.setText(input);
        }
    }
}
