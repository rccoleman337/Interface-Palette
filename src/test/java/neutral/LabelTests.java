package neutral;

import java.lang.reflect.Proxy;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;

public final class LabelTests
{
    private static final int WHITE = 0xffffff, OLD = 0xff981f;
    private static int checks;

    private static void check(boolean ok, String context)
    {
        if (!ok) throw new AssertionError(context);
        checks++;
    }

    private static final class Fake
    {
        int color = OLD, type = WidgetType.TEXT, writes;
        boolean hidden, filled; int opacity;
        int child;
        Widget[] dynamic, fixed, nested;
        String[] actions;
        String text = "";
        final Widget widget;

        Fake(int group)
        {
            widget = (Widget) Proxy.newProxyInstance(Widget.class.getClassLoader(),
                new Class<?>[]{Widget.class}, (proxy, method, args) -> {
                    switch (method.getName())
                    {
                        case "getId": return (group << 16) | child;
                        case "getOpacity": return opacity;
                        case "setOpacity": opacity = (Integer)args[0]; return proxy;
                        case "isFilled": return filled;
                        case "isSelfHidden": return hidden;
                        case "getType": return type;
                        case "getChildren": return dynamic;
                        case "getStaticChildren": return fixed;
                        case "getNestedChildren": return nested;
                        case "getTextColor": return color;
                        case "getActions": return actions;
                        case "getText": return text;
                        case "setText": writes++; text = (String) args[0]; return proxy;
                        case "setTextColor": writes++; color = (Integer) args[0]; return proxy;
                        default: throw new AssertionError("Unexpected operation " + method);
                    }
                });
        }
    }

    public static void main(String[] args)
    {
        OverheadTests.run();
        Labels engine = new Labels();
        Palette white = new Palette(WHITE,-1,-1,-1,-1,false);
        Palette bankScope = new Palette(OLD,-1,-1,-1,-1,-1,-1,true,WHITE,100);
        Palette original = new Palette(-1,-1,-1,-1,-1,false);
        Fake root = new Fake(164), bank = new Fake(12), friends = new Fake(429);
        Fake quest = new Fake(399), chat = new Fake(162), sprite = new Fake(12);
        Fake account = new Fake(109), community = new Fake(109), combat = new Fake(593);
        Fake controls = new Fake(116), settings = new Fake(134), warning = new Fake(134);
        root.type = WidgetType.LAYER;
        sprite.type = WidgetType.GRAPHIC;
        bank.text = "The Bank of Gielinor (582M)";
        community.text = "Polls: <col=ff0000>Inactive</col>";
        quest.color = 0xffff00;
        warning.color = 0xff0000;
        settings.color = WHITE;
        settings.text = "Less <col=FF981F>info</col>";
        root.nested = new Widget[]{bank.widget, friends.widget, quest.widget, combat.widget};
        root.fixed = new Widget[]{chat.widget, sprite.widget, warning.widget, account.widget};
        root.dynamic = new Widget[]{null, root.widget, controls.widget, settings.widget, community.widget};
        Widget[] roots = {root.widget};
        for (int i = 0; i < 100; i++) engine.update(roots, white);
        for (Fake f : new Fake[]{bank, friends, combat, controls, account, community, settings})
            check(f.writes == 1 && f.color == WHITE, "One change per stable label");
        for (Fake f : new Fake[]{chat, sprite, warning, quest, root})
            check(f.writes == 0, "Protected content");
        check(community.text.equals("Polls: <col=ff0000>Inactive</col>"), "Red status");
        check(settings.text.equals("Less <col=ffffff>info</col>"), "Mixed label");
        bank.text = "Showing items: <col=ff0000>*</col> (580M)";
        bank.color = OLD;
        engine.update(roots, white);
        check(bank.color == WHITE && bank.text.endsWith("(580M)"), "Live search");
        engine.update(roots, new Palette(-1,-1,-1,-1,-1,-1,-1,true,0xdbc4ff,100));
        check(settings.text.equals("Less <col=FF981F>info</col>"), "Original markup");
        check(bank.color == 0xdbc4ff, "Palette change");
        engine.update(roots, bankScope);
        check(bank.color == WHITE && friends.color == OLD && combat.color == OLD, "Bank override");
        engine.update(roots, white);
        friends.hidden = true;
        combat.color = 0xff0000;
        settings.text = "New value";
        engine.update(roots, white);
        check(friends.color == OLD, "Hidden");
        check(combat.color == 0xff0000, "External update");
        root.hidden = true;
        engine.update(roots, white);
        check(bank.color == OLD && settings.text.equals("New value"), "Hidden parent and stale text");
        root.hidden = false;
        engine.update(roots, white);
        root.nested = null;
        engine.update(roots, white);
        check(bank.color == OLD && bank.text.endsWith("(580M)"), "Bank closed");
        engine.update(null, white);
        check(account.color == OLD, "Logout");
        engine.update(roots, white);
        engine.restore();
        check(community.color == OLD && controls.color == OLD, "Disabled");
        engine.update(roots, original);
        check(account.color == OLD, "Original palette");
        Fake list = new Fake(134);
        list.type = WidgetType.LAYER;
        list.dynamic = new Widget[1000];
        Fake[] rows = new Fake[1000];
        for (int i = 0; i < rows.length; i++)
        {
            rows[i] = new Fake(134);
            rows[i].text = "Setting " + i;
            list.dynamic[i] = rows[i].widget;
        }
        Widget[] page = {list.widget};
        for (int i = 0; i < 100; i++) engine.update(page, white);
        for (Fake row : rows)
            if (row.writes != 1 || row.color != WHITE) throw new AssertionError("Unstable row");
        check(true, "1000 settings, 100 passes");
        engine.restore();
        for (Fake row : rows)
            if (row.writes != 2 || row.color != OLD) throw new AssertionError("Stale row");
        check(true, "Restore all settings");
        additionalTests();
        statusTests();
        MenuTests.run();
        sweep();
        releaseTests();
        bankTransitions();
        try { javax.swing.SwingUtilities.invokeAndWait(LabelTests::panelTests); }
        catch (Exception e) { throw new AssertionError(e); }
        System.out.println(checks + " checks passed");
    }

