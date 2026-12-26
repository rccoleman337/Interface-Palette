package neutral;

import com.google.inject.Provides;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.KeyCode;
import net.runelite.api.events.BeforeMenuRender;
import net.runelite.api.events.MenuOpened;
import net.runelite.client.input.KeyManager;
import net.runelite.client.util.HotkeyListener;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.api.Client;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.PostMenuSort;
import net.runelite.client.events.ConfigChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.GameState;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(name="Interface Palette", description="Recolor interface text, quests, diaries, combat achievements, collection logs, progress bars, menus and tooltips")
public class NeutralLabelsPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private EventBus eventBus;
    static final float SPEECH_PRIORITY = -100f;
    private EventBus.Subscriber speechRenderer;
    @Inject private ClientThread clientThread;
    @Inject private net.runelite.client.ui.overlay.OverlayManager overlays;
    @Inject private net.runelite.client.ui.overlay.tooltip.TooltipManager tooltips;
    private HoverHeadings headings;
    @Inject private NeutralConfig config;
    @Inject private ConfigManager manager;
    @Inject private ClientToolbar toolbar;
    @Inject private ColorPickerManager colors;
    @Inject private KeyManager keys;
    private final MenuHover menuHover = new MenuHover();
    private volatile boolean suspended;
    private RuneliteColorPicker individualDialog;
    private final HotkeyListener shortcut = new HotkeyListener(() -> config.toggle())
    {
        @Override public void hotkeyPressed()
        {
            clientThread.invoke(() -> {
                if (palette == null) return;
                suspended = !suspended;
                if (suspended) restoreAll();
                SwingUtilities.invokeLater(() -> {
                    if (panel != null) panel.setSuspended(suspended);
                });
            });
        }
    };
    private PalettePanel panel;
    private NavigationButton button;
    private final Labels labels = new Labels();
    private final Menus menus = new Menus();
    private volatile Palette palette;
    private final Overhead speech = new Overhead();

    @Subscribe
    public void onChatboxInput(net.runelite.client.events.ChatboxInput e)
    {
        if (!suspended && e.getChatType() == 0 && config.overheadEnabled())
            speech.input(e.getValue(), client.getTickCount());
    }

    @Subscribe(priority = 100)
    public void onOverheadTextChanged(net.runelite.api.events.OverheadTextChanged e)
    {
        if (!suspended && config.overheadEnabled() && e.getActor() instanceof net.runelite.api.Player)
            speech.observe((net.runelite.api.Player)e.getActor(), e.getOverheadText(),
                e.getActor() == client.getLocalPlayer(), client.getTickCount());
    }

    private void visitPlayers(net.runelite.api.WorldView world, int tick, int rgb)
    {
        if (world == null) return;
        net.runelite.api.Player self = client.getLocalPlayer();
        for (net.runelite.api.Player p : world.players())
            speech.visit(p, p == self, tick, rgb);
    }

    @Override
    protected void startUp()
    {
        TooltipUpgrade.run(manager);
        palette = Palette.read(config);
        suspended = false;
        keys.registerKeyListener(shortcut);
        headings = new HoverHeadings(tooltips, () -> {
            Palette current = palette;
            return suspended ? null : current;
        });
        overlays.add(headings);
        speechRenderer = eventBus.register(BeforeRender.class, this::renderSpeech, SPEECH_PRIORITY);
        SwingUtilities.invokeLater(this::syncPanel);
    }

    private void syncPanel()
    {
        if (palette == null || !config.sidebar())
        {
            if (button != null)
            {
                toolbar.removeNavigation(button);
                panel.close();
                panel = null;
                button = null;
            }
        }
        else if (button == null)
        {
            panel = new PalettePanel(config, (key, value) ->
                manager.setConfiguration("neutralLabels", key, value), colors, () -> {
                    closeIndividual();
                    manager.setDefaultConfiguration(config, true);
                    manager.unsetConfiguration("neutralLabels", "assignments");
                    manager.unsetConfiguration("neutralLabels", "questStatus");
                    suspended = false;
                    palette = Palette.read(config);
                    SwingUtilities.invokeLater(this::syncPanel);
                });
            panel.setSuspended(suspended);
            button = NavigationButton.builder().id("neutral-labels").tooltip("Interface Palette")
                .priority(8).icon(PalettePanel.icon()).panel(panel).build();
            toolbar.addNavigation(button);
        }
        else { panel.setSuspended(suspended); panel.refresh(); }
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (palette != null && "neutralLabels".equals(event.getGroup()))
        {
            if ("toggle".equals(event.getKey())) suspended = false;
            if ("overheadEnabled".equals(event.getKey()) || "overhead".equals(event.getKey()))
                clientThread.invoke(speech::reset);
            palette = Palette.read(config);
            SwingUtilities.invokeLater(this::syncPanel);
        }
    }

    @Subscribe(priority = -100)
    public void onPostMenuSort(PostMenuSort event)
    {
        Palette current = palette;
        if (!suspended && current != null && client.getGameState() == GameState.LOGGED_IN)
        {
            menus.update(client.getMenu().getMenuEntries(), current);
        }
    }

    @Subscribe(priority = -100)
    public void onMenuOpened(MenuOpened e)
    {
        Palette current = palette;
        if (current == null || suspended || !config.individual() || !client.isKeyPressed(KeyCode.KC_SHIFT)) return;
        Assignments.add(client.getMenu(), e.getMenuEntries(), current, (id, color) ->
            SwingUtilities.invokeLater(() -> chooseIndividual(id, color)));
    }

    private void closeIndividual()
    {
        RuneliteColorPicker old = individualDialog;
        individualDialog = null;
        if (old != null) old.dispose();
    }

    private void chooseIndividual(String id, int color)
    {
        if (palette == null || suspended || !config.individual()) return;
        closeIndividual();
        if (color < 0)
        {
            manager.setConfiguration("neutralLabels", "assignments", Assignments.save(config.assignments(), id, -1));
            return;
        }
        RuneliteColorPicker dialog = colors.create(client, new java.awt.Color(color), "Recolor Menu Name", true);
        individualDialog = dialog;
        dialog.setOnClose(selected -> {
            if (individualDialog != dialog) return;
            individualDialog = null;
            if (selected != null && palette != null && !suspended && config.individual())
                manager.setConfiguration("neutralLabels", "assignments",
                    Assignments.save(config.assignments(), id, selected.getRGB() & 0xffffff));
        });
        dialog.setVisible(true);
    }

    @Subscribe(priority = -100)
    public void onBeforeMenuRender(BeforeMenuRender e)
    {
        Palette current = palette;
        if (current != null && !suspended) menuHover.paint(client, e, current.hover, current.orange);
    }

    @Provides
    NeutralConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(NeutralConfig.class);
    }

    // Give ordinary BeforeRender subscribers first choice without delaying a frame.
    private void renderSpeech(BeforeRender event)
    {
        if (!suspended && palette != null && client.getGameState() == GameState.LOGGED_IN)
        {
            speech.advance(client.getTickCount());
            if (!speech.isPaused() && config.overheadEnabled())
            {
                net.runelite.api.WorldView world = client.getTopLevelWorldView();
                int tick = client.getTickCount();
                int rgb = config.overhead().getRGB();
                visitPlayers(world, tick, rgb);
                if (world != null)
                    for (net.runelite.api.WorldView sub : world.worldViews()) visitPlayers(sub, tick, rgb);
                speech.finish();
            }
        }
    }

    @Subscribe(priority = -100)
    public void onBeforeRender(BeforeRender event)
    {
        Palette current = palette;
        if (!suspended && current != null && client.getGameState() == GameState.LOGGED_IN)
        {
            // An open menu can outlive its last PostMenuSort. Refresh once per palette change.
            if (menus.needsRefresh(current) && client.isMenuOpen())
                menus.update(client.getMenu().getMenuEntries(), current);
            if (current.full >= 0 || current.offline >= 0) labels.status.read(client);
            if (current.locked >= 0) labels.status.readMusic(client);
            if (current.questNew >= 0) labels.status.readQuests(client);
            if (current.inactive()) labels.restore();
            else labels.update(client.getWidgetRoots(), current, client);
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() != GameState.LOGGED_IN)
        {
            speech.reset();
            menus.clear();
            labels.restore();
        }
    }

    @Override
    protected void shutDown()
    {
        keys.unregisterKeyListener(shortcut);
        if (headings != null) overlays.remove(headings);
        headings = null;
        SwingUtilities.invokeLater(this::closeIndividual);
        palette = null;
        if (speechRenderer != null)
        {
            eventBus.unregister(speechRenderer);
            speechRenderer = null;
        }
        SwingUtilities.invokeLater(this::syncPanel);
        clientThread.invoke(this::restoreAll);
    }

    private void restoreAll()
    {
        speech.reset();
        labels.restore();
        if (client.getGameState() == GameState.LOGGED_IN)
            menus.restore(client.getMenu().getMenuEntries());
        else menus.clear();
    }
}
