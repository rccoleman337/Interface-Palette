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

    private void visit(Widget[] group, boolean chatTree)
    {
        if (group == null) return;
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
            boolean tip = palette.tips != Palette.OFF && type == WidgetType.RECTANGLE && w.isFilled();
            if ((line || tip || type == WidgetType.TEXT) && palette.accepts(id))
                apply(w, id, type);
            else release(w);
            if (!chat) visit(w.getChildren(), false);
            if (type == WidgetType.LAYER)
            {
                visit(w.getStaticChildren(), chat);
                if (!chat) visit(w.getNestedChildren(), false);
            }
        }
    }

    private void apply(Widget w, int id, int type)
    {
        Edit e = edits.get(w);
        if (e != null && (e.type != type || e.id != id))
        {
            edits.remove(w);
            e = null;
        }
        String value = type == WidgetType.TEXT ? w.getText() : null;
        // Quest entries can be ANY user-selected RGB, including bank orange.
        // The game assigns actions to entries, leaving section headers plain.
        if (palette.questStatus && (id == InterfaceID.Questlist.LIST || id == InterfaceID.Questlist.TEXT_CONTAINER)
            && w.getActions() != null)
        {
            release(w);
            return;
        }
        if (type == WidgetType.TEXT && Status.special(id, palette))
        {
            // Re-evaluate values even if only the number changed this frame.
            int color = w.getTextColor();
            String raw = e != null && value != null && value.equals(e.output) ? e.input : value;
            int source = e != null && color == e.applied ? e.original : color;
            int target = status.color(id, raw, palette, source);
            if (target == Palette.OFF)
            {
                release(w);
                return;
            }
            if (e == null) edits.put(w, e = new Edit(id, type));
            e.original = source;
            e.applied = target;
            if (color != target) w.setTextColor(target);
            if (e.output == null || !e.output.equals(value) || e.lastTarget != target)
            {
                String out = Status.replaceTags(raw, target);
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
        if (e == null || color != e.applied)
        {
            if (e != null) e.applied = Palette.OFF;
            int to = type == WidgetType.RECTANGLE ? (color == 0xffffa0 ? palette.tips : Palette.OFF)
                : type == WidgetType.LINE ? (Palette.orangeInk(color) ? palette.bankColor() : Palette.OFF)
                : palette.label(id, color);
            if (to != Palette.OFF && color != to)
            {
                if (e == null) edits.put(w, e = new Edit(id, type));
                e.original = color;
                e.applied = to;
                w.setTextColor(to);
            }
        }
        if (type == WidgetType.RECTANGLE)
        {
            boolean matched = color == 0xffffa0 || e != null && e.applied == color;
            if (!matched)
            {
                release(w);
                return;
            }
            int old = w.getOpacity();
            if (old != palette.opacity)
            {
                if (e == null) edits.put(w, e = new Edit(id, type));
                e.oldOpacity = old;
                e.newOpacity = palette.opacity;
                w.setOpacity(palette.opacity);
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