    private static void additionalTests()
    {
        Labels engine = new Labels();
        Palette all = new Palette(WHITE, 0xaabbcc, 0x7700aa, 0x551188, WHITE, false);
        Fake line = new Fake(12), other = new Fake(12);
        line.type = other.type = WidgetType.LINE;
        line.child = 6;
        other.child = 27;
        Widget[] roots = {line.widget, other.widget};
        engine.update(roots, all);
        check(line.color == WHITE && other.color == OLD, "Only the bank divider");
        engine.restore();
        check(line.color == OLD, "Restore divider");

        int[][] examples = {
            {259, 1, 0xff9933}, {712, 2, 0xff9933}, {84, 50, 0xff9800},
            {465, 27, 0xffb83f}, {218, 210, 0xaf6a1a}, {465, 26, 0xff981f}
        };
        for (int[] sample : examples)
        {
            Fake f = new Fake(sample[0]);
            f.child = sample[1];
            f.color = sample[2];
            engine.update(new Widget[]{f.widget}, all);
            check(f.color == WHITE, "Panel " + sample[0]);
            engine.restore();
            check(f.color == sample[2], "Exact original shade");
        }
        Fake skills = new Fake(320), quest = new Fake(399), diary = new Fake(259), warning = new Fake(134);
        skills.color = quest.color = warning.color = 0xffff00;
        quest.child = 7;
        diary.child = 2;
        quest.text = "<col=ff981f>Quest</col>";
        engine.update(new Widget[]{skills.widget, quest.widget, diary.widget, warning.widget}, all);
        check(skills.color == 0xaabbcc && warning.writes == 0, "Scope of yellow");
        check(quest.color == 0xaabbcc && quest.text.equals("<col=ffffff>Quest</col>"), "Quest base and embedded colors");
        check(diary.color == WHITE, "Achievement list entries");
        Fake tip = new Fake(541), border = new Fake(541), unrelated = new Fake(42);
        tip.type = border.type = unrelated.type = WidgetType.RECTANGLE;
        tip.filled = unrelated.filled = true;
        border.color = tip.color = 0xffffa0;
        unrelated.color = 0xffff00;
        engine.update(new Widget[]{tip.widget, border.widget, unrelated.widget}, all);
        check(tip.color == WHITE && border.writes == 0 && unrelated.writes == 0, "Tooltip fill only");
        engine.restore();
        check(tip.color == 0xffffa0, "Restore fill");
        Fake cross = new Fake(320);
        cross.text = "<col=ff981f>A</col> <col=ffff00>B</col> <col=ff0000>C</col>";
        Palette swap = new Palette(0xffff00, OLD, -1, -1, -1, false);
        for (int i=0; i<20; i++) engine.update(new Widget[]{cross.widget}, swap);
        check(cross.color == 0xffff00 && cross.writes == 2, "No cascading replacements");
        check(cross.text.equals("<col=ffff00>A</col> <col=ff981f>B</col> <col=ff0000>C</col>"), "Single pass tags");
        cross.color = 0xff0000;
        engine.restore();
        check(cross.color == 0xff0000, "Keep external change");
        String player = "<col=ffffff>Player<col=ff981f> (level-100)";
        String npc = "<col=ffff00>Guard<col=ff981f> (level-21)";
        check(Menus.recolor(MenuAction.PLAYER_FIRST_OPTION,0,player,all).equals(player), "Player preserved");
        check(Menus.recolor(MenuAction.NPC_FIRST_OPTION,0,npc,all).equals("<col=aabbcc>Guard<col=ff981f> (level-21)"), "NPC name only");
        check(Menus.recolor(MenuAction.EXAMINE_OBJECT,0,"<col=ffff>Door",all).equals("<col=551188>Door"), "Short cyan tag");
        check(Menus.recolor(MenuAction.CC_OP,0,"<col=0000FF>Options",all).equals("<col=7700aa>Options"), "Blue");
        check(Menus.recolor(MenuAction.CC_OP,0,"<col=00ff00>Spell",all).equals("<col=00ff00>Spell"), "Green");
        Palette bank = new Palette(-1,-1,-1,-1,-1,-1,WHITE,true,WHITE,100);
        Fake box = new Fake(12);
        box.child = 111;
        box.filled = true;
        box.type = WidgetType.RECTANGLE;
        box.color = 0xffffa0;
        engine.update(new Widget[]{box.widget, tip.widget}, bank);
        check(box.color == WHITE && tip.color == WHITE, "Bank override leaves global tooltips active");
        engine.update(new Widget[]{box.widget, tip.widget}, new Palette(-1,-1,-1,-1,-1,false));
        check(box.color == 0xffffa0, "Disable tooltip color");
        String item = "<col=ff9040>Hammer";
        check(Menus.recolor(MenuAction.CC_OP,149<<16,item,bank).equals(item), "Backpack excluded");
        check(Menus.recolor(MenuAction.CC_OP,InterfaceID.Bankmain.ITEMS,item,bank).equals("<col=ffffff>Hammer"), "Bank item override");
        check(Menus.recolor(MenuAction.EXAMINE_OBJECT,12<<16,"<col=ffff>Door",bank).equals("<col=ffff>Door"), "No world objects in bank mode");
        String[] value = {item};
        int[] identifier = {1};
        MenuEntry entry = (MenuEntry) Proxy.newProxyInstance(MenuEntry.class.getClassLoader(),
            new Class<?>[]{MenuEntry.class}, (proxy, method, args) -> {
                switch (method.getName())
                {
                    case "getType": return MenuAction.CC_OP;
                    case "getTarget": return value[0];
                    case "getIdentifier": return identifier[0];
                    case "getParam1": return 149<<16;
                    case "setTarget": value[0] = (String)args[0]; return proxy;
                    default: throw new AssertionError(method);
                }
            });
        Menus menu = new Menus();
        MenuEntry[] entries = {entry};
        menu.update(entries, all);
        check(value[0].equals("<col=ffffff>Hammer"), "Item hover");
        menu.update(entries, all);
        menu.restore(entries);
        check(value[0].equals(item), "Menu restoration");
        menu.update(entries, all);
        value[0] = "Updated";
        menu.restore(entries);
        check(value[0].equals("Updated"), "Leave another plugin's edit alone");
        value[0] = item;
        menu.update(entries,all);
        identifier[0]++;
        menu.restore(entries);
        check(value[0].equals("<col=ffffff>Hammer"), "Reused entry with a different identifier");
    }

