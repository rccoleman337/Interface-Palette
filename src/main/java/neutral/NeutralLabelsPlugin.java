package neutral;

import com.google.inject.Provides;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.PostMenuSort;
import net.runelite.client.events.ConfigChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.GameState;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(name="Interface Palette", description="Customize interface text, chat tabs, bank labels and game tooltips")
public class NeutralLabelsPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private ClientThread clientThread;
    @Inject private NeutralConfig config;
    @Inject private ConfigManager manager;
    @Inject private ClientToolbar toolbar;
    @Inject private ColorPickerManager colors;
    private PalettePanel panel;
    private NavigationButton button;
    private final Widget[] titleOnly = new Widget[1];
    private final Labels labels = new Labels();
    private final Menus menus = new Menus();
    private volatile Palette palette;

    @Override
    protected void startUp()
    {
        palette = Palette.read(config);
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
                    manager.setDefaultConfiguration(config, true);
                    palette = Palette.read(config);
                    SwingUtilities.invokeLater(this::syncPanel);
                });
            button = NavigationButton.builder().id("neutral-labels").tooltip("Interface Palette")
                .priority(8).icon(PalettePanel.icon()).panel(panel).build();
            toolbar.addNavigation(button);
        }
        else panel.refresh();
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (palette != null && "neutralLabels".equals(event.getGroup()))
        {
            palette = Palette.read(config);
            SwingUtilities.invokeLater(this::syncPanel);
        }
    }

    @Subscribe(priority = -100)
    public void onPostMenuSort(PostMenuSort event)
    {
        Palette current = palette;
        if (current != null && client.getGameState() == GameState.LOGGED_IN)
        {
            menus.update(client.getMenu().getMenuEntries(), current);
        }
    }

    @Provides
    NeutralConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(NeutralConfig.class);
    }

    @Subscribe
    public void onBeforeRender(BeforeRender event)
    {
        Palette current = palette;
        if (current != null && client.getGameState() == GameState.LOGGED_IN)
        {
            // Bank Tags adds its own red span even when all palette switches are off.
            // Only inspect the title in that case, avoiding a full widget walk.
            if (current.inactive())
            {
                titleOnly[0] = client.getWidget(InterfaceID.Bankmain.TITLE);
                try { labels.update(titleOnly, current); }
                finally { titleOnly[0] = null; }
            }
            else labels.update(client.getWidgetRoots(), current);
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() != GameState.LOGGED_IN)
        {
            menus.clear();
            labels.restore();
        }
    }

    @Override
    protected void shutDown()
    {
        palette = null;
        SwingUtilities.invokeLater(this::syncPanel);
        clientThread.invoke(() -> {
            labels.restore();
            if (client.getGameState() == GameState.LOGGED_IN)
                menus.restore(client.getMenu().getMenuEntries());
            else menus.clear();
        });
    }
}
