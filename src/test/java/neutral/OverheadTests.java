package neutral;

import java.lang.reflect.Proxy;
import net.runelite.api.Player;
import net.runelite.api.events.BeforeRender;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;

final class OverheadTests
{
    private String text;
    private int cycles = 130;
    private int writes;
    private final Overhead speech = new Overhead();
    private final Player player = (Player) Proxy.newProxyInstance(Player.class.getClassLoader(),
        new Class<?>[]{Player.class}, (proxy, method, args) -> {
            switch (method.getName())
            {
                case "getOverheadText": return text;
                case "getOverheadCycle": return cycles;
                case "setOverheadText":
                    writes++;
                    text = (String)args[0];
                    speech.observe(playerRef(), text, true, 1);
                    return null;
                default: throw new AssertionError(method.getName());
            }
        });

    private Player playerRef() { return player; }

    private void frame(int tick)
    {
        speech.advance(tick);
        speech.visit(player, true, tick, 0xb69bd9);
        speech.finish();
    }

    private void test()
    {
        for (String prefix : new String[]{"red:", "wave:", "wave1:", "wave2:red:", "glow2:", "patternabcd:", "rainbow:"})
        {
            speech.input(prefix+"Hi", 1);
            text = "Hi";
            frame(1);
            frame(2);
            check(writes == 0);
            speech.reset();
        }
        text = "<col=123456>Hi</col>";
        frame(3);
        frame(4);
        check(!speech.isPaused() && writes == 0);
        text = "Hello";
        frame(5);
        check(writes == 1 && text.equals("<col=b69bd9>Hello</col>"));
        frame(5);
        frame(6);
        check(writes == 1 && text.equals("<col=b69bd9>Hello</col>"));
        text = "<col=ff0000>Hello</col>";
        frame(7);
        frame(8);
        check(!speech.isPaused() && writes == 1);
        text = "World";
        frame(9);
        frame(9);
        check(writes == 2);
        text = "World";
        frame(10);
        check(speech.isPaused() && writes == 2);
        frame(12);
        check(speech.isPaused());
        frame(13);
        frame(13);
        check(!speech.isPaused() && writes == 2 && text.equals("World"));
        text = "Recovered";
        frame(14);
        frame(14);
        speech.reset();
        check(text.equals("Recovered") && writes == 4);
        frame(13);
        frame(14);
        text = "<col=123456>World</col>";
        speech.reset();
        check(text.startsWith("<col=123456>") && writes == 5);
        speech.observe(player, "One", false, 15);
        text = "<col=111111>One</col>";
        frame(15);
        speech.observe(player, "Two", false, 70);
        text = "<col=111111>Two</col>";
        frame(70);
        check(!speech.isPaused());
        speech.observe(player, "Three", false, 71);
        text = "<col=111111>Three</col>";
        frame(71);
        check(!speech.isPaused() && writes == 5);
        text = "Back to plain";
        frame(72);
        check(text.equals("<col=b69bd9>Back to plain</col>"));
        speech.reset();
        text = "Expired";
        frame(72);
        frame(73);
        cycles = 0;
        speech.reset();
        check(writes == 8);
    }

    private void priority()
    {
        EventBus bus = new EventBus();
        BeforeRender event = new BeforeRender();
        EventBus.Subscriber ours = bus.register(BeforeRender.class, e -> frame(1),
            NeutralLabelsPlugin.SPEECH_PRIORITY);
        Object formatter = new Object()
        {
            @Subscribe
            public void onBeforeRender(BeforeRender e)
            {
                text = "<col=abcdef>Hi</col>";
            }
        };
        bus.register(formatter);
        text = "Hi";
        speech.observe(player, text, true, 1);
        bus.post(event);
        check(writes == 0 && text.equals("<col=abcdef>Hi</col>"));
        bus.unregister(formatter);
        text = "Plain";
        bus.post(event);
        check(writes == 1 && text.equals("<col=b69bd9>Plain</col>"));
        bus.unregister(ours);
        text = "Off";
        bus.post(event);
        check(writes == 1 && text.equals("Off"));
    }

    private void firstRender()
    {
        text = "Merry Christmas <lt>3";
        speech.observe(player, text, true, 1);
        frame(1);
        check(text.equals("<col=b69bd9>Merry Christmas <lt>3</col>"));
        frame(1);
        check(writes == 1);
        text = "Another player";
        speech.visit(player, false, 2, 0xffffff);
        speech.finish();
        check(text.equals("<col=ffffff>Another player</col>"));
        speech.observe(player, "Already handled", false, 3);
        text = "<col=123456>Already handled</col>";
        speech.visit(player, false, 3, 0xffffff);
        speech.finish();
        check(text.equals("<col=123456>Already handled</col>") && writes == 2);
    }

    private void hearts()
    {
        for (String ending : new String[]{"<3", "<lt>3", "<3 <3", "<lt>3 <lt>3", "3>", "3<gt>"})
        {
            String original = "Merry Christmas " + ending;
            speech.input(original, 1);
            text = original;
            frame(1);
            String escaped = ending.replace("<3", "<lt>3").replace("3>", "3<gt>");
            check(text.equals("<col=b69bd9>Merry Christmas " + escaped + "</col>"));
            speech.reset();
            check(original.equals(text));
        }
        for (String tag : new String[]{"<col=00ff00>", "</col>", "<img=1>", "<shad>", "<u>"})
            check(Overhead.styled("Hi " + tag + " <lt>3"));
    }

    private static void check(boolean condition)
    {
        if (!condition) throw new AssertionError("overhead chat");
    }

    static void run()
    {
        new OverheadTests().priority();
        new OverheadTests().firstRender();
        new OverheadTests().test();
        new OverheadTests().hearts();
        System.out.println("Overhead chat scenarios passed");
    }
}