    private static void sweep()
    {
        NeutralConfig defaults = new NeutralConfig() {};
        Palette base = Palette.read(defaults);
        check(base.orange == WHITE && base.green == -1 && base.red == -1 && base.yellow == -1
            && base.tips == -1 && base.cyan == -1 && base.blue == -1 && base.questStatus && base.bank == -1, "Opt-in defaults");
        Palette all = new Palette(WHITE,0xaaaaaa,0x999999,0x888888,0x777777,0x666666,WHITE,false);
        Labels engine = new Labels();
        Fake header = new Fake(399), quest = new Fake(399), diary = new Fake(741), title = new Fake(741);
        header.child = quest.child = 7;
        header.text = "First Steps";
        quest.text = "Sheep Shearer";
        quest.color = 0xff0000;
        diary.text = "<col=ffff00>Easy</col><br>Task (<col=800000>5 Thieving</col>)";
        diary.color = 0;
        title.color = 0x800000;
        Widget[] page = {header.widget,quest.widget,diary.widget,title.widget};
        engine.update(page,base);
        check(header.color == WHITE && quest.color == 0xff0000, "Default headings and red status");
        check(diary.writes == 0 && title.writes == 0, "Diary other colors opt-in");
        engine.update(page,all);
        check(quest.color == 0x666666 && title.color == 0x666666, "Bright and dark reds");
        check(diary.color == 0 && diary.text.equals("<col=aaaaaa>Easy</col><br>Task (<col=666666>5 Thieving</col>)"),"Diary requirements");
        quest.color = 0xff00;
        engine.update(page,all);
        check(quest.color == 0x777777,"Live quest completion");
        engine.restore();
        check(quest.color == 0xff00 && title.color == 0x800000 && diary.text.contains("800000"),"Restore latest status");
        check(all.label(119<<16,0x3f3fff)==all.blue && all.label(119<<16,0xffff)==all.cyan,"Journal blue and cyan");
        check(all.label(741<<16,0x8000)==all.green && all.label(12<<16,0x8000)==-1,"Journal green");
        check(all.label(12<<16,0x800000)==-1,"Dark red scope");
        check(all.inline(119<<16,"<col=ff00>A</col><col=FF0000>B</col>").equals("<col=777777>A</col><col=666666>B</col>"),"Short green and red tags");
        check(Menus.recolor(MenuAction.WIDGET_TARGET,0,"<col=00ff00>Cast",all).equals("<col=777777>Cast"),"Spell target");
        check(Menus.recolor(MenuAction.CC_OP,0,"<col=ff0000>Remove",all).equals("<col=666666>Remove"),"Opt-in red target");
        for (String code : new String[]{"ff0000","ff3000","ff981f","ffff00","c0ff00","00ff00","ff00"})
        {
            String suffix = "<col="+code+"> (level-48)";
            String player = "<col=ff0000>Player"+suffix;
            String npc = "<col=ffff00>Guard"+suffix;
            for (MenuAction action : MenuAction.values())
            {
                if (action.name().contains("PLAYER") && !player.equals(Menus.recolor(action,0,player,all)))
                    throw new AssertionError("Player " + action);
                if ((action.name().startsWith("NPC_") || action == MenuAction.EXAMINE_NPC)
                    && !("<col=aaaaaa>Guard"+suffix).equals(Menus.recolor(action,0,npc,all)))
                    throw new AssertionError("NPC " + action);
            }
            check(true,"Combat suffix preserved "+code);
        }
        String shared = "<col=ffff00>Guard (level-21)";
        check(Menus.recolor(MenuAction.NPC_FIRST_OPTION,0,shared,all).equals(shared),"Single shared tag");
        Fake combat = new Fake(134);
        combat.text = "Opponent <col=ff0000>(level-126)</col>";
        engine.update(new Widget[]{combat.widget},all);
        check(combat.writes==0,"Combat text widget");
        Fake bank = new Fake(12);
        engine.update(new Widget[]{bank.widget},all);
        engine.update(new Widget[]{bank.widget},new Palette(-1,-1,-1,-1,-1,false));
        check(bank.color==OLD,"All toggles disabled");
        Fake chat = new Fake(162);
        chat.type = WidgetType.LAYER;
        chat.dynamic = new Widget[]{quest.widget};
        engine.update(new Widget[]{chat.widget},all);
        check(quest.color==0xff00,"Chat descendants");
    }

