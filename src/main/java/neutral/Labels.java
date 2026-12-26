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

    void update(Widget[] roots, Palette next)
    {
        if (palette != next)
        {
            restore();
            palette = next;
        }
        try
        {
            visit(roots, false);
            edits.entrySet().removeIf(entry -> {
                if (seen.containsKey(entry.getKey())) return false;
                entry.getValue().undo(entry.getKey());
                return true;
            });
        }
        finally
        {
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
            boolean line = id == InterfaceID.Bankmain.UNIVERSE_LINE4 && type == WidgetType.LINE;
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
        if (type == WidgetType.TEXT && (tooltipText || quest || music || Status.special(id, palette)))
        {
            // Re-evaluate values even if only the number changed this frame.
            int color = w.getTextColor();
            String raw = e != null && value != null && value.equals(e.output) ? e.input : value;
            int source = e != null && color == e.applied ? e.original : color;
            int target = tooltipText ? palette.tooltip(id).text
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
        if (id != InterfaceID.CombatInterface.LEVEL && !Palette.tagTitle(id, value) && Palette.combatText(value))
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
        edits.clear();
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
