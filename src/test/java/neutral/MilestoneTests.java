package neutral;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import neutral.LabelTests.Fake;
import static neutral.LabelTests.check;
import static neutral.LabelTests.component;

final class MilestoneTests
{
    private final Map<Integer, SpritePixels> sprites = new HashMap<>();
    private final Map<Integer, SpritePixels> widgets = new HashMap<>();
    private final Map<Integer, Widget> parents = new HashMap<>();
    private final int[] ramp = new int[27];
    private int builds, mode;

    private static SpritePixels pixels(int[] values)
    {
        return (SpritePixels) Proxy.newProxyInstance(SpritePixels.class.getClassLoader(),
            new Class<?>[]{SpritePixels.class}, (proxy, method, args) -> {
                switch (method.getName())
                {
                    case "getWidth": return 1;
                    case "getHeight": return values.length;
                    case "getPixels": return values;
                    case "equals": return proxy == args[0];
                    default: throw new AssertionError(method);
                }
            });
    }

    private final Client client = (Client) Proxy.newProxyInstance(Client.class.getClassLoader(),
        new Class<?>[]{Client.class}, (proxy, method, args) -> {
            switch (method.getName())
            {
                case "getVarcIntValue": return mode;
                case "getWidget": return parents.get(args[0]);
                case "getSpriteOverrides": return sprites;
                case "getWidgetSpriteOverrides": return widgets;
                case "getIndexSprites": return null;
                case "getSprites":
                    check((int)args[1] == 3391 && (int)args[2] == 0, "Read fill only");
                    return new SpritePixels[]{pixels(ramp)};
                case "createSpritePixels":
                    builds++;
                    check((int)args[1] == 1 && (int)args[2] == 27, "Retain tile dimensions");
                    return pixels((int[])args[0]);
                default: throw new AssertionError(method);
            }
        });

    static void run()
    {
        MilestoneTests tests = new MilestoneTests();
        tests.fills();
        tests.search();
        tests.titles(true);
        tests.titles(false);
    }

    private static Fake graphic(int id, int sprite)
    {
        Fake f = component(id,0,"");
        f.type = WidgetType.GRAPHIC;
        f.sprite = sprite;
        f.tiled = true;
        f.height = 27;
        return f;
    }

    private void fills()
    {
        for (int i=0; i<27; i++) ramp[i] = (74 + (13-Math.abs(13-i))*10) << 8;
        for (int color : new int[]{0, 0xffffff, 0x010101, 0x8000ff, 0xb69bd9, 0xff0000, 0x00ff00})
        {
            int[] result = Milestones.shade(ramp, color);
            for (int i=0; i<13; i++)
            {
                check(result[i] != 0 && result[i] == result[26-i], "Symmetric nontransparent shading");
                check(result[i] <= result[i+1], "Monotone highlight");
            }
            check(result[0] < result[13], "Highlight survives black and white");
            if (color > 0x010101 || color == 0x00ff00) check(result[13] == color, "Exact highlight RGB");
        }
        int log = InterfaceID.CollectionOverview.PROGRESS_BAR;
        Palette p = Palette.read(new NeutralConfig(){public boolean combat(){return true;}
            public boolean collection(){return true;}});
        p.collectionActive = 0xee99ee;
        p.combatActive = 0x55bbff;
        Labels engine = new Labels();
        for (int id : new int[]{InterfaceID.CaOverview.PROGRESS_BAR, InterfaceID.CaRewards.PROGRESS_BAR,
            InterfaceID.CaTasks.PROGRESS_BAR,InterfaceID.CaBoss.PROGRESS_BAR})
        {
            Fake ca = graphic(id,3391), track = graphic(id,3392), other = graphic(123,3391);
            Fake book = graphic(log,3391), flat = graphic(log,3391);
            flat.tiled = false;
            Widget[] roots = {ca.widget, track.widget, other.widget, book.widget, flat.widget};
            engine.update(roots,p,client);
            check(sprites.size()==2 && sprites.get(ca.sprite).getPixels()[13]==p.combatActive
                && sprites.get(book.sprite).getPixels()[13]==p.collectionActive, "Independent wide bars");
            int count = builds;
            for (int width : new int[]{0, 1, 150, 299, 300})
            {
                book.width = width;
                engine.update(roots,p,client);
                check(book.width == width && book.writes == 1 && builds == count, "Native rank-interval width");
            }
            ca.width = 312;
            engine.update(roots,p,client);
            check(count==builds && ca.writes==1 && ca.width==312 && book.writes==1, "No rebuild during animation");
            check(other.writes==0 && track.writes==0 && flat.writes==0, "Only supported tiled fills");
            ca.sprite = 3391;
            engine.update(roots,p,client);
            check(ca.writes==2 && builds==count,"Reapply after script refresh");
            Palette changed = Palette.read(new NeutralConfig(){public boolean combat(){return true;}});
            engine.update(roots,changed,client);
            check(book.sprite==3391 && sprites.size()==1 && sprites.get(ca.sprite).getPixels()[13]==0xffff00,
                "Disable one activity and switch color");
            ca.hidden = true;
            engine.update(roots,changed,client);
            check(ca.sprite==3391 && sprites.isEmpty(),"Hidden panel restores");
            ca.hidden = false;
            widgets.put(id,pixels(ramp));
            engine.update(roots,changed,client);
            check(ca.sprite==3391 && sprites.isEmpty(),"Respect widget override");
            widgets.clear();
            engine.update(roots,changed,client);
            ca.sprite = 9001;
            engine.restore();
            check(ca.sprite==9001 && sprites.isEmpty(),"External sprite preserved");
        }
    }