    private static void statusTests()
    {
        Labels engine = new Labels();
        engine.status.hp = 99;
        engine.status.prayer = 88;
        engine.status.world = 420;
        Palette p = Palette.read(new NeutralConfig() {
            public boolean redEnabled(){ return true; }
            public boolean greenEnabled(){ return true; }
            public boolean blueEnabled(){ return true; }
            public java.awt.Color blue(){ return java.awt.Color.GREEN; }
            public boolean orbs(){ return true; }
            public boolean friends(){ return true; }
            public boolean diaries(){ return true; }
            public java.awt.Color diaryActive(){ return new java.awt.Color(0xabaabb); }
        });
        int[] ids = {InterfaceID.Orbs.HEALTH_TEXT, InterfaceID.Orbs.PRAYER_TEXT,
            InterfaceID.Orbs.RUNENERGY_TEXT, InterfaceID.Orbs.SPECENERGY_TEXT,
            InterfaceID.OrbsNomap.HEALTH_TEXT, InterfaceID.OrbsOsm.PRAYER_TEXT, InterfaceID.OrbsOsmNomap.SPECENERGY_TEXT};
        int[] max = {99,88,100,100,99,88,100};
        for (int i=0;i<ids.length;i++)
        {
            Fake orb = new Fake(ids[i] >>> 16);
            orb.child = ids[i]&65535;
            Widget[] page = {orb.widget};
            orb.text = Integer.toString(max[i]);
            orb.color = 0xff00;
            engine.update(page,p);
            check(orb.color == WHITE,"Full " + i);
            orb.text = Integer.toString(max[i]+1);
            engine.update(page,p);
            check(orb.color == WHITE,"Boosted " + i);
            orb.text = Integer.toString(max[i]-1);
            orb.color = 0x06fa00;
            engine.update(page,p);
            check(orb.color == 0x06fa00,"Native below full " + i);
            orb.text = "0";
            orb.color = 0xff0000;
            engine.update(page,p);
            check(orb.color == 0xff0000,"Native zero " + i);
            orb.text = Integer.toString(max[i]);
            orb.color = 0xff00;
            engine.update(page,p);
            engine.restore();
            check(orb.color == 0xff00,"Restored " + i);
        }
        Fake friend = new Fake(InterfaceID.FRIENDS);
        friend.child = InterfaceID.Friends.LIST & 65535;
        friend.color = 0xcccccc;
        Fake area = new Fake(InterfaceID.AREA_TASK);
        area.child = 2;
        area.text = "Ardougne";
        area.color = 0xffff00;
        Fake quest = new Fake(InterfaceID.QUESTLIST);
        quest.child = 7;
        quest.color = 0xff0000;
        Fake page = new Fake(InterfaceID.QUESTJOURNAL_OVERVIEW);
        page.text = "<col=000090>north of</col> <col=900000>Captain</col> <col=ff00>green</col>";
        page.color = 0;
        Widget[] rows = {friend.widget,area.widget,quest.widget,page.widget};
        friend.text = "Offline";
        engine.update(rows,p);
        check(friend.color==0xff0000 && area.color==0xabaabb && quest.color==0xff0000,"Status priority");
        friend.text = "World 302";
        area.text = "28/42";
        quest.color = 0xffff00;
        engine.update(rows,p);
        check(friend.color==0xffff00 && area.color==0xabaabb && quest.color==0xffff00,"Counters and transitions");
        friend.text = "World 420";
        quest.color = 0xff00;
        engine.update(rows,p);
        check(friend.color==0xff00 && quest.color==0xff00,"Current world and complete");
        check(page.color == 0 && page.text.equals("<col=00ff00>north of</col> <col=ffffff>Captain</col> <col=ffffff>green</col>"),"Non-cascading dark journal inks");
        quest.actions = new String[]{"Read journal:"};
        for (int nativeColor : new int[]{OLD,0x0dc10d,0x9f9f9f,0xffffff,0})
        {
            quest.color = nativeColor;
            engine.update(rows,p);
            check(quest.color == nativeColor, "Native quest picker");
        }
        p.diaryNew = 0x123456;
        p.diaryDone = 0xabcdef;
        for (String name : new String[]{"Ardougne","0/42","42 / 42"})
        {
            area.text = name;
            for (int stage : new int[]{0xff0000,0xffff00,0x0dc10d,0x9f9f9f})
            {
                area.color = stage;
                engine.update(rows,p);
                check(area.color == (stage == 0xff0000 ? p.diaryNew : stage == 0xffff00 ? p.diaryActive
                    : stage == 0x0dc10d ? p.diaryDone : stage), "Diary stage "+stage);
            }
        }
        friend.text = "Someone";
        engine.update(rows,p);
        check(friend.color == 0xcccccc,"Friend names protected");
        engine.restore();
        check(page.color == 0 && page.text.contains("000090"),"Restore journal");
        Palette defaults = Palette.read(new NeutralConfig() {});
        check(defaults.full == -1 && defaults.diaryNew == -1 && defaults.offline == -1,"Status defaults");
        check(p.label(InterfaceID.Chatbox.LINE0, 0) == -1 && p.label(InterfaceID.PM_CHAT<<16,WHITE) == -1,"Black white chat guards");
        check(p.label(InterfaceID.Orbs.HEALTH_TEXT,0xff0000)==-1,"No general orb replacement");
    }

