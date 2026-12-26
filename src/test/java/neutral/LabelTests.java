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

    static void check(boolean ok, String context)
    {
        if (!ok) throw new AssertionError(context);
        checks++;
    }

    static final class Fake
    {
        int color = OLD, type = WidgetType.TEXT, writes;
        int height = 5, width = 12;
        boolean hidden, filled; int opacity;
        int x, y, sprite = -1; boolean tiled;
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
                        case "getOriginalX": return x;
                        case "getOriginalY": return y;
                        case "getSpriteId": return sprite;
                        case "setSpriteId": writes++; sprite = (Integer)args[0]; return proxy;
                        case "getSpriteTiling": return tiled;
                        case "getOriginalHeight": return height;
                        case "getOriginalWidth": return width;
                        case "getOpacity": return opacity;
                        case "setOpacity": opacity = (Integer)args[0]; return proxy;
                        case "isFilled": return filled;
                        case "isHidden":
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

    static Fake component(int id, int color, String text)
    {
        Fake f = new Fake(id >>> 16);
        f.child = id & 65535;
        f.color = color;
        f.text = text;
        return f;
    }

    private static void tooltipUpgradeTests()
    {
        java.util.Map<String,String> old = new java.util.HashMap<>();
        old.put("tipsEnabled", "true");
        old.put("tips", "-16777216");
        old.put("opacity", "50");
        old.put("tipTextEnabled", "true");
        old.put("tipText", "-1784584");
        old.put("spellTipEnabled", "false");
        old.put("spellTipBackground", "-1");
        old.put("otherTipOpacity", "75");
        TooltipUpgrade.migrate(old::get,old::put);
        for (String prefix : new String[]{"spellTip","prayerTip","otherTip"})
        {
            check("true".equals(old.get(prefix+"Enabled")), "Migrated " + prefix);
            check("-16777216".equals(old.get(prefix+"Background")), "Background " + prefix);
            check("-1784584".equals(old.get(prefix+"Text")), "Text " + prefix);
            check((prefix.equals("otherTip") ? "75" : "50").equals(old.get(prefix+"Opacity")), "Opacity " + prefix);
        }
        old.put("spellTipEnabled", "false");
        TooltipUpgrade.migrate(old::get,old::put);
        check(old.get("spellTipEnabled").equals("false"), "Never overwrite later edits");
        old.clear();
        old.put("tipsEnabled", "true");
        old.put("tips", "-16777216");
        TooltipUpgrade.migrate(old::get,old::put);
        check("-1".equals(old.get("otherTipText")), "Preserve former automatic white lettering");
        old.clear();
        old.put("tipTextEnabled", "true");
        TooltipUpgrade.migrate(old::get,old::put);
        check("84".equals(old.get("spellTipOpacity")) && "-96".equals(old.get("prayerTipBackground")),
            "Approximate native fills for former text-only settings");
        java.util.Map<Integer,String> sections = new java.util.TreeMap<>();
        for (java.lang.reflect.Field f : NeutralConfig.class.getFields())
        {
            net.runelite.client.config.ConfigSection section = f.getAnnotation(net.runelite.client.config.ConfigSection.class);
            if (section != null) sections.put(section.position(),section.name());
        }
        check(String.join(",",sections.values()).equals("Text Colors,Tooltips,Status Indicators,Options"), "Native section order");
        java.util.Set<String> positions = new java.util.HashSet<>();
        int sliders = 0;
        for (java.lang.reflect.Method method : NeutralConfig.class.getDeclaredMethods())
        {
            net.runelite.client.config.ConfigItem item = method.getAnnotation(net.runelite.client.config.ConfigItem.class);
            if (item == null || item.hidden()) continue;
            check(positions.add(item.section()+"/"+item.position()), "Unique position for " + item.keyName());
            check(item.description().length() <= 52 && !item.description().equals(item.name()),
                "Brief contextual help for " + item.keyName());
            if (item.keyName().endsWith("Opacity"))
            {
                sliders++;
                check(item.section().equals(NeutralConfig.TOOLTIPS), "Only tooltip backgrounds have opacity");
            }
        }
        check(sliders == 3, "Native opacity controls");
    }

    private static void spellAndMusicRegression()
    {
        Labels labels = new Labels();
        Palette both = Palette.read(new NeutralConfig() {
            public boolean spellTipEnabled(){return true;}
            public java.awt.Color spellTipText(){return new java.awt.Color(0x252030);}
            public int spellTipOpacity(){return 50;}
            public boolean prayerTipEnabled(){return true;}
            public java.awt.Color prayerTipText(){return new java.awt.Color(0xabcdef);}
            public java.awt.Color prayerTipBackground(){return new java.awt.Color(0x303030);}
            public int prayerTipOpacity(){return 0;}
            public boolean otherTipEnabled(){return true;}
            public java.awt.Color otherTipText(){return new java.awt.Color(0x252030);}
            public java.awt.Color otherTipBackground(){return new java.awt.Color(0xe4c4f8);}
            public int otherTipOpacity(){return 100;}
            public boolean music(){return true;}
            public java.awt.Color locked(){return new java.awt.Color(1);}
            public java.awt.Color unlocked(){return new java.awt.Color(2);}
            public java.awt.Color playing(){return new java.awt.Color(3);}
        });
        int spell = InterfaceID.MagicSpellbook.TOOLTIP;
        Fake panel = component(spell,0,""), border = component(spell,3025699,"");
        Fake other = component(spell-1,0,""), prayer = component(InterfaceID.Prayerbook.TOOLTIP,0xffffa0,"");
        for (Fake f : new Fake[]{panel,border,other,prayer})
        {
            f.type = WidgetType.RECTANGLE;
            f.filled = f != border;
        }
        panel.opacity = 42;
        Fake name = component(spell, OLD, "Level 76: Resurrect Greater Ghost");
        Fake info = component(spell,0xaf6a1a,"Calls upon a greater ghostly thrall");
        Fake rune = component(spell,0xff00,"8143/1"), icon = component(spell,0,"");
        icon.type = WidgetType.GRAPHIC;
        Widget[] page = {panel.widget,border.widget,other.widget,prayer.widget,name.widget,info.widget,rune.widget,icon.widget};
        labels.update(page,both);
        check(panel.color == WHITE && panel.opacity == 128, "Translucent spell fill");
        check(prayer.color == 0x303030 && prayer.opacity == 255, "Independent prayer opacity");
        check(name.color == 0x252030 && info.color == name.color && rune.color == name.color, "Unified spell text");
        check(icon.writes + border.writes + other.writes == 0, "Only filled tooltip background changes");
        Palette only = Palette.read(new NeutralConfig() {
            public boolean textEnabled(){return false;}
            public boolean spellTipEnabled(){return true;}
        });
        labels.update(page,only);
        check(!only.inactive() && panel.opacity == 0 && panel.color == WHITE, "Spell alone");
        check(name.color == 0 && info.color == 0 && prayer.color == 0xffffa0, "Prayer resets while spell remains active");
        labels.restore();
        check(panel.opacity == 42 && panel.color == 0, "Original spell fill and transparency");

        check(name.color == OLD && info.color == 0xaf6a1a && rune.color == 0xff00, "Spell colors restored");
        Fake pray = component(InterfaceID.Prayerbook.TOOLTIP,0,"Protect from Magic");
        String prompt = "Drag stacks of items to this<br>incinerator to destroy them.";
        Fake bank = component(InterfaceID.Bankmain.TOOLTIP,0,prompt);
        Fake outside = component(InterfaceID.Bankmain.ITEMS,0,"Lobster");
        Fake unknown = component(42 << 16,0,"@red@Danger@clr_col@<br><col=00ff00>Ready</col>");
        String tagged = unknown.text;
        Fake fill = component(42 << 16,0xffffa0,""), edge = component(42 << 16,0,"");
        fill.type = edge.type = WidgetType.RECTANGLE;
        fill.filled = true;
        Fake layer = component(42 << 16,0,"");
        layer.type = WidgetType.LAYER;
        layer.dynamic = new Widget[]{fill.widget,edge.widget,unknown.widget};
        Widget[] tooltips = {layer.widget, pray.widget, bank.widget, outside.widget, name.widget, panel.widget};
        labels.update(tooltips,both);
        check(pray.color == 0xabcdef && bank.color == 0x252030 && name.color == 0x252030,
            "Independent prayer and bank text");
        check(bank.text.equals(prompt) && outside.writes == 0, "Keep bank line breaks and item text");
        check(unknown.color == bank.color && fill.color == 0xe4c4f8 && fill.opacity == 0 && unknown.text.equals(
            "<col=252030>Danger@clr_col@<br><col=252030>Ready</col>"), "Standard panel with inline colors");
        int changes = unknown.writes;
        labels.update(tooltips,both);
        check(unknown.writes == changes && edge.writes == 0, "Stable panel with recolored fill");
        bank.text = "New <col=ff0000>text</col>";
        labels.update(tooltips,both);
        check(bank.text.equals("New <col=252030>text</col>"), "Dynamic tooltip refresh");
        Palette light = Palette.read(new NeutralConfig(){public boolean spellTipEnabled(){return true;}});
        labels.update(tooltips,light);
        check(name.color == 0 && panel.color == WHITE && light.orange == WHITE, "White on white conflict");
        check(pray.color == 0 && bank.color == 0 && fill.color == 0xffffa0, "Other categories off");
        Palette dark = Palette.read(new NeutralConfig(){
            public boolean otherTipEnabled(){return true;}
            public java.awt.Color otherTipBackground(){return java.awt.Color.BLACK;}
            public java.awt.Color otherTipText(){return java.awt.Color.WHITE;}
            public int otherTipOpacity(){return 25;}
        });
        labels.update(tooltips,dark);
        check(panel.opacity == 42 && pray.color == 0 && bank.color == WHITE && fill.color == 0
            && fill.opacity == 191, "Only Others uses dark fill and custom opacity");
        labels.restore();
        check(bank.text.equals("New <col=ff0000>text</col>") && unknown.text.equals(tagged)
            && unknown.color == 0 && fill.color == 0xffffa0, "Restore exact latest content and fill");
        fill.color = 0xdddddd;
        labels.update(tooltips,both);
        check(unknown.color == 0 && fill.color == 0xdddddd, "Different panel is not a tooltip");
        labels.restore();
        int row = InterfaceID.Music.JUKEBOX;
        Fake track = component(row,0xff0000,"Ascent");
        Fake current = component(InterfaceID.Music.NOW_PLAYING_TEXT,0x3ce6e6,"The Trade Parade");
        Fake heading = component(InterfaceID.Music.NOW_PLAYING_TITLE,OLD,"Playing:");
        Fake count = component(InterfaceID.Music.COUNT,OLD,"Unlocked: 664 / 868");
        Fake unavailable = component(row,0x9f9f9f,"Unavailable");
        Widget[] music = {track.widget,current.widget,heading.widget,count.widget,unavailable.widget};
        labels.update(music,both);
        check(track.color == 1 && current.color == 3 && unavailable.writes == 0, "Locked, playing and unavailable");
        check(heading.color == WHITE && count.color == WHITE, "Orange music headings");
        track.color = 0x0dc10d;
        labels.update(music,both);
        check(track.color == 2, "Unlock while open");
        track.color = 0x3ce6e6;
        labels.update(music,both);
        check(track.color == 3, "Currently playing list entry");
        track.color = WHITE;
        labels.update(music,both);
        check(track.color == WHITE, "Preserve hover");
        track.color = 0x3ce6e6;
        labels.update(music,both);
        labels.restore();
        check(track.color == 0x3ce6e6 && current.color == 0x3ce6e6, "Restore both playing labels");
        Palette off = new Palette(WHITE,-1,-1,WHITE,WHITE,WHITE,-1,true);
        track.color = 0xff0000;
        labels.update(music,off);
        check(track.color == 0xff0000, "General Red no longer masks music status");
        labels.restore();
        net.runelite.api.Client client = (net.runelite.api.Client) Proxy.newProxyInstance(
            Widget.class.getClassLoader(), new Class<?>[]{net.runelite.api.Client.class},
            (proxy, method, args) -> (int)args[0] == net.runelite.api.gameval.VarPlayerID.MUSIC_PLAYER_COLOUR_LOCKED
                ? OLD + 1 : 0);
        labels.status.readMusic(client);
        track.color = OLD;
        labels.update(music,both);
        check(track.color == 1 && current.color == 3, "Native music overrides");
        labels.restore();
        check(track.color == OLD, "Restore native custom music");
    }

    private static void questRegression()
    {
        Labels labels = new Labels();
        Palette ink = new Palette(WHITE, -1, 0xff0000, -1, -1, 0xb69bd9, -1, true);
        Fake mud = new Fake(InterfaceID.QUESTJOURNAL_OVERVIEW);
        Fake req = new Fake(InterfaceID.QUESTJOURNAL_OVERVIEW);
        Fake book = new Fake(InterfaceID.QUESTJOURNAL);
        String intro = "I can start this quest by talking to @qj_highlight@Captain Harlan "
            + "@qj_normal@north of @qj_highlight@Lumbridge Castle@qj_normal@.";
        String log = "<str>After helping Brother Aimeri</str><br>@qj_normal@I found a "
            + "@qj_highlight@Tome of the Moon @qj_normal@within <col=800000>The Forthos Dungeon</col>"
            + " @qj_normal@with @qj_highlight@4 @qj_normal@missing pages.";
        mud.text = intro;
        req.text = "@qj_highlight@None";
        book.text = log;
        mud.color = book.color = 0x80;
        req.color = 0;
        Widget[] pages = {mud.widget, req.widget, book.widget};
        labels.update(pages, ink);
        check(mud.text.equals("I can start this quest by talking to <col=b69bd9>Captain Harlan "
            + "<col=ff0000>north of <col=b69bd9>Lumbridge Castle<col=ff0000>."), "Mudfoot introduction");
        check(req.text.equals("<col=b69bd9>None"), "Named token without any HTML");
        check(book.text.equals("<str>After helping Brother Aimeri</str><br><col=ff0000>I found a "
            + "<col=b69bd9>Tome of the Moon <col=ff0000>within <col=b69bd9>The Forthos Dungeon</col>"
            + " <col=ff0000>with <col=b69bd9>4 <col=ff0000>missing pages."), "In Search of Knowledge");
        int writes = book.writes;
        labels.update(pages, ink);
        check(book.writes == writes && book.color == 0xff0000, "No repeated writes or cascading");
        Palette blueOnly = new Palette(-1,-1,0x123456,-1,-1,true);
        labels.update(pages, blueOnly);
        check(mud.text.contains("@qj_highlight@Captain Harlan <col=123456>north of"), "Disabled red stays native");
        check(req.text.equals("@qj_highlight@None"), "Disable red restores named token");
        labels.restore();
        check(mud.text.equals(intro) && book.text.equals(log) && book.color == 0x80, "Restore exact journal");
        check(ink.inline(InterfaceID.QuestjournalOverview.CONTENT_INNER,"@qj_done@A@clr_col@@dbl@B@dre@C")
            .equals("<col=b69bd9>A@clr_col@<col=ff0000>B<col=b69bd9>C"), "Preserve resets");
        check(ink.inline(InterfaceID.Bankmain.TITLE, intro).equals(intro), "Named markers restricted to journal");

        Palette states = Palette.read(new NeutralConfig() {
            public boolean textEnabled() { return false; }
            public boolean quests() { return true; }
            public java.awt.Color questNew() { return new java.awt.Color(1); }
            public java.awt.Color questActive() { return new java.awt.Color(2); }
            public java.awt.Color questDone() { return new java.awt.Color(3); }
        });
        check(!states.inactive(), "Quest List works alone");
        Fake entry = new Fake(InterfaceID.QUESTLIST), header = new Fake(InterfaceID.QUESTLIST);
        entry.child = header.child = InterfaceID.Questlist.LIST & 65535;
        entry.actions = new String[]{"View info:", "Read journal:"};
        entry.text = "Sheep Shearer";
        header.text = "Free Quests";
        Widget[] list = {entry.widget,header.widget};
        int[] original = {0xff0000,0xffff00,0x0dc10d,0x9f9f9f};
        for (int i = 0; i < original.length; i++)
        {
            entry.color = original[i];
            labels.update(list,states);
            check(entry.color == (i == 3 ? 1 : i+1) && header.color == OLD, "Quest state " + i);
        }
        labels.restore();
        check(entry.color == 0x9f9f9f, "Restore latest state");
        int[] vars = new int[4];
        net.runelite.api.Client client = (net.runelite.api.Client) Proxy.newProxyInstance(
            Widget.class.getClassLoader(), new Class<?>[]{net.runelite.api.Client.class},
            (proxy, method, args) -> vars[(int)args[0] - net.runelite.api.gameval.VarPlayerID.QUESTLIST_COLOUR_IN_PROGRESS]);
        vars[1] = OLD + 1;
        vars[2] = 1;
        labels.status.readQuests(client);
        entry.color = OLD;
        labels.update(list, states);
        check(entry.color == 1 && labels.status.questColor(states,0) == 3, "Native orange and black");
        labels.update(list, ink);
        check(entry.color == OLD && header.color == WHITE, "Toggle off preserves native orange names");
        vars[0] = vars[1];
        labels.status.readQuests(client);
        labels.update(list, states);
        check(entry.color == OLD, "Ambiguous native choices preserved");
        check(ink.label(InterfaceID.Questlist.TITLE,OLD) == WHITE
            && ink.label(InterfaceID.Questlist.COMPLETED,OLD) == WHITE
            && ink.label(InterfaceID.Questlist.QUESTPOINTS,OLD) == WHITE, "Orange title and totals");
        labels.restore();
    }

    public static void main(String[] args)
    {
        tooltipUpgradeTests();
        spellAndMusicRegression();
        questRegression();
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
        ProgressTests.run();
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
            boolean spellPanel = f.widget.getId() == InterfaceID.MagicSpellbook.TOOLTIP;
            check(f.color == (spellPanel ? 0 : WHITE), "Panel " + sample[0]);
            if (spellPanel)
            {
                engine.update(new Widget[]{f.widget}, new Palette(WHITE,-1,-1,-1,-1,true));
                check(f.color == WHITE, "Orange controls the spell description with tooltips off");
            }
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
            && base.other == Palette.Tooltip.NONE && base.spell == Palette.Tooltip.NONE && base.prayer == Palette.Tooltip.NONE && base.cyan == -1 && base.blue == -1 && base.questStatus && base.bank == -1, "Opt-in defaults");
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
        check(java.util.Arrays.stream(panel.getComponents()).filter(c -> c instanceof javax.swing.JSlider).count() == 3,
            "Three independent tooltip opacity sliders");
        int compact = panel.getPreferredSize().height;
        PalettePanel expanded = new PalettePanel(new NeutralConfig() {
            public boolean spellTipEnabled(){return true;}
            public boolean prayerTipEnabled(){return true;}
            public boolean otherTipEnabled(){return true;}
            public boolean friends(){return true;}
            public boolean orbs(){return true;}
            public boolean diaries(){return true;}
            public boolean quests(){return true;}
            public boolean music(){return true;}
        }, writes::put, null, () -> {});
        check(expanded.getPreferredSize().height > compact + 150, "Hidden controls reclaim space");
        int index = 0;
        for (java.awt.Component child : expanded.getComponents())
        {
            if (!(child instanceof javax.swing.JPanel)) continue;
            javax.swing.JPanel row = (javax.swing.JPanel) child;
            if (row.getComponentCount() != 2 || !(row.getComponent(1) instanceof net.runelite.client.ui.components.ColorJButton)) continue;
            javax.swing.JLabel label = (javax.swing.JLabel) row.getComponent(0);
            javax.swing.JButton picker = (javax.swing.JButton) row.getComponent(1);
            check(label.getFont().getSize() >= 16 && label.getToolTipText() != null
                && label.getToolTipText().equals(picker.getToolTipText()), "Subordinate help " + label.getText());
        }
        for (java.awt.Component child : expanded.getComponents())
        {
            if (!(child instanceof javax.swing.JSlider)) continue;
            javax.swing.JSlider slider = (javax.swing.JSlider)child;
            check(slider.isVisible(), "Enabled opacity visible");
            slider.setValue(20 + index);
            String key = new String[]{"spellTipOpacity", "prayerTipOpacity", "otherTipOpacity"}[index];
            check(Integer.valueOf(20 + index).equals(writes.get(key)), "Slider writes " + key);
            index++;
        }
        writes.clear();
        expanded.close();
        panel.setSize(208,480);
        panel.doLayout();
        String[] keys = {"text","yellow","cyan","blue","green","red","bank","hover","overhead"};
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
            check(toggle.isSelected()==(i==0) && color.getText().equals(i == 7 ? "#B69BD9" : "#FFFFFF")
                && label.getLabelFor()==toggle && label.getWidth()>0 && !color.getBounds().intersects(toggle.getBounds()), "Palette row "+i);
            check(label.getFont().getSize() >= 14 && label.getToolTipText().equals(toggle.getToolTipText())
                && !label.getToolTipText().equals(color.getToolTipText()), "Readable row with distinct color help " + i);
            javax.swing.ImageIcon icon = (javax.swing.ImageIcon)label.getIcon();
            java.awt.image.BufferedImage swatch = (java.awt.image.BufferedImage)icon.getImage();
            check(swatch.getWidth() == swatch.getHeight() && swatch.getRGB(0, 0) >>> 24 == 255
                && swatch.getRGB(0, 0) == swatch.getRGB(9, 9), "Solid square swatch " + i);
            if ("overhead".equals(keys[i]))
            {
                check(toggle.isEnabled() && color.isEnabled() && !toggle.getToolTipText().contains("retry"),
                    "Overhead controls stay accessible");
            }
            toggle.doClick(0);
            check(Boolean.valueOf(i!=0).equals(writes.get(keys[i]+"Enabled")), "Toggle "+keys[i]);
            i++;
        }
        check(i==9 && Boolean.TRUE.equals(writes.get("diaries")) && Boolean.FALSE.equals(writes.get("sidebar")) && Boolean.TRUE.equals(writes.get("quests")) && Boolean.TRUE.equals(writes.get("music")) && Boolean.TRUE.equals(writes.get("combat")) && Boolean.TRUE.equals(writes.get("collection")) && !writes.containsKey("bars") && writes.size()==21,"Independent switches");
        int count = panel.getComponentCount();
        String[] sections = {"Text Colors", "Tooltips", "Status Indicators", "Options"};
        javax.swing.JButton[] buttons = new javax.swing.JButton[4];
        for (int j = 0; j < sections.length; j++)
        {
            buttons[j] = (javax.swing.JButton)panel.getComponent(j);
            check(buttons[j].getText().contains(sections[j]), sections[j]);
            buttons[j].doClick(0);
        }
        check(panel.getComponentCount()==7 && ((javax.swing.JButton)panel.getComponent(6)).getText().equals("Reset to Defaults"), "Reset always visible");
        for (javax.swing.JButton button : buttons) button.doClick(0);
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
                int span = config.bankEnabled() ? bank : 0xff0000;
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
        check(title.color == WHITE && title.text.equals(original), "Reset while tab open");
        title.text = original.replace("contracts","level-99");
        engine.update(roots, defaults);
        check(title.text.equals("Tag tab <col=ff0000>level-99</col>"), "Tag names are not combat levels");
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
            check(title.color == expected && title.text.equals("Tag tab " + Palette.tag(choice == blackBank ? 0 : choice == redOnly ? 0x112233 : 0xff0000) + "contracts</col>"), "Bank tag follows Red unless overridden");
        }
        for (int mask = 0; mask < 8; mask++)
        {
            int orange = (mask & 1) != 0 ? 0x654321 : -1;
            int red = (mask & 2) != 0 ? 0x123456 : -1;
            int override = (mask & 4) != 0 ? 0xb69bd9 : -1;
            Palette combination = new Palette(orange,-1,-1,-1,-1,red,-1,true,override,100);
            engine.update(roots, combination);
            int prefix = override >= 0 ? override : orange >= 0 ? orange : OLD;
            int tag = override >= 0 ? override : red >= 0 ? red : 0xff0000;
            check(title.color == prefix && title.text.equals("Tag tab " + Palette.tag(tag) + "contracts</col>"),
                "Independent bank colors " + mask);
        }
        engine.update(roots,off);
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
