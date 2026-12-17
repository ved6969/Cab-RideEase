package com.rideease.view.components;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Shared Swing styling and layout primitives. Use on the event dispatch thread. */
public final class Ui {
    public static final Color NAVY = new Color(0x101D2C);
    public static final Color MINT = new Color(0x68E6BE);
    public static final Color BRAND = new Color(0x00785F);
    private static final List<Color> LIGHT = palette(0xF3F6F8, 0xFFFFFF, 0x132537, 0x526477,
            0xD8E1E7, 0xDCF7ED, 0x00664F, 0xB33932);
    private static final List<Color> DARK = palette(0x101A26, 0x1C2A39, 0xF2F6FC, 0xB5C5D4,
            0x425365, 0x173E38, 0x77EDD0, 0xFFAB9F);
    private static List<Color> colors = LIGHT;

    private Ui() {}

    private static List<Color> palette(int... rgb) {
        return java.util.Arrays.stream(rgb).mapToObj(Color::new).toList();
    }

    public static Color page() { return colors.get(0); }
    public static Color surface() { return colors.get(1); }
    public static Color ink() { return colors.get(2); }
    public static Color muted() { return colors.get(3); }
    public static Color line() { return colors.get(4); }
    public static Color tint() { return colors.get(5); }
    public static Color accent() { return colors.get(6); }
    public static Color error() { return colors.get(7); }
    public static boolean dark() { return colors == DARK; }

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static void install() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        for (String key : List.of("Button", "Label", "TextField", "PasswordField", "Table",
                "TableHeader", "OptionPane", "ComboBox", "Spinner", "CheckBox", "TabbedPane")) {
            UIManager.put(key + ".font", font(14, false));
        }
        defaults();
    }

    private static void defaults() {
        for (String key : List.of("Panel", "TextField", "PasswordField", "Table", "ComboBox",
                "OptionPane", "Spinner", "Button", "Label", "CheckBox", "List", "Viewport", "TextArea")) {
            UIManager.put(key + ".background", surface());
            UIManager.put(key + ".foreground", ink());
        }
        UIManager.put("OptionPane.messageForeground", ink());
        UIManager.put("TextField.caretForeground", ink());
        UIManager.put("PasswordField.caretForeground", ink());
        UIManager.put("ComboBox.selectionBackground", BRAND);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
    }

    public static void toggle(Component root) {
        List<Color> old = colors;
        colors = dark() ? LIGHT : DARK;
        defaults();
        recolor(root, old);
        root.repaint();
    }

    public static void syncTheme(Component root) {
        recolor(root, dark() ? LIGHT : DARK);
    }

    private static void recolor(Component c, List<Color> old) {
        if (c instanceof JComponent jc && Boolean.TRUE.equals(jc.getClientProperty("fixed"))) {
            return;
        }
        if (c.getBackground() != null && old.contains(c.getBackground())) {
            c.setBackground(colors.get(old.indexOf(c.getBackground())));
        }
        if (c.getForeground() != null && old.contains(c.getForeground())) {
            c.setForeground(colors.get(old.indexOf(c.getForeground())));
        }
        if (c instanceof javax.swing.text.JTextComponent field) {
            field.setForeground(ink());
            field.setCaretColor(ink());
        }
        if (c instanceof JTable table) {
            table.setSelectionBackground(tint());
            table.setSelectionForeground(ink());
            table.setGridColor(line());
        }
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                recolor(child, old);
            }
        }
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel row(int gap, Component... children) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        for (Component c : children) {
            p.add(c);
        }
        return p;
    }

    public static JPanel grid(int columns, int gap, Component... children) {
        JPanel p = panel(new GridLayout(0, columns, gap, gap));
        for (Component c : children) {
            p.add(c);
        }
        return p;
    }

    public static JPanel stack(int gap, Component... children) {
        JPanel p = panel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        for (Component c : children) {
            p.add(c, g);
            g.insets.top = gap;
        }
        return p;
    }

    public static JPanel between(Component left, Component right) {
        JPanel p = panel(new BorderLayout(12, 0));
        p.add(left, BorderLayout.CENTER);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    public static JPanel north(Component content) {
        JPanel p = panel(new BorderLayout());
        p.add(content, BorderLayout.NORTH);
        return p;
    }

    public static JPanel card(int padding, Component content) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = smooth(g);
                pen.setColor(getBackground());
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                pen.setColor(line());
                pen.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                pen.dispose();
            }
        };
        p.setOpaque(false);
        p.setBackground(surface());
        p.setBorder(new EmptyBorder(padding, padding, padding, padding));
        p.add(content);
        return p;
    }

    public static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.putClientProperty("html.disable", true);
        l.setFont(font(size, bold));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, 25, true, ink()); }
    public static JLabel heading(String text) { return label(text, 17, true, ink()); }
    public static JLabel text(String text) { return label(text, 14, false, ink()); }
    public static JLabel hint(String text) { return label(text, 13, false, muted()); }
    public static JLabel tag(String text) { return label(text, 12, true, accent()); }

    public static <T extends JComponent> T input(T field) {
        field.setFont(font(15, false));
        field.setForeground(ink());
        field.setBackground(surface());
        field.setPreferredSize(new Dimension(130, 40));
        if (field instanceof JSpinner spinner && spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.getTextField().setEditable(false);
            editor.getTextField().setForeground(ink());
            editor.getTextField().setBackground(surface());
        }
        field.setBorder(new EmptyBorder(5, 10, 5, 10) {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D pen = smooth(g);
                pen.setColor(c.hasFocus() ? accent() : line());
                pen.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
                pen.dispose();
            }
        });
        return field;
    }

    public static JPanel field(String name, JComponent input) {
        JLabel caption = label(name, 13, true, muted());
        caption.setLabelFor(input);
        input.getAccessibleContext().setAccessibleName(name);
        return stack(5, caption, input);
    }

    public static JButton primary(String text) {
        JButton b = button(text, BRAND, Color.WHITE);
        b.putClientProperty("fixed", true);
        return b;
    }

    public static JButton secondary(String text) { return button(text, tint(), accent()); }

    public static JButton button(String text, Color background, Color foreground) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D pen = smooth(g);
                Color base = getBackground();
                if (!isEnabled()) {
                    base = line();
                } else if (getModel().isPressed() || getModel().isRollover()) {
                    base = base.equals(tint()) ? line() : base.darker();
                }
                pen.setColor(base);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (hasFocus()) {
                    pen.setColor(getForeground());
                    pen.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 10, 10);
                }
                pen.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(font(14, true));
        b.setForeground(foreground);
        b.setBackground(background);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JScrollPane scroll(Component content) {
        JScrollPane pane = new JScrollPane(content);
        if (content instanceof JTable table) {
            pane.setColumnHeaderView(table.getTableHeader());
        }
        pane.setBorder(null);
        pane.getViewport().setBackground(page());
        pane.getVerticalScrollBar().setUnitIncrement(24);
        return pane;
    }

    public static JTable table(String[] columns, Object[][] rows) {
        JTable table = new JTable(new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(line());
        table.setSelectionBackground(tint());
        table.setSelectionForeground(ink());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBackground(tint());
                setForeground(accent());
                setFont(font(13, true));
                setBorder(new EmptyBorder(0, 8, 0, 4));
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                putClientProperty("html.disable", true);
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(new EmptyBorder(0, 8, 0, 4));
                return this;
            }
        });
        for (int i = 0; i < columns.length; i++) {
            if (columns[i].equals("Status")) {
                table.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                    boolean focused, int row, int col) {
                        String status = String.valueOf(value);
                        boolean negative = status.equals("CANCELLED") || status.equals("Disabled");
                        Color color = negative ? error() : status.equals("CONFIRMED")
                                ? (dark() ? new Color(0x95C6FF) : new Color(0x215AAF)) : accent();
                        JLabel badge = label(status, 11, true, color);
                        badge.setHorizontalAlignment(SwingConstants.CENTER);
                        badge.setOpaque(true);
                        badge.setBackground(selected ? tint() : surface());
                        return badge;
                    }
                });
            }
        }
        return table;
    }

    public static Graphics2D smooth(Graphics source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
}