    private static void panelTests()
    {
        java.util.Map<String,Object> writes = new java.util.HashMap<>();
        PalettePanel panel = new PalettePanel(new NeutralConfig(){}, writes::put, null, () -> {});
        int compact = panel.getPreferredSize().height;
        PalettePanel expanded = new PalettePanel(new NeutralConfig() {
            public boolean friends(){return true;}
            public boolean orbs(){return true;}
            public boolean diaries(){return true;}
        }, writes::put, null, () -> {});
        check(expanded.getPreferredSize().height > compact + 150, "Hidden controls reclaim space");
        expanded.close();
        panel.setSize(208,480);
        panel.doLayout();
        String[] keys = {"text","yellow","cyan","blue","green","red","hover","overhead","tips","bank"};
        int i = 0;
        for (java.awt.Component child : panel.getComponents())
        {
            if (child instanceof javax.swing.JCheckBox)
            {
                ((javax.swing.JCheckBox)child).doClick(0);
                continue;
            }
            if (!(child instanceof javax.swing.JPanel)) continue;
            javax.swing.JPanel row = (javax.swing.JPanel)child;
            if (row.getComponentCount() != 3)
            {
                if (row.getComponent(1) instanceof net.runelite.client.ui.components.ColorJButton)
                    check(!row.isVisible(), "Inactive child hidden");
                continue;
            }
            row.doLayout();
            javax.swing.JCheckBox toggle = (javax.swing.JCheckBox)row.getComponent(0);
            javax.swing.JLabel label = (javax.swing.JLabel)row.getComponent(1);
            javax.swing.JButton color = (javax.swing.JButton)row.getComponent(2);
            check(toggle.isSelected()==(i==0) && color.getText().equals(i == 6 ? "#B69BD9" : "#FFFFFF")
                && label.getLabelFor()==toggle && label.getWidth()>0 && !color.getBounds().intersects(toggle.getBounds()), "Palette row "+i);
            if ("overhead".equals(keys[i]))
            {
                check(toggle.isEnabled() && color.isEnabled() && !toggle.getToolTipText().contains("retry"),
                    "Overhead controls stay accessible");
            }
            toggle.doClick(0);
            check(Boolean.valueOf(i!=0).equals(writes.get(keys[i]+"Enabled")), "Toggle "+keys[i]);
            i++;
        }
        check(i==10 && Boolean.TRUE.equals(writes.get("diaries")) && Boolean.FALSE.equals(writes.get("sidebar")) && writes.size()==15,"Independent switches");
        int count = panel.getComponentCount();
        javax.swing.JButton first = (javax.swing.JButton)panel.getComponent(0);
        first.doClick(0);
        javax.swing.JButton second = (javax.swing.JButton)panel.getComponent(1);
        check(first.getText().contains("Interface Elements") && second.getText().contains("Status Indicators"), "Status section");
        second.doClick(0);
        javax.swing.JButton third = (javax.swing.JButton)panel.getComponent(2);
        check(third.getText().contains("Options"), "Options section");
        third.doClick(0);
        check(panel.getComponentCount()==6 && ((javax.swing.JButton)panel.getComponent(5)).getText().equals("Reset to Defaults"), "Reset always visible");
        first.doClick(0);
        second.doClick(0);
        third.doClick(0);
        check(panel.getComponentCount()==count && panel.getComponent(1) instanceof javax.swing.JPanel, "Reopen in original order");
        panel.refresh();
        panel.close();
        check(PalettePanel.icon().getWidth()==16,"Toolbar icon");
    }

