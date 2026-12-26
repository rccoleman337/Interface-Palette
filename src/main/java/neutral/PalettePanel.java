package neutral;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.swing.*;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.ColorJButton;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;

/** Compact editor. The standard settings page and this panel share all keys. */
final class PalettePanel extends PluginPanel
{
    private final List<Runnable> readers = new ArrayList<>();
    private final BiConsumer<String, Object> write;
    private final ColorPickerManager picker;
    private RuneliteColorPicker active;
    private boolean disposed;
    private final JLabel suspendedMessage = new JLabel("Colors Paused");

    void setSuspended(boolean value)
    {
        suspendedMessage.setVisible(value);
        revalidate();
        repaint();
    }

    PalettePanel(NeutralConfig c, BiConsumer<String, Object> write, ColorPickerManager picker, Runnable reset)
    {
        // The stock grid reserves space for invisible rows. Lay out only visible controls.
        setLayout(new GridLayout(0, 1) {
            @Override public Dimension preferredLayoutSize(Container parent)
            {
                Insets border = parent.getInsets();
                int height = border.top + border.bottom;
                int width = 0;
                for (Component child : parent.getComponents())
                {
                    if (!child.isVisible()) continue;
                    Dimension size = child.getPreferredSize();
                    width = Math.max(width, size.width);
                    height += size.height + 3;
                }
                return new Dimension(width + border.left + border.right, height);
            }

            @Override public Dimension minimumLayoutSize(Container parent) { return preferredLayoutSize(parent); }

            @Override public void layoutContainer(Container parent)
            {
                Insets border = parent.getInsets();
                int top = border.top;
                for (Component child : parent.getComponents())
                {
                    if (!child.isVisible()) continue;
                    int height = child.getPreferredSize().height;
                    child.setBounds(border.left, top, parent.getWidth() - border.left - border.right, height);
                    top += height + 3;
                }
            }
        });
        this.write = write;
        this.picker = picker;
        JButton elements = heading("Text Colors", Help.ELEMENTS_SECTION);
        row("Orange", "text", 0xff981f, c::textEnabled, c::text, Help.TEXT_ENABLED, Help.TEXT);
        row("Yellow", "yellow", 0xffff00, c::yellowEnabled, c::yellow, Help.YELLOW_ENABLED, Help.YELLOW);
        row("Cyan", "cyan", 0xffff, c::cyanEnabled, c::cyan, Help.CYAN_ENABLED, Help.CYAN);
        row("Blue", "blue", 0x527aff, c::blueEnabled, c::blue, Help.BLUE_ENABLED, Help.BLUE);
        row("Green", "green", 0x00ff00, c::greenEnabled, c::green, Help.GREEN_ENABLED, Help.GREEN);
        row("Red", "red", 0xff0000, c::redEnabled, c::red, Help.RED_ENABLED, Help.RED);
        finishSection(elements);
        JButton tooltips = heading("Tooltips", Help.TOOLTIPS_SECTION);
        tooltip("Spellbook", "spellTip", Help.SPELL_TIP_ENABLED,
            c::spellTipEnabled, c::spellTipBackground, c::spellTipText, c::spellTipOpacity);
        add(new JSeparator());
        tooltip("Prayerbook", "prayerTip", Help.PRAYER_TIP_ENABLED,
            c::prayerTipEnabled, c::prayerTipBackground, c::prayerTipText, c::prayerTipOpacity);
        add(new JSeparator());
        tooltip("Others", "otherTip", Help.OTHER_TIP_ENABLED,
            c::otherTipEnabled, c::otherTipBackground, c::otherTipText, c::otherTipOpacity);
        finishSection(tooltips);
        JButton status = heading("Status Indicators", Help.STATUS_SECTION);
        option("Orbs", "orbs", c::orbs, Help.ORBS);
        subordinate("Full / Boosted", "full", c::full, c::orbs, Help.FULL);
        add(new JSeparator());
        option("Player Status", "friends", c::friends, Help.FRIENDS);
        subordinate("Offline", "offline", c::offline, c::friends, Help.OFFLINE);
        subordinate("Different World", "otherWorld", c::otherWorld, c::friends, Help.OTHER_WORLD);
        subordinate("Same World", "sameWorld", c::sameWorld, c::friends, Help.SAME_WORLD);
        add(new JSeparator());
        option("Achievement Diaries", "diaries", c::diaries, Help.DIARIES);
        subordinate("Not Started", "diaryNew", c::diaryNew, c::diaries, Help.NOT_STARTED);
        subordinate("In Progress", "diaryActive", c::diaryActive, c::diaries, Help.IN_PROGRESS);
        subordinate("Completed", "diaryDone", c::diaryDone, c::diaries, Help.COMPLETED);
        add(new JSeparator());
        option("Quest List", "quests", c::quests, Help.QUESTS);
        subordinate("Not Started", "questNew", c::questNew, c::quests, Help.NOT_STARTED);
        subordinate("In Progress", "questActive", c::questActive, c::quests, Help.IN_PROGRESS);
        subordinate("Completed", "questDone", c::questDone, c::quests, Help.COMPLETED);
        add(new JSeparator());
        option("Collection Log", "collection", c::collection, Help.COLLECTION);
        subordinate("Not Started", "collectionNew", c::collectionNew, c::collection, Help.NOT_STARTED);
        subordinate("In Progress", "collectionActive", c::collectionActive, c::collection, Help.MILESTONE);
        subordinate("Completed", "collectionDone", c::collectionDone, c::collection, Help.COMPLETED);
        add(new JSeparator());
        option("Combat Achievements", "combat", c::combat, Help.COMBAT);
        subordinate("Not Started", "combatNew", c::combatNew, c::combat, Help.NOT_STARTED);
        subordinate("In Progress", "combatActive", c::combatActive, c::combat, Help.MILESTONE);
        subordinate("Completed", "combatDone", c::combatDone, c::combat, Help.COMPLETED);
        add(new JSeparator());
        option("Music Player", "music", c::music, Help.MUSIC);
        subordinate("Locked", "locked", c::locked, c::music, Help.LOCKED);
        subordinate("Unlocked", "unlocked", c::unlocked, c::music, Help.UNLOCKED);
        subordinate("Playing", "playing", c::playing, c::music, Help.PLAYING);
        finishSection(status);
        JButton options = heading("Options", Help.OPTIONS_SECTION);
        option("Sidebar Icon", "sidebar", c::sidebar, Help.SIDEBAR);
        option("Individual Recoloring", "individual", c::individual, Help.INDIVIDUAL);
        add(new JSeparator());
        row("Bank Override", "bank", 0xff981f, c::bankEnabled, c::bank, Help.BANK_ENABLED, Help.BANK);
        row("Menu Hover", "hover", 0xffff00, c::hoverEnabled, c::hover, Help.HOVER_ENABLED, Help.HOVER);
        row("Overhead Chat", "overhead", 0xffff00, c::overheadEnabled, c::overhead, Help.OVERHEAD_ENABLED, Help.OVERHEAD);
        shortcut(c);
        finishSection(options);
        suspendedMessage.setForeground(new Color(0xcdb2fb));
        suspendedMessage.setToolTipText(help("Use Toggle Plugin to resume your colors."));
        suspendedMessage.setVisible(false);
        add(suspendedMessage);
        add(new JSeparator());
        JButton defaults = new JButton("Reset to Defaults");
        defaults.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Reset all settings and clear individual colors?", "Interface Palette",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            {
                RuneliteColorPicker old = active;
                active = null;
                if (old != null) old.dispose();
                reset.run();
                refresh();
            }
        });
        add(defaults);
        refresh();
    }

    private void tooltip(String title, String prefix, String hint, BooleanSupplier enabled,
        Supplier<Color> background, Supplier<Color> text, java.util.function.IntSupplier value)
    {
        option(title, prefix + "Enabled", enabled, hint);
        subordinate("Background", prefix + "Background", background, enabled, Help.BACKGROUND);
        subordinate("Text", prefix + "Text", text, enabled, Help.LETTERS);
        String key = prefix + "Opacity";
        JLabel percent = new JLabel();
        percent.setForeground(Color.WHITE);
        percent.setBorder(BorderFactory.createEmptyBorder(0, 21, 0, 0));
        add(percent);
        JSlider opacity = new JSlider(0, 100, value.getAsInt());
        opacity.setOpaque(false);
        opacity.setBorder(BorderFactory.createEmptyBorder(0, 21, 0, 0));
        percent.setToolTipText(help(Help.OPACITY));
        opacity.setToolTipText(help(Help.OPACITY));
        opacity.getAccessibleContext().setAccessibleName(title + " opacity");
        opacity.addChangeListener(e -> {
            percent.setText("Opacity   " + opacity.getValue() + "%");
            if (!opacity.getValueIsAdjusting() && opacity.getValue() != value.getAsInt())
                write.accept(key, opacity.getValue());
        });
        readers.add(() -> {
            percent.setVisible(enabled.getAsBoolean());
            opacity.setVisible(enabled.getAsBoolean());
            if (!opacity.getValueIsAdjusting()) opacity.setValue(value.getAsInt());
            percent.setText("Opacity   " + opacity.getValue() + "%");
        });
        add(opacity);
    }

    private static String help(String text)
    {
        if (text.length() <= 26) return text;
        int split = text.lastIndexOf(' ', text.length() / 2 + 3);
        return split < 0 ? text : "<html>" + text.substring(0, split) + "<br>"
            + text.substring(split + 1) + "</html>";
    }

    private JButton heading(String title, String hint)
    {
        JButton header = new JButton("\u25be  " + title);
        header.setBackground(new Color(56, 56, 56));
        header.setForeground(Color.WHITE);
        header.setContentAreaFilled(false);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setToolTipText(help(hint));
        header.setMargin(new Insets(4, 4, 4, 4));
        header.getAccessibleContext().setAccessibleName(title);
        add(header);
        return header;
    }

    private void finishSection(JButton header)
    {
        List<Component> rows = new ArrayList<>();
        for (int i = getComponentZOrder(header) + 1; i < getComponentCount(); i++) rows.add(getComponent(i));
        header.addActionListener(event -> {
            boolean collapse = rows.get(0).getParent() == this;
            int index = getComponentZOrder(header) + 1;
            for (Component row : rows)
            {
                if (collapse) remove(row);
                else add(row, index++);
            }
            header.setText((collapse ? "\u25b8  " : "\u25be  ") + header.getAccessibleContext().getAccessibleName());
            revalidate();
            repaint();
        });
    }

    private void option(String title, String key, BooleanSupplier enabled, String hint)
    {
        JCheckBox check = new JCheckBox(title);
        check.setToolTipText(help(hint));
        check.setOpaque(false);
        check.setForeground(Color.WHITE);
        check.addActionListener(e -> write.accept(key, check.isSelected()));
        readers.add(() -> check.setSelected(enabled.getAsBoolean()));
        add(check);
    }

    private void subordinate(String title, String key, Supplier<Color> value, BooleanSupplier enabled, String hint)
    {
        JPanel row = new JPanel(new BorderLayout(2, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(2, 21, 2, 0));
        JLabel label = new JLabel(title);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 16f));
        row.add(label, BorderLayout.CENTER);
        label.setToolTipText(help(hint));
        ColorJButton button = colorButton(title, key, value, hint);
        row.add(button, BorderLayout.EAST);
        readers.add(() -> {
            row.setVisible(enabled.getAsBoolean());
            display(button, value.get());
        });
        add(row);
    }

    private void shortcut(NeutralConfig c)
    {
        JPanel row = new JPanel(new BorderLayout(2, 0));
        row.setOpaque(false);
        JLabel name = new JLabel("Toggle Plugin");
        name.setForeground(Color.WHITE);
        row.add(name, BorderLayout.CENTER);
        JButton key = new JButton();
        key.setMargin(new Insets(3, 3, 3, 3));
        key.setPreferredSize(new Dimension(94, 24));
        key.setFocusable(true);
        name.setToolTipText(help(Help.TOGGLE));
        key.setToolTipText(help("Press a shortcut. Escape clears it."));
        key.getAccessibleContext().setAccessibleName("Toggle Plugin");
        Runnable refreshKey = () -> key.setText(c.toggle().equals(net.runelite.client.config.Keybind.NOT_SET)
            ? "Not Set" : c.toggle().toString());
        key.addActionListener(e -> { key.requestFocusInWindow(); key.setText("Press Key"); });
        key.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) { refreshKey.run(); }
        });
        key.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e)
            {
                if (!key.getText().equals("Press Key")) return;
                e.consume();
                int code = e.getKeyCode();
                if (code == 16 || code == 17 || code == 18 || code == 157 || code == 65406) return;
                write.accept("toggle", code == java.awt.event.KeyEvent.VK_ESCAPE
                    ? net.runelite.client.config.Keybind.NOT_SET : new net.runelite.client.config.Keybind(e));
                refreshKey.run();
            }
        });
        readers.add(refreshKey);
        row.add(key, BorderLayout.EAST);
        add(row);
    }

    // Keep full-size labels wherever they fit, including after a sidebar resize.
    private static final class SwatchLabel extends JLabel
    {
        private final Font regular;

        SwatchLabel(String title, ImageIcon swatch)
        {
            super(title, swatch, SwingConstants.LEFT);
            regular = getFont().deriveFont(Font.PLAIN, 16f);
            setFont(regular);
            setIconTextGap(3);
        }

        @Override public void setBounds(int x, int y, int width, int height)
        {
            if (width > 0 && regular != null && getWidth() != width)
            {
                int room = width - getIcon().getIconWidth() - getIconTextGap();
                Font fit = regular;
                while (fit.getSize() > 14 && getFontMetrics(fit).stringWidth(getText()) > room)
                    fit = fit.deriveFont(fit.getSize2D() - 1);
                if (!fit.equals(getFont())) setFont(fit);
            }
            super.setBounds(x, y, width, height);
        }
    }

    private void row(String title, String key, int rgb, BooleanSupplier enabled, Supplier<Color> value, String hint, String colorHint)
    {
        ColorJButton button = colorButton(title, key, value, colorHint);
        Font normalFont = button.getFont();
        JPanel row = new JPanel(new BorderLayout(2, 0))
        {
            @Override public void doLayout()
            {
                boolean narrow = getWidth() < 190;
                if (button.getPreferredSize().width != (narrow ? 58 : 68))
                {
                    button.setFont(narrow ? new Font(Font.MONOSPACED, Font.PLAIN, 12) : normalFont);
                    button.setPreferredSize(new Dimension(narrow ? 58 : 68, 24));
                }
                super.doLayout();
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        JCheckBox check = new JCheckBox();
        check.setOpaque(false);
        check.setToolTipText(help(hint));
        check.getAccessibleContext().setAccessibleName("Replace " + title);
        check.addActionListener(e -> write.accept(key + "Enabled", check.isSelected()));
        check.setMargin(new Insets(0, 0, 0, 0));
        row.add(check, BorderLayout.WEST);
        BufferedImage dot = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dot.createGraphics();
        g.setColor(new Color(rgb));
        g.fillRect(0, 0, 10, 10);
        g.dispose();
        JLabel name = new SwatchLabel(title, new ImageIcon(dot));
        name.setToolTipText(help(hint));
        name.setLabelFor(check);
        row.add(name, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        readers.add(() -> {
            check.setSelected(enabled.getAsBoolean());
            name.setForeground(check.isSelected() ? Color.WHITE : new Color(196, 196, 196));
            display(button, value.get());
        });
        add(row);
    }

    private ColorJButton colorButton(String title, String key, Supplier<Color> value, String hint)
    {
        ColorJButton button = new ColorJButton("", value.get());
        button.setPreferredSize(new Dimension(68, 24));
        button.setMargin(new Insets(0, 1, 0, 1));
        button.getAccessibleContext().setAccessibleName(title + " replacement color");
        button.setToolTipText(help(hint));
        button.addActionListener(e -> {
            if (disposed) return;
            RuneliteColorPicker dialog = picker.create(this, value.get(), title, true);
            active = dialog;
            dialog.setLocationRelativeTo(button);
            dialog.setOnColorChange(color -> display(button, color));
            dialog.setOnClose(color -> {
                if (!disposed && active == dialog)
                {
                    active = null;
                    write.accept(key, color);
                    refresh();
                }
            });
            dialog.setVisible(true);
        });
        return button;
    }

    private static void display(ColorJButton button, Color color)
    {
        button.setColor(color);
        button.repaint();
        button.setText(String.format("#%06X", color.getRGB() & 0xffffff));
    }

    void refresh()
    {
        readers.forEach(Runnable::run);
        revalidate();
        repaint();
    }

    void close()
    {
        disposed = true;
        if (active != null) active.dispose();
        active = null;
    }

    static BufferedImage icon()
    {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        for (int i = 0; i < 3; i++)
        {
            g.setColor(new Color(new int[]{0xffffff, 0xbababa, 0x808080}[i]));
            g.fillRoundRect(1, 2 + i * 5, 14 - i * 3, 3, 2, 2);
        }
        g.dispose();
        return image;
    }
}
