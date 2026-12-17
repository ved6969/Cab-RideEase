package com.rideease.view;

import com.rideease.model.User;
import com.rideease.view.components.Ui;
import com.rideease.view.components.NavIcon;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Shared workspace for both roles. Navigation actions are provided by the controller. */
public final class Dashboard {
    private final JPanel root = new JPanel(new BorderLayout());
    private final JPanel body = Ui.panel(new CardLayout());
    private final JPanel links = Ui.panel(new GridLayout(0, 1, 0, 5));
    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final JLabel notice = Ui.tag("");
    private final Timer hideNotice = new Timer(3200, event -> notice.setVisible(false));
    private final JLabel title = Ui.title("Welcome");

    public Dashboard(User user, Runnable logout) {
        this(user, "Sign out", logout);
    }

    public Dashboard(User user, String exitLabel, Runnable logout) {
        root.setBackground(Ui.page());
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.NAVY);
        sidebar.putClientProperty("fixed", true);
        sidebar.setPreferredSize(new Dimension(198, 0));
        sidebar.setBorder(new EmptyBorder(22, 14, 20, 14));
        sidebar.add(Ui.stack(18, Ui.label("RideEase", 25, true, Ui.MINT),
                Ui.label(user.role().name(), 12, true, Color.LIGHT_GRAY), links), BorderLayout.NORTH);
        JButton exit = Ui.button(exitLabel, new Color(0x25374A), Color.WHITE);
        exit.addActionListener(e -> logout.run());
        sidebar.add(exit, BorderLayout.SOUTH);
        root.add(sidebar, BorderLayout.WEST);
        JPanel workspace = Ui.panel(new BorderLayout(0, 20));
        workspace.setBorder(new EmptyBorder(24, 26, 20, 26));
        JButton mode = Ui.secondary(Ui.dark() ? "Light mode" : "Dark mode");
        mode.addActionListener(e -> {
            Ui.toggle(root);
            mode.setText(Ui.dark() ? "Light mode" : "Dark mode");
        });
        JLabel profile = Ui.hint(user.name());
        profile.setPreferredSize(new Dimension(Math.min(155, profile.getPreferredSize().width), 32));
        profile.setToolTipText(user.name());
        workspace.add(Ui.between(title, Ui.row(8, profile, mode)), BorderLayout.NORTH);
        workspace.add(body);
        notice.setVisible(false);
        hideNotice.setRepeats(false);
        workspace.add(notice, BorderLayout.SOUTH);
        root.add(workspace);
    }

    public JPanel root() { return root; }

    public void link(String name, Runnable action) {
        JButton b = Ui.button(name, Ui.NAVY, Color.WHITE);
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        b.setIcon(new NavIcon(name));
        b.setIconTextGap(11);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        buttons.put(name, b);
        links.add(b);
        b.addActionListener(e -> {
            buttons.forEach((key, button) -> button.setBackground(key.equals(name) ? Ui.BRAND : Ui.NAVY));
            action.run();
        });
    }

    public void open(String name) {
        buttons.get(name).doClick(0);
    }

    public void notifySaved() {
        notice.setText("Changes saved");
        notice.setVisible(true);
        hideNotice.restart();
    }

    public void page(String heading, JComponent view) {
        title.setText(heading);
        Ui.syncTheme(view);
        body.removeAll();
        body.add(view, heading);
        ((CardLayout) body.getLayout()).show(body, heading);
        body.revalidate();
        body.repaint();
    }
}
