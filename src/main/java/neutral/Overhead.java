package neutral;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import net.runelite.api.Player;

/** Client-thread state, limited to the current utterance per speaking player. */
final class Overhead
{
    private static final Pattern MARKUP = Pattern.compile("<(?!lt>|gt>)/?[a-zA-Z][^<>]*>");
    private static final Pattern EFFECT = Pattern.compile(
        "^\\s*(?:yellow|red|green|cyan|purple|white|flash[1-3]|glow[1-3]|rainbow|pattern[a-z0-9]{1,8}|wave[12]?|shake|scroll|slide):",
        Pattern.CASE_INSENSITIVE);
    private final Map<Player, Speech> active = new IdentityHashMap<>();
    private boolean paused;
    private long resumeAt;
    private long lastChange = Long.MIN_VALUE;
    private long protectUntil = -1;
    private long frame;

    private static final class Speech
    {
        final String original;
        String applied;
        int remaining;
        long seen;
        boolean skip;
        Speech(String original) { this.original = original; }
    }

    boolean isPaused() { return paused; }

    static boolean styled(String text)
    {
        // RuneScape represents literal angle brackets as <lt> and <gt>.
        // Leave complete formatting tags intact. A raw "<3" is ordinary speech.
        return EFFECT.matcher(text).find() || (text.indexOf('<') >= 0 && MARKUP.matcher(text).find());
    }

    void advance(int tick)
    {
        if (paused && tick >= resumeAt)
        {
            paused = false;
            lastChange = Long.MIN_VALUE;
        }
    }

    void input(String value, int tick)
    {
        protectUntil = value != null && styled(value) ? (long) tick + 10 : -1;
    }

    // Capture plain speech before other subscribers can wrap it. Never write in this event.
    void observe(Player p, String text, boolean self, int tick)
    {
        if (paused || text == null || text.isEmpty() || styled(text)) return;
        Speech old = active.get(p);
        if (old != null && old.original.equals(text))
        {
            if (self && tick <= protectUntil) old.skip = true;
            return;
        }
        Speech speech = new Speech(text);
        speech.skip = self && tick <= protectUntil;
        speech.seen = frame;
        active.put(p, speech);
    }

    void visit(Player p, boolean self, int tick, int rgb)
    {
        if (paused || p == null) return;
        String text = p.getOverheadText();
        int cycles = p.getOverheadCycle();
        if (text == null || text.isEmpty() || cycles <= 0)
        {
            active.remove(p);
            return;
        }
        Speech s = active.get(p);
        if (s != null && cycles > s.remaining && s.remaining > 0 && !text.equals(s.applied))
        {
            active.remove(p);
            s = null;
        }
        if (s == null || (!text.equals(s.applied) && !text.equals(s.original) && !styled(text)))
        {
            observe(p, text, self, tick);
            s = active.get(p);
        }
        if (s == null) return;
        s.seen = frame;
        s.remaining = cycles;
        if (s.skip || text.equals(s.applied)) return;
        if (s.applied != null || !text.equals(s.original))
        {
            // A formatter acting first is ordinary cooperation. Count only
            // replacements of a color we actually wrote, once per utterance.
            s.skip = true;
            if (s.applied == null) return;
            if (text.equals(s.original) || (text.contains("<col=")
                && text.replaceAll("(?i)</?col(?:=[0-9a-f]{1,8})?>", "").equals(s.original)))
            {
                if (lastChange >= 0 && tick >= lastChange && tick - lastChange <= 50)
                {
                    paused = true;
                    resumeAt = (long) tick + 3;
                    // Retain skipped identities so automatic recovery never
                    // retries the contested utterance. Let prior colors expire.
                }
                lastChange = tick;
            }
            return;
        }
        // BeforeRender already sees earlier formatting. Apply now, before the first draw.
        s.applied = String.format(java.util.Locale.ROOT, "<col=%06x>", rgb & 0xffffff) + escapeAngles(text) + "</col>";
        p.setOverheadText(s.applied);
    }

    private static String escapeAngles(String text)
    {
        if (text.indexOf('<') < 0 && text.indexOf('>') < 0) return text;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++)
        {
            if (text.startsWith("<lt>", i) || text.startsWith("<gt>", i))
            {
                out.append(text, i, i + 4);
                i += 3;
            }
            else if (text.charAt(i) == '<') out.append("<lt>");
            else if (text.charAt(i) == '>') out.append("<gt>");
            else out.append(text.charAt(i));
        }
        return out.toString();
    }

    void finish()
    {
        if (paused) return;
        if (!active.isEmpty()) active.values().removeIf(s -> s.seen != frame);
        frame++;
    }

    private void restore()
    {
        for (Map.Entry<Player, Speech> e : active.entrySet())
        {
            Speech s = e.getValue();
            Player p = e.getKey();
            if (!s.skip && s.applied != null && s.applied.equals(p.getOverheadText())
                && p.getOverheadCycle() > 0 && p.getOverheadCycle() <= s.remaining)
                p.setOverheadText(s.original);
        }
        active.clear();
    }

    void reset()
    {
        restore();
        lastChange = Long.MIN_VALUE;
        protectUntil = -1;
        paused = false;
    }
}
