package neutral;

import net.runelite.api.gameval.InterfaceID;

/** Only map the specific widgets that convey progress. Never infer progress from a user color. */
final class Progress
{
    private Progress() {}

    static boolean segmented(int id)
    {
        return id == InterfaceID.CollectionOverview.SUBSECTION_PROGRESS
            || id == InterfaceID.CaBosses.BOSSES_PROGRESS || id == InterfaceID.CaOverview.CA_PROGRESS;
    }

    static boolean collectionRow(int id)
    {
        switch (id)
        {
            case InterfaceID.Collection.BOSS_TEXT:
            case InterfaceID.Collection.RAID_TEXT:
            case InterfaceID.Collection.CLUE_TEXT:
            case InterfaceID.Collection.MINIGAME_TEXT:
            case InterfaceID.Collection.OTHER_TEXT:
                return true;
            default: return false;
        }
    }

    // A header may contain more than one colored span. Never change a kill count here.
    static int obtained(String text, int start, int ink, Palette p)
    {
        if (!text.startsWith("Obtained:")) return Palette.OFF;
        int end = text.indexOf("</col>", start);
        if (end < 0 || !fraction(text, start, end)) return Palette.OFF;
        switch (ink)
        {
            case 0xff0000: return p.collectionNew;
            case 0xffff00: return p.collectionActive;
            case 0x0dc10d: return p.collectionDone;
            default: return Palette.OFF;
        }
    }

    private static boolean fraction(String text, int start, int end)
    {
        int slash = -1;
        for (int i = start; i < end; i++)
        {
            char ch = text.charAt(i);
            if (ch == '/' && slash < 0) slash = i;
            else if (ch < '0' || ch > '9') return false;
        }
        return slash > start && slash < end - 1;
    }

    static int text(int id, String value, int ink, Palette p)
    {
        if (ink == 0x0dc10d && collectionRow(id)) return p.collectionDone;
        if (id == InterfaceID.CaTasks.TASKS_NAME)
        {
            if (ink == 0x9f9f9f) return p.combatNew;
            if (ink == 0x0dc10d) return p.combatDone;
        }
        if (id == InterfaceID.CaBosses.BOSSES_NAME && ink == 0x0dc10d) return p.combatDone;
        if (!segmented(id) || value == null || !fraction(value, 0, value.length())) return Palette.OFF;
        boolean log = id == InterfaceID.CollectionOverview.SUBSECTION_PROGRESS;
        switch (ink)
        {
            case 0x9e9e9e: return log ? p.collectionNew : p.combatNew;
            case 0xffff00: return log ? p.collectionActive : p.combatActive;
            case 0x0dc10d: return log ? p.collectionDone : p.combatDone;
            default: return Palette.OFF;
        }
    }

    // CS2 2199 interpolates red to amber per tier. Completion is a separate flag.
    // CS2 4807 and 7817 draw four fills using the counter ink. Skip tracks and outlines.
    static int fill(int id, int ink, Palette p)
    {
        if (id == InterfaceID.AreaTask.TASKBOX)
        {
            if (ink == 0x37b514) return p.diaryDone;
            if ((ink & 255) == 0 && (ink >>> 16) >= 208 && (ink >>> 16) <= 212
                && (ink & 0xff00) >= 0x2e00 && (ink & 0xff00) <= 0xb000) return p.diaryActive;
        }
        else if (segmented(id))
        {
            boolean log = id == InterfaceID.CollectionOverview.SUBSECTION_PROGRESS;
            if (ink == 0xffff00) return log ? p.collectionActive : p.combatActive;
            if (ink == 0x0dc10d) return log ? p.collectionDone : p.combatDone;
        }
        return Palette.OFF;
    }
}
