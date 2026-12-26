package neutral;

import static neutral.LabelTests.check;
import static neutral.LabelTests.component;
import neutral.LabelTests.Fake;
import net.runelite.api.MenuAction;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

final class ProgressTests
{
    private static Fake bar(int id, int ink)
    {
        Fake f = component(id, ink, "");
        f.type = WidgetType.RECTANGLE;
        f.filled = true;
        f.opacity = 37;
        return f;
    }

    private static void verify(Fake f, Palette p, int ink, String text)
    {
        Labels labels = new Labels();
        int original = f.color;
        String raw = f.text;
        Widget[] roots = {f.widget};
        labels.update(roots, p);
        check(f.color == ink && f.text.equals(text), "Unexpected progress color " + f.widget.getId() + " " + f.text);
        int writes = f.writes;
        labels.update(roots, p);
        check(f.writes == writes, "Stable widget rewritten");
        labels.restore();
        check(f.color == original && raw.equals(f.text), "Restore native progress");
    }

    static void run()
    {
        MilestoneTests.run();
        Palette defaults = Palette.read(new NeutralConfig(){});
        check(defaults.collectionNew == -1 && defaults.combatNew == -1, "Opt-in");
        Palette p = Palette.read(new NeutralConfig(){
            public boolean collection(){return true;}
            public boolean combat(){return true;}

            public boolean greenEnabled(){return true;}
            public boolean redEnabled(){return true;}
            public boolean otherTipEnabled(){return true;}
            public boolean diaries(){return true;}
        });
        check(p.collectionDone == 0xdc10d && p.combatNew == 0x9f9f9f && p.diaryActive == 0xffff00,
            "Settings read");
        p.collectionNew = 0x111111; p.collectionActive = 0x222222; p.collectionDone = 0x333333;
        p.combatNew = 0x444444; p.combatActive = 0x555555; p.combatDone = 0x666666;
        p.diaryActive = 0x777777; p.diaryDone = 0x888888;
        int log = InterfaceID.CollectionOverview.SUBSECTION_PROGRESS;
        int diary = InterfaceID.AreaTask.TASKBOX;
        int header = InterfaceID.Collection.HEADER_TEXT;
        for (int id : new int[]{log, InterfaceID.CaOverview.CA_PROGRESS, InterfaceID.CaBosses.BOSSES_PROGRESS})
        {
            for (int i = 0; i <= 9; i++)
            {
                int source = i == 0 ? 0x9e9e9e : i == 9 ? 0xdc10d : 0xffff00;
                int desired = id == log ? (i == 0 ? p.collectionNew : i == 9 ? p.collectionDone : p.collectionActive)
                    : (i == 0 ? p.combatNew : i == 9 ? p.combatDone : p.combatActive);
                verify(component(id, source, i+"/9"), p, desired, i+"/9");
                Fake fill = bar(id, source);
                verify(fill, p, i == 0 ? source : desired, "");
                check(fill.opacity == 37 && fill.width == 12 && fill.height == 5, "Keep shape");
                fill.width = 0;
                verify(fill, p, source, "");
            }
            for (int ink : new int[]{0, 0xffffff, 0xffffa0, 0x333333})
                verify(bar(id, ink), p, ink, "");
            Fake border = bar(id, 0xffff00);
            border.filled = false;
            verify(border,p,0xffff00,"");
            border.filled = true;
            border.height = 7;
            verify(border,p,0xffff00,"");
        }
        for (int width = 1; width <= 35; width++)
        {
            int ink = (212 - 4 * width / 35) << 16 | (46 + 130 * width / 35) << 8;
            Fake fill = bar(diary,ink);
            fill.width = width;
            verify(fill,p,p.diaryActive,"");
            verify(fill,defaults,ink,"");
        }
        verify(bar(diary,0x37b514),p,p.diaryDone,"");
        verify(bar(diary,0),p,0,"");
        for (int id : new int[]{InterfaceID.CaOverview.PROGRESS_BAR, InterfaceID.CaBoss.PROGRESS_BAR,
            InterfaceID.CaTasks.PROGRESS_BAR, InterfaceID.CaRewards.PROGRESS_BAR, InterfaceID.CollectionOverview.PROGRESS_BAR})
        {
            Fake image = component(id,0xffff00,"");
            image.type = WidgetType.GRAPHIC;
            verify(image,p,0xffff00,"");
            verify(bar(id,0xdc10d),p,0xdc10d,"");
        }
        String[] tags = {"ff0000","ffff00","0dc10d"};
        int[] colors = {p.collectionNew,p.collectionActive,p.collectionDone};
        for (int i=0; i<3; i++)
        {
            String tail = i*4 + "/8</col>";
            String raw = "Obtained: <col=" + tags[i] + ">" + tail;
            verify(component(header,Palette.ORANGE,raw),p,p.orange,"Obtained: "+Palette.tag(colors[i])+tail);
        }
        for (int id : new int[]{InterfaceID.Collection.BOSS_TEXT,InterfaceID.Collection.RAID_TEXT,
            InterfaceID.Collection.CLUE_TEXT, InterfaceID.Collection.MINIGAME_TEXT,InterfaceID.Collection.OTHER_TEXT})
            verify(component(id,0xdc10d,"Finished"),p,p.collectionDone,"Finished");
        verify(component(InterfaceID.Collection.SEARCH_RESULTS,0x868686,"Hats"),p,0x868686,"Hats");
        verify(component(InterfaceID.CaTasks.TASKS_NAME,0x9f9f9f,"Task"),p,p.combatNew,"Task");
        verify(component(InterfaceID.CaTasks.TASKS_NAME,0xdc10d,"Task"),p,p.combatDone,"Task");
        verify(component(InterfaceID.CaBosses.BOSSES_NAME,0xdc10d,"Boss"),p,p.combatDone,"Boss");
        String level = "Combat Level: <col=ffffff>350</col>";
        verify(component(InterfaceID.CaBoss.CA_BOSS_STATS,Palette.ORANGE,level),p,p.orange,level);
        verify(component(InterfaceID.Collection.HEADER_TEXT,Palette.ORANGE,level),p,Palette.ORANGE,level);
        for (int tab : new int[]{4,5,6,7,8})
            verify(component((621<<16)|tab,0xffa82f,"Tab"),p,p.orange,"Tab");
        verify(component(InterfaceID.CaBoss.OVERVIEW_TAB,0xffa82f,"Overview"),p,p.orange,"Overview");
        check(p.label(0,0xffa82f)==-1,"Alternate orange scoped");
        check(p.inline(InterfaceID.ClansGuestSidepanel.SEARCH,"<col=0dc10d>Find</col>")
            .equals(Palette.tag(p.green)+"Find</col>"),"Find");
        String xp = "<col=ff9040>XP drops</col>";
        check(Menus.recolor(MenuAction.CC_OP,InterfaceID.Orbs.XP_DROPS,xp,p)
            .equals(Palette.tag(p.orange)+"XP drops</col>"),"XP menu");
        TooltipManager tips = new TooltipManager();
        Tooltip combat = new Tooltip("<col=ff981f>Next combat level:</br></col>2 Magic");
        Tooltip other = new Tooltip("<col=ff981f>Other</col>");
        tips.add(combat); tips.add(other);
        new HoverHeadings(tips, () -> new Palette(0x123456,-1,-1,-1,-1,true)).render(null);
        check(combat.getText().equals("<col=123456>Next combat level:</br></col>2 Magic")
            && other.getText().equals("<col=ff981f>Other</col>"),"Target only the heading");
        for (String action : new String[]{"Show ","Hide "})
            check(HoverHeadings.recolor(action+xp,0x123456).equals(action+"<col=123456>XP drops</col>"),"XP tooltip");

        Palette social = new Palette(0x112233,0x222222,-1,-1,0x333333,0x444444,-1,true);
        social.sameWorld=0x123456;
        social.otherWorld=0x654321;
        for (int id : new int[]{InterfaceID.ChatchannelCurrent.LIST,InterfaceID.ClansSidepanel.PLAYERLIST,
            InterfaceID.ClansGuestSidepanel.PLAYERLIST})
        {
            verify(component(id,0xffff64,"W302"),social,social.otherWorld,"W302");
            verify(component(id,0x0dc10d,"W301"),social,social.sameWorld,"W301");
            verify(component(id,0xffffff,"W301"),social,0xffffff,"W301");
        }
        verify(component(InterfaceID.ClansSidepanel.HEADER,0xe6981f,"Clan"),social,social.orange,"Clan");
        verify(component(InterfaceID.ChatchannelCurrent.JOINLEAVE,0xff981f,"<col=0dc10d>Join</col>"),
            social,social.orange,"<col=333333>Join</col>");
        for (int group : new int[]{InterfaceID.IGNORE,InterfaceID.FRIENDS,InterfaceID.CHATCHANNEL_CURRENT})
            check(Menus.recolor(MenuAction.CC_OP,group<<16,"<col=ff9040>Name</col>",social)
                .equals("<col=112233>Name</col>"),"Social hover");
        String brew = "<col=33ee33>+16 Hitpoints</br><col=ee3333>-10 Attack</br><col=eeee33>0 Defence</br>";
        check(HoverHeadings.style(brew,social).equals("<col=333333>+16 Hitpoints</br><col=444444>-10 Attack</br>"
            + "<col=222222>0 Defence</br>"),"Brew stats");
        String gear = "<col=ff9040>Attack Bonus</br></col>Stab: <col=33ee33>+5</col></br>";
        check(HoverHeadings.style(gear,social).equals("<col=112233>Attack Bonus</br></col>Stab: <col=333333>+5</col></br>"),"Equipment");
        String custom = "<col=aabbcc>+16 Hitpoints</br>";
        check(HoverHeadings.style(custom,social)==custom,"Custom stats preserved");
        Labels engine = new Labels();
        Fake progress = bar(log,0xffff00);
        Widget[] roots = {progress.widget};
        engine.update(roots,p);
        progress.color = 0xdc10d;
        engine.update(roots,p);
        check(progress.color == p.collectionDone,"Live completion");
        progress.hidden = true;
        engine.update(roots,p);
        check(progress.color == 0xdc10d,"Hide restores latest native state");
        progress.hidden = false;
        engine.update(roots,p);
        progress.color = 0x112233;
        engine.restore();
        check(progress.color == 0x112233,"Leave later third-party changes alone");
    }
}