    private static void bankTransitions()
    {
        class Settings implements NeutralConfig
        {
            int flags, rgb = 0x123456;
            public boolean textEnabled() { return (flags & 1) != 0; }
            public boolean bankEnabled() { return (flags & 2) != 0; }
            public java.awt.Color text() { return new java.awt.Color(0xff00aa); }
            public java.awt.Color bank() { return new java.awt.Color(rgb); }
        }
        for (int start = 0; start < 4; start++)
        for (int end = 0; end < 4; end++)
        {
            Settings config = new Settings();
            Labels labels = new Labels();
            Fake title = new Fake(InterfaceID.BANKMAIN), side = new Fake(InterfaceID.BANKSIDE);
            Fake divider = new Fake(InterfaceID.BANKMAIN), backpack = new Fake(149);
            title.child = InterfaceID.Bankmain.TITLE & 65535;
            divider.child = InterfaceID.Bankmain.UNIVERSE_LINE4 & 65535;
            divider.type = WidgetType.LINE;
            Widget[] roots = {title.widget, divider.widget, side.widget, backpack.widget};
            title.text = "Tag tab <col=ff0000>raids</col>";
            for (int stage = 0; stage < 4; stage++)
            {
                config.flags = stage == 0 ? start : end;
                if (stage == 2) config.rgb = 0x00ff00;
                Palette p = Palette.read(config);
                int orange = config.textEnabled() ? 0xff00aa : OLD;
                int bank = config.bankEnabled() ? config.rgb : orange;
                int span = config.flags == 0 ? 0xff0000 : bank;
                if (stage == 3)
                {
                    title.text = "Tag tab <col=ff0000>raids</col>";
                    title.color = divider.color = OLD;
                }
                for (int i = 0; i < 2; i++)
                    if (p.inactive()) labels.restore(); else labels.update(roots,p);
                check(title.color == bank && divider.color == bank && title.text.equals("Tag tab " +
                    Palette.tag(span) + "raids</col>"), "Bank title and divider");
                check(side.color == bank && backpack.color == orange, "Bank side and inventory scope");
                for (int id : new int[]{InterfaceID.Bankmain.ITEMS,InterfaceID.BANKSIDE << 16})
                for (int ink : new int[]{OLD,0xff9040,0xffb83f,0xff9800,0xff9933})
                {
                    String item = Palette.tag(ink) + "Blade";
                    String expected = config.flags == 0 ? item : Palette.tag(bank) + "Blade";
                    check(Menus.recolor(MenuAction.CC_OP,id,item,p).equals(expected),"Bank menu orange variants");
                }
            }
            labels.restore();
            check(title.color == OLD && side.color == OLD && divider.color == OLD &&
                title.text.equals("Tag tab <col=ff0000>raids</col>"), "Restore bank on shutdown");
        }
    }

