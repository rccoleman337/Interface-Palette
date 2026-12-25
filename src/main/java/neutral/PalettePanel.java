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
        JButton elements = heading("Interface Elements", "Change matching interface text, menu names and chat filters. Messages keep their colors.");
        row("Orange", "text", 0xff981f, c::textEnabled, c::text, "Labels, items and bank divider");
        row("Yellow", "yellow", 0xffff00, c::yellowEnabled, c::yellow, "Skills, NPC names, chat filters and journals");
        row("Cyan", "cyan", 0xffff, c::cyanEnabled, c::cyan, "Objects and cyan labels");
        row("Blue", "blue", 0x527aff, c::blueEnabled, c::blue, "Blue labels and journal links");
        row("Green", "green", 0x00ff00, c::greenEnabled, c::green, "Also changes progress indicators and spell names");
        row("Red", "red", 0xff0000, c::redEnabled, c::red, "Also changes warnings and unmet requirements");
        add(new JSeparator());
        row("Menu Hover", "hover", 0xffff00, c::hoverEnabled, c::hover, "Highlight actions in the standard right-click menu.");
        row("Overhead Chat", "overhead", 0xffff00, c::overheadEnabled, c::overhead, "Color plain player speech above characters");
        row("Tooltips", "tips", 0xffffa0, c::tipsEnabled, c::tips, "Change pale tooltip backgrounds. Use a light color for dark text.");
        JLabel percent = new JLabel();
        percent.setForeground(Color.WHITE);
        add(percent);
        JSlider opacity = new JSlider(0, 100, c.opacity());
        opacity.setOpaque(false);
        opacity.setToolTipText("Adjust the background only. Text stays visible.");
        opacity.getAccessibleContext().setAccessibleName("Tooltip Opacity");
        opacity.addChangeListener(e -> {
            percent.setText("Tooltip Opacity   " + opacity.getValue() + "%");
            if (!opacity.getValueIsAdjusting() && opacity.getValue() != c.opacity())
                write.accept("opacity", opacity.getValue());
        });
        readers.add(() -> {
            opacity.setEnabled(c.tipsEnabled());
            if (!opacity.getValueIsAdjusting()) opacity.setValue(c.opacity());
            percent.setText("Tooltip Opacity   " + opacity.getValue() + "%");
        });
        add(opacity);
        add(new JSeparator());
        row("Bank Override", "bank", 0xff981f, c::bankEnabled, c::bank, "Choose a separate color for bank labels, tag titles and the divider.");
        finishSection(elements);
        JButton status = heading("Status Indicators", "Unchecked categories keep their original colors.");
        option("Resource Orbs", "orbs", c::orbs, "HP, prayer, run and special attack numbers at or above full. Lower values keep game colors.");
        subordinate("Full / Boosted", "full", c::full, c::orbs);
        add(new JSeparator());
        option("Friends List", "friends", c::friends, "Only friend availability text");
        subordinate("Offline", "offline", c::offline, c::friends);
        subordinate("Different World", "otherWorld", c::otherWorld, c::friends);
        subordinate("Same World", "sameWorld", c::sameWorld, c::friends);
        add(new JSeparator());
        option("Achievement Diaries", "diaries", c::diaries, "Match area names and task counts by progress. Bars keep game colors.");
        subordinate("Not Started", "diaryNew", c::diaryNew, c::diaries);
        subordinate("In Progress", "diaryActive", c::diaryActive, c::diaries);
        subordinate("Completed", "diaryDone", c::diaryDone, c::diaries);
        finishSection(status);
        JButton options = heading("Options", "Sidebar, individual colors and shortcut.");
        option("Sidebar Icon", "sidebar", c::sidebar, "Show this panel in the sidebar. Re-enable it from the plugin settings gear.");
        option("Individual Recoloring", "individual", c::individual, "Shift + right-click an item, NPC or object to assign or reset its menu color.");
        shortcut(c);
        finishSection(options);
        suspendedMessage.setForeground(new Color(0xcdb2fb));
        suspendedMessage.setToolTipText("Use Toggle Plugin again to restore your palette.");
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

    private JButton heading(String title, String hint)
    {
        JButton header = new JButton("\u25be  " + title);
        header.setBackground(new Color(56, 56, 56));
        header.setForeground(Color.WHITE);
        header.setContentAreaFilled(false);
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setToolTipText(hint);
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
        check.setToolTipText(hint);
        check.setOpaque(false);
        check.setForeground(Color.WHITE);
        check.addActionListener(e -> write.accept(key, check.isSelected()));
        readers.add(() -> check.setSelected(enabled.getAsBoolean()));
        add(check);
    }

    private void subordinate(String title, String key, Supplier<Color> value, BooleanSupplier enabled)
    {
        JPanel row = new JPanel(new BorderLayout(3, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(2, 21, 2, 0));
        JLabel label = new JLabel(title);
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 12f));
        row.add(label, BorderLayout.CENTER);
        ColorJButton button = colorButton(title, key, value, title);
        row.add(button, BorderLayout.EAST);
        readers.add(() -> {
            row.setVisible(enabled.getAsBoolean());
            display(button, value.get());
        });
        add(row);
    }

    private void shortcut(NeutralConfig c)
    {
        JPanel row = new JPanel(new BorderLayout(3, 0));
        row.setOpaque(false);
        JLabel name = new JLabel("Toggle Plugin");
        name.setForeground(Color.WHITE);
        row.add(name, BorderLayout.CENTER);
        JButton key = new JButton();
        key.setMargin(new Insets(3, 3, 3, 3));
        key.setPreferredSize(new Dimension(94, 24));
        key.setFocusable(true);
        key.setToolTipText("Click and press a shortcut. Escape clears it. Toggles all palette changes.");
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

    private void row(String title, String key, int rgb, BooleanSupplier enabled, Supplier<Color> value, String hint)
    {
        JPanel row = new JPanel(new BorderLayout(3, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        JCheckBox check = new JCheckBox();
        check.setOpaque(false);
        check.setToolTipText(hint);
        check.getAccessibleContext().setAccessibleName("Replace " + title);
        check.addActionListener(e -> write.accept(key + "Enabled", check.isSelected()));
        row.add(check, BorderLayout.WEST);
        BufferedImage dot = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dot.createGraphics();
        g.setColor(new Color(rgb));
        g.fillRoundRect(0, 0, 10, 10, 4, 4);
        g.dispose();
        JLabel name = new JLabel(title, new ImageIcon(dot), SwingConstants.LEFT);
        name.setFont(name.getFont().deriveFont(Font.PLAIN, 12f));
        name.setToolTipText(hint);
        name.setLabelFor(check);
        row.add(name, BorderLayout.CENTER);
        ColorJButton button = colorButton(title, key, value, hint);
        row.add(button, BorderLayout.EAST);
        readers.add(() -> {
            check.setSelected(enabled.getAsBoolean());
            name.setForeground(check.isSelected() ? Color.WHITE : new Color(176, 176, 176));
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
        button.setToolTipText(hint);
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