    private void search()
    {
        int id = InterfaceID.Chatbox.MES_TEXT2;
        String raw = "<col=000000>What would you like to buy?</col> hat*";
        Fake input = component(id,0x80,raw);
        parents.put(id,input.widget);
        Labels engine = new Labels();
        Palette p = new Palette(-1,-1,0x444444,-1,-1,true);
        for (int state : new int[]{11,6,14,2})
        {
            mode = state;
            engine.update(new Widget[0],p,client);
            check(input.color == (mode == 11 || mode == 14 ? p.blue : 0x80)
                && raw.equals(input.text), "Only bank and GE search ink");
        }
        parents.remove(id);
    }

    private void titles(boolean boss)
    {
        int id = boss ? InterfaceID.CaBosses.BOSSES_NAME : InterfaceID.CaOverview.CA_TIER_NAME;
        int meter = boss ? InterfaceID.CaBosses.BOSSES_PROGRESS : InterfaceID.CaOverview.CA_PROGRESS;
        Fake parent = component(meter,0,"");
        parents.put(meter,parent.widget);
        Fake title = component(id,0xff9933,"Title"), missing = component(id,0xff9933,"Other");
        Fake count = component(meter,0xffff00,"2/5");
        parent.dynamic = new Widget[]{null,count.widget};
        missing.x = 100;
        count.x = boss ? 5 : 9;
        count.y = boss ? 44 : 38;
        Palette p = Palette.read(new NeutralConfig(){public boolean combat(){return true;}});
        p.combatActive=0x9966ee;
        p.combatNew=0;
        p.combatDone=0x663355;
        Labels engine = new Labels();
        String level = "<col=ff9933>Level:</col><col=ffffff> 350</col>";
        Fake line = component(InterfaceID.CaBosses.BOSSES_DESCRIPTION,0xffffff,level);
        line.x=-3;
        line.y=23;
        Widget[] roots = boss ? new Widget[]{count.widget,title.widget,missing.widget,line.widget}
            : new Widget[]{count.widget,title.widget,missing.widget};
        engine.update(roots,p,client);
        engine.update(roots,p,client);
        check(title.color==p.combatActive && missing.color==p.orange,"Skipped card with no counter");
        if (boss) check(line.text.equals("<col=9966ee>Level:</col><col=9966ee> 350</col>"),"Boss level and number");
        count.x += 100;
        line.x += 100;
        count.text="0/5";
        count.color=0x9e9e9e;
        engine.update(roots,p,client);
        check(missing.color==0 && title.color==p.orange,"Filter rebuild and black title");
        if (boss) check(line.text.contains("<col=000000> 350"),"Level follows filter");
        count.text="5/5";
        count.color=0x0dc10d;
        engine.update(roots,p,client);
        check(missing.color==p.combatDone,"Completed card");
        if (boss)
        {
            check(line.text.contains("<col=663355> 350"),"Level follows completion");
            line.x += 100;
            engine.update(roots,p,client);
            check(line.text.contains("<col=ffffff> 350"),"No stale status after filtering");
        }
        engine.restore();
        check(line.text.equals(level),"Restore level tags");
        check(title.color==0xff9933 && missing.color==0xff9933 && count.color==0x0dc10d,"Restore cards");
    }
}
