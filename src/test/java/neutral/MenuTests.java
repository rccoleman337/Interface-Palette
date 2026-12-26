package neutral;

import java.lang.reflect.Proxy;
import net.runelite.api.*;
import net.runelite.api.events.BeforeMenuRender;
import net.runelite.api.gameval.InterfaceID;

final class MenuTests
{
    private static void check(boolean b)
    {
        if (!b) throw new AssertionError("Menu test failed");
    }

    private MenuAction type = MenuAction.CC_OP;
    private String target = "<col=ff9040>Blade";
    private String option = "Wield";
    private int param = 149<<16;
    private final NPC npc = (NPC)Proxy.newProxyInstance(NPC.class.getClassLoader(),new Class<?>[]{NPC.class},
        (obj,m,args) -> 123);
    private final MenuEntry entry = (MenuEntry)Proxy.newProxyInstance(MenuEntry.class.getClassLoader(),
        new Class<?>[]{MenuEntry.class}, (obj,m,args) -> {
            switch (m.getName())
            {
                case "getType": return type;
                case "getItemId":
                case "getIdentifier": return 123;
                case "getParam1": return param;
                case "getOption": return option;
                case "setOption": option=(String)args[0];return obj;
                case "getTarget": return target;
                case "setTarget": target=(String)args[0];return obj;
                case "getNpc": return npc;
                default: throw new AssertionError(m);
            }
        });

    private void names()
    {
        String data = Assignments.save("", "i123", 0xb69bd9);
        data = Assignments.save(data,"n123",0xff00);
        data = Assignments.save(data,"o123",0);
        Palette p = new Palette(0xffffff,0xffffff,-1,0xffffff,-1,-1,-1,true,0xabcdef,100);
        p.individual = Assignments.parse(data);
        Menus menus = new Menus();
        MenuEntry[] list = {entry};
        menus.update(list,p);
        check(target.equals("<col=b69bd9>Blade"));
        menus.restore(list);
        type = MenuAction.RUNELITE;
        param = InterfaceID.Bankmain.ITEMS;
        menus.update(list,p);
        check(target.equals("<col=b69bd9>Blade"));
        p.individual = Assignments.parse(Assignments.save(data,"i123",-1));
        menus.update(list,p);
        check(target.equals("<col=abcdef>Blade"));
        check(!menus.needsRefresh(p));
        Palette changed = new Palette(0x333333,-1,-1,-1,-1,-1,-1,true,0x555555,100);
        check(menus.needsRefresh(changed));
        menus.update(list, changed);
        check(target.equals("<col=555555>Blade"));
        menus.update(list, new Palette(0x333333,-1,-1,-1,-1,true));
        check(target.equals("<col=333333>Blade"));
        menus.update(list, new Palette(-1,-1,-1,-1,-1,true));
        check(target.equals("<col=ff9040>Blade"));
        menus.restore(list);
        type = MenuAction.CC_OP;
        target = "";
        option = "Enable <col=ff9040>Swap";
        menus.update(list,p);
        check(option.equals("Enable <col=abcdef>Swap"));
        menus.restore(list);
        check(option.equals("Enable <col=ff9040>Swap"));
        option = "Wield";
        type = MenuAction.NPC_FIRST_OPTION;
        target = "<col=ffff00>Yama<col=ff0000> (level-666)";
        menus.update(list,p);
        check(target.equals("<col=00ff00>Yama<col=ff0000> (level-666)"));
        menus.restore(list);
        type = MenuAction.GAME_OBJECT_FIRST_OPTION;
        target = "<col=ffff>Door";
        menus.update(list,p);
        check(target.equals("<col=000000>Door"));
        menus.restore(list);
        type = MenuAction.GROUND_ITEM_FIRST_OPTION;
        target = "<col=123456>Loot";
        p.individual = Assignments.parse(data);
        menus.update(list,p);
        check(target.equals("<col=123456>Loot"));
        target = "<col=ff9040>Loot";
        menus.update(list,p);
        check(target.equals("<col=b69bd9>Loot"));
        menus.restore(list);
        type = MenuAction.PLAYER_FIRST_OPTION;
        check(Assignments.key(entry)==null);
    }

    private void hover()
    {
        Menu menu = (Menu)Proxy.newProxyInstance(Menu.class.getClassLoader(),new Class<?>[]{Menu.class},(o,m,a) -> {
            switch(m.getName())
            {
                case "getMenuEntries": return new MenuEntry[]{entry};
                case "getMenuWidth": return 125;
                case "getMenuHeight": return 37;
                default: return 0;
            }
        });
        Client client = (Client)Proxy.newProxyInstance(Client.class.getClassLoader(),new Class<?>[]{Client.class},(o,m,a) -> {
            switch(m.getName())
            {
                case "getMenu": return menu;
                case "isMenuScrollable": return false;
                case "getMouseCanvasPosition": return new Point(20,26);
                case "drawOriginalMenu":
                    if (type == MenuAction.RUNELITE) check(target.equals("<col=123456>Customizable XP drops settings</col>"));
                    else check(option.equals("<col=b69bd9>Wield</col>"));
                    return null;
                default: throw new AssertionError(m);
            }
        });
        BeforeMenuRender e = new BeforeMenuRender();
        new MenuHover().paint(client,e,0xb69bd9,-1);
        check(e.isConsumed() && option.equals("Wield"));
        type = MenuAction.RUNELITE;
        param = InterfaceID.Orbs.XP_DROPS;
        String raw = new net.runelite.client.menus.WidgetMenuOption("Import","Customizable XP drops settings",param).getMenuTarget();
        target = raw;
        option = "Import";
        e = new BeforeMenuRender();
        new MenuHover().paint(client,e,-1,0x123456);
        check(e.isConsumed() && option.equals("Import") && raw.equals(target));
        check(MenuHover.hovered(0,0,125,80,4,5,25)==3);
        check(MenuHover.hovered(0,0,125,80,4,5,10)==-1);
    }

    static void run()
    {
        MenuTests tests = new MenuTests();
        tests.names();
        tests.hover();
        System.out.println("Menu scenarios passed");
    }
}