    private static void releaseTests()
    {
        Labels engine = new Labels();
        Palette palette = new Palette(WHITE,WHITE,WHITE,WHITE,WHITE,WHITE,WHITE,true,0xc0ffee,50);
        Fake title = new Fake(InterfaceID.BANKMAIN);
        title.child = InterfaceID.Bankmain.TITLE & 65535;
        Widget[] roots = { title.widget };
        String original = "Tag tab <col=ff0000>contracts</col>";
        title.text = original;
        engine.update(roots, palette);
        check(title.color == 0xc0ffee && title.text.equals("Tag tab <col=c0ffee>contracts</col>"), "Bank override wins over Red");
        int writes = title.writes;
        engine.update(roots, palette);
        check(title.writes == writes, "No repeat writes");
        title.text = original;
        engine.update(roots, palette);
        check(title.text.contains("c0ffee"), "Bank Tags redrew title");
        Palette defaults = Palette.read(new NeutralConfig(){});
        engine.update(roots, defaults);
        check(title.color == WHITE && title.text.equals("Tag tab <col=ffffff>contracts</col>"), "Reset while tab open");
        title.text = original.replace("contracts","level-99");
        engine.update(roots, defaults);
        check(title.text.equals("Tag tab <col=ffffff>level-99</col>"), "Tag names are not combat levels");
        engine.restore();
        check(title.color == OLD && title.text.equals(original.replace("contracts","level-99")), "Restore latest tab");
        title.text = original;
        engine.update(roots, new Palette(-1,-1,-1,-1,-1,-1,-1,true,0x123456,100));
        check(title.color==0x123456 && title.text.contains("123456"), "Bank override alone");
        Palette off = new Palette(-1,-1,-1,-1,-1,false);
        Palette redOnly = new Palette(-1,-1,-1,-1,-1,0x112233,-1,false);
        Palette orangeRed = new Palette(0xff0000,-1,-1,-1,-1,false);
        Palette blackBank = new Palette(-1,-1,-1,-1,-1,-1,-1,false,0,27);
        for (Palette choice : new Palette[]{blackBank,off,redOnly,orangeRed,blackBank,off,defaults,off})
        {
            engine.update(roots,choice);
            int expected = choice == blackBank ? 0 : choice == orangeRed ? 0xff0000 : choice == defaults ? WHITE : OLD;
            check(title.color == expected && title.text.equals("Tag tab " + Palette.tag(choice.bankColor() < 0 ? 0xff0000 : expected) + "contracts</col>"), "Whole title follows heading through toggles");
        }
        title.text = original.replace("contracts","raids");
        engine.update(roots,off);
        check(title.text.equals("Tag tab <col=ff0000>raids</col>"),"Switch tabs with all settings off");
        engine.update(new Widget[]{null},off);
        check(title.text.equals(original.replace("contracts","raids")), "Restore closed bank");
        Fake self = new Fake(InterfaceID.COMBAT_INTERFACE);
        self.child = InterfaceID.CombatInterface.LEVEL & 65535;
        self.text = "Combat Lvl: 3.4";
        Fake other = new Fake(InterfaceID.COMBAT_INTERFACE);
        other.text = "Guard (level-21)";
        Widget[] combatRows = { self.widget,other.widget };
        engine.update(combatRows,orangeRed);
        check(self.color==0xff0000 && other.writes==0,"Only local combat level");
        self.text = "Combat Lvl: <col=ff981f>122.525</col>";
        engine.update(combatRows,defaults);
        check(self.color==WHITE && self.text.contains("ffffff") && other.writes==0,"Decimal combat level and inline color");
        engine.restore();
        check(self.color==OLD && self.text.contains("ff981f"), "Restore local combat label");
        title.text = "Search <col=ff0000>contracts</col>";
        engine.update(roots, defaults);
        check(title.text.equals("Search <col=ff0000>contracts</col>"), "Search retained");
        check(defaults.inline(InterfaceID.Bankmain.OCCUPIEDSLOTS,original)==original, "Scoped to bank title");
        engine.restore();
        check(title.text.startsWith("Search "), "Never restore an outdated tab");
        Fake chat = new Fake(162), controls = new Fake(162), log = new Fake(162);
        chat.type = controls.type = log.type = WidgetType.LAYER;
        controls.child=1;
        log.child=57;
        Fake filter=new Fake(162), input=new Fake(162), line=new Fake(162), pm=new Fake(163);
        filter.child=14; filter.color=0xff00;
        input.child=58; line.child=60;
        line.text="<col=ff0000>Private message</col>";
        controls.fixed=new Widget[]{filter.widget};
        log.dynamic=new Widget[]{line.widget,input.widget};
        chat.fixed=new Widget[]{controls.widget,log.widget,line.widget,input.widget};
        engine.update(new Widget[]{chat.widget,pm.widget},palette);
        check(filter.color==WHITE,"Public filter");
        check(palette.label(InterfaceID.Chatbox.CHAT_PRIVATE_FILTER,0xff0000)==WHITE
            && palette.label(InterfaceID.Chatbox.CHAT_CLAN_FILTER,0xffff00)==WHITE,"Red and yellow chat filters");
        check(palette.label(InterfaceID.Chatbox.INPUT,OLD)==-1 && palette.label(InterfaceID.Chatbox.LINE0,0xff00)==-1,"Message allowlist");
        check(line.writes+input.writes+pm.writes==0,"No chat message, input or PM edits");
        check(Menus.recolor(MenuAction.CC_OP,InterfaceID.Chatbox.LINE0,"<col=ff0000>A",palette).equals("<col=ff0000>A"),"Chat menu guard");
        engine.restore();
        check(filter.color==0xff00,"Filter restored");
        for(int child:new int[]{6,9,10,13,14,17,18,21,22,25,26,29,30})
            check(palette.label((162<<16)|child,0xffff00)==WHITE,"Chat tab "+child);
        Fake tip=new Fake(541);
        tip.type=WidgetType.RECTANGLE; tip.filled=true; tip.color=0xffffa0; tip.opacity=12;
        engine.update(new Widget[]{tip.widget},palette);
        check(tip.opacity==128 && tip.color==WHITE,"Half opacity");
        engine.restore();
        check(tip.opacity==12 && tip.color==0xffffa0,"Restore transparency");
        check(palette.label(InterfaceID.Bankmain.TITLE,OLD)==0xc0ffee && palette.label(134<<16,OLD)==WHITE,"Separate bank color");
        check(palette.label(InterfaceID.Questlist.LIST,0xff0000)==-1 && palette.label(InterfaceID.Questlist.LIST,OLD)==WHITE,"Vanilla quest states");
        check(palette.inline(InterfaceID.QuestjournalOverview.CONTENT_INNER,
            "<col=0x800000>Captain Harlan</col> <col=00000080>north of</col>").equals(
            "<col=ffffff>Captain Harlan</col> <col=ffffff>north of</col>"), "Extended ink tags");
        check(palette.label(InterfaceID.QuestjournalOverview.TITLE,0xff800000)==WHITE,"Signed red");
        check(palette.inline(InterfaceID.QuestjournalOverview.CONTENT_INNER,"<col=80>Fred</col> <col=800000>Lumbridge</col>").equals("<col=ffffff>Fred</col> <col=ffffff>Lumbridge</col>"),"Quest overview");
    }
}
