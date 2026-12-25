package neutral;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.gameval.InterfaceID;

final class Palette
{
    static final int OFF = -1;
    static final int ORANGE = 0xff981f;
    private static final Pattern TAG = Pattern.compile("<col=((?:ff)?[0-9a-f]{1,6})>", Pattern.CASE_INSENSITIVE);
    final int orange, yellow, blue, cyan, green, red, tips;
    final int bank, opacity;
    final boolean questStatus;

    Palette(int orange, int yellow, int blue, int cyan, int tips, boolean questStatus)
    {
        this(orange, yellow, blue, cyan, OFF, OFF, tips, questStatus);
    }

    Palette(int orange, int yellow, int blue, int cyan, int green, int red, int tips, boolean questStatus)
    {
        this(orange, yellow, blue, cyan, green, red, tips, questStatus, OFF, 100);
    }

    Palette(int orange, int yellow, int blue, int cyan, int green, int red, int tips,
        boolean questStatus, int bank, int opacity)
    {
        this.orange = orange;
        this.yellow = yellow;
        this.blue = blue;
        this.cyan = cyan;
        this.green = green;
        this.red = red;
        this.tips = tips;
        this.questStatus = questStatus;
        this.bank = bank;
        // Widget opacity is stored as transparency, with 0 meaning fully opaque.
        this.opacity = Math.round((100 - Math.max(0, Math.min(100, opacity))) * 2.55f);
    }

    static Palette read(NeutralConfig c)
    {
        return new Palette(c.textEnabled() ? c.text().getRGB() & 0xffffff : OFF,
            c.yellowEnabled() ? c.yellow().getRGB() & 0xffffff : OFF,
            c.blueEnabled() ? c.blue().getRGB() & 0xffffff : OFF,
            c.cyanEnabled() ? c.cyan().getRGB() & 0xffffff : OFF,
            c.greenEnabled() ? c.green().getRGB() & 0xffffff : OFF,
            c.redEnabled() ? c.red().getRGB() & 0xffffff : OFF,
            c.tipsEnabled() ? c.tips().getRGB() & 0xffffff : OFF, c.questStatus(),
            c.bankEnabled() ? c.bank().getRGB() & 0xffffff : OFF, c.opacity());
    }

    boolean accepts(int id)
    {
        int group = id >>> 16;
        return group != InterfaceID.PM_CHAT && (group != InterfaceID.CHATBOX || tab(id));
    }

    static boolean tab(int id)
    {
        switch (id)
        {
            case InterfaceID.Chatbox.CHAT_ALL_TEXT1:
            case InterfaceID.Chatbox.CHAT_GAME_TEXT1:
            case InterfaceID.Chatbox.CHAT_GAME_FILTER:
            case InterfaceID.Chatbox.CHAT_PUBLIC_TEXT1:
            case InterfaceID.Chatbox.CHAT_PUBLIC_FILTER:
            case InterfaceID.Chatbox.CHAT_PRIVATE_TEXT1:
            case InterfaceID.Chatbox.CHAT_PRIVATE_FILTER:
            case InterfaceID.Chatbox.CHAT_FRIENDSCHAT_TEXT1:
            case InterfaceID.Chatbox.CHAT_FRIENDSCHAT_FILTER:
            case InterfaceID.Chatbox.CHAT_CLAN_TEXT1:
            case InterfaceID.Chatbox.CHAT_CLAN_FILTER:
            case InterfaceID.Chatbox.CHAT_TRADE_TEXT:
            case InterfaceID.Chatbox.CHAT_TRADE_FILTER:
                return true;
            default: return false;
        }
    }

    int bankColor()
    {
        return bank == OFF ? orange : bank;
    }

    boolean inactive()
    {
        return bank == OFF && orange == OFF && yellow == OFF && blue == OFF && cyan == OFF
            && green == OFF && red == OFF && tips == OFF;
    }

    static boolean journal(int group)
    {
        return group == InterfaceID.QUESTLIST || group == InterfaceID.AREA_TASK
            || group == InterfaceID.QUESTJOURNAL || group == InterfaceID.JOURNALSCROLL
            || group == InterfaceID.QUESTJOURNAL_OVERVIEW || group == InterfaceID.QUESTSCROLL
            || group == InterfaceID.QUESTDISPLAY;
    }

    private static final Pattern LEVEL = Pattern.compile("\\b(?:combat\\s+)?(?:level|lvl)\\s*[-:]\\s*(?:<[^>]+>)*[0-9]", Pattern.CASE_INSENSITIVE);

    static boolean combatText(String value)
    {
        return value != null && (value.indexOf('-') >= 0 || value.indexOf(':') >= 0)
            && LEVEL.matcher(value).find();
    }

    int label(int id, int color)
    {
        int group = id >>> 16;
        if (!accepts(id)) return OFF;
        if (journal(group) && (color >>> 24) == 255) color &= 0xffffff;
        if (questStatus && (id == InterfaceID.Questlist.LIST || id == InterfaceID.Questlist.TEXT_CONTAINER
            || (group == InterfaceID.AREA_TASK && id != InterfaceID.AreaTask.HEADER)))
        {
            if (color != ORANGE && color != 0xff9933 && color != 0xff9800) return OFF;
        }
        switch (color)
        {
            case ORANGE:
            case 0xff9933:
            case 0xff9800:
            case 0xffb83f:
            case 0xff9040:
                return group == InterfaceID.BANKMAIN ? bankColor() : orange;
            case 0xaf6a1a: return id >>> 16 == InterfaceID.MAGIC_SPELLBOOK ? orange : OFF;
            case 0xffff00:
                return group == InterfaceID.STATS || tab(id) || journal(group) ? yellow : OFF;
            case 0xff0000: return red;
            case 0x00ff00: return green;
            case 0x7f0000:
            case 0x8b0000:
            case 0x800000:
            case 0x990000:
            case 0xc00000: return journal(id >>> 16) ? red : OFF;
            case 0x008000:
            case 0x006600:
            case 0x0dc10d: return journal(id >>> 16) || id >>> 16 == InterfaceID.ACCOUNT_SUMMARY_SIDEPANEL ? green : OFF;
            case 0x00007f:
            case 0x00008b:
            case 0x000099:
            case 0x000080:
            case 0x3f3fff: return journal(id >>> 16) ? blue : OFF;
            case 0x0000ff: return blue;
            case 0x00ffff: return cyan;
            default: return OFF;
        }
    }

    static String tag(int color)
    {
        return "<col=" + Integer.toHexString(color | 0x1000000).substring(1) + ">";
    }

    // Bank Tags gives the name its own red span in the bank title.
    static boolean tagTitle(int id, String text)
    {
        return id == InterfaceID.Bankmain.TITLE && text != null && text.startsWith("Tag tab ");
    }

    String inline(int id, String text)
    {
        if (text == null || text.indexOf('<') < 0) return text;
        Matcher m = TAG.matcher(text);
        StringBuilder out = null;
        while (m.find())
        {
            int source = Integer.parseUnsignedInt(m.group(1), 16);
            int replacement = tagTitle(id, text) && m.start() == "Tag tab ".length()
                ? (bankColor() == OFF ? ORANGE : bankColor()) : label(id, source);
            if (replacement == OFF || replacement == source) continue;
            if (out == null) out = new StringBuilder(text.length());
            m.appendReplacement(out, tag(replacement));
        }
        return out == null ? text : m.appendTail(out).toString();
    }
}
