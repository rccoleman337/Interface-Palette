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

    PalettePanel(NeutralConfig c, BiConsumer<String, Object> write, ColorPickerManager picker, Runnable reset)
    {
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
        row("Tooltips", "tips", 0xffffa0, c::tipsEnabled, c::tips, "Change pale tooltip backgrounds. Use a light color for dark text.");
        JLabel percent = new JLabel();
        percent.setForeground(Color.WHITE);
        add(percent);
        JSlider opacity = new JSlider(0, 100, c.opacity());
        opacity.setOpaque(false);
        opacity.setToolTipText("Adjust the background only. Text stays visible.");
        opacity.getAccessibleContext().setAccessibleName("Tooltip opacity");
        opacity.addChangeListener(e -> {
            percent.setText("Tooltip opacity   " + opacity.getValue() + "%");
            if (!opacity.getValueIsAdjusting() && opacity.getValue() != c.opacity())
                write.accept("opacity", opacity.getValue());
        });
        readers.add(() -> {
            opacity.setEnabled(c.tipsEnabled());
            if (!opacity.getValueIsAdjusting()) opacity.setValue(c.opacity());
            percent.setText("Tooltip opacity   " + opacity.getValue() + "%");
        });
        add(opacity);
        add(new JSeparator());
        row("Bank override", "bank", 0xff981f, c::bankEnabled, c::bank, "Choose a separate color for bank labels, tag titles and the divider.");
        finishSection(elements);
        JButton options = heading("Options", "Manage the sidebar icon and quest progress colors.");
        option("Sidebar icon", "sidebar", c::sidebar, "Show this panel in the sidebar. Re-enable it from the plugin settings gear.");
        option("Vanilla quest list colors", "questStatus", c::questStatus, "Keep progress colors in quest and diary lists. Journal pages still use your palette.");
        finishSection(options);
        add(new JSeparator());
        JButton defaults = new JButton("Reset to defaults");
        defaults.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Reset all Interface Palette settings?", "Interface Palette",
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
        row.add(button, BorderLayout.EAST);
        readers.add(() -> {
            check.setSelected(enabled.getAsBoolean());
            name.setForeground(check.isSelected() ? Color.WHITE : new Color(176, 176, 176));
            display(button, value.get());
        });
        add(row);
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
