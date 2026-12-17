package com.rideease.view.auth;

import com.rideease.controller.AuthController;
import com.rideease.controller.Tasks;
import com.rideease.enums.Role;
import com.rideease.model.User;
import com.rideease.view.components.Ui;
import java.awt.*;
import java.io.Serial;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.*;

public final class LoginPanel extends JPanel {
    @Serial private static final long serialVersionUID = 1L;
    private final transient AuthController controller;
    private final transient Consumer<User> onLogin;
    private final JPanel area = Ui.panel(new GridBagLayout());
    private final JTextField name = Ui.input(new JTextField());
    private final JTextField email = Ui.input(new JTextField());
    private final JTextField phone = Ui.input(new JTextField());
    private final JPasswordField password = Ui.input(new JPasswordField());
    private final JPasswordField repeat = Ui.input(new JPasswordField());
    private final char echo = password.getEchoChar();
    private Role role = Role.CUSTOMER;
    private boolean signup;

    public LoginPanel(AuthController controller, Consumer<User> onLogin) {
        super(new GridLayout(1, 2));
        this.controller = controller;
        this.onLogin = onLogin;
        add(new WelcomeArt());
        area.setOpaque(true);
        area.setBackground(Ui.surface());
        JScrollPane pane = Ui.scroll(area);
        pane.getViewport().setBackground(Ui.surface());
        add(pane);
        password.addActionListener(e -> submit());
        repeat.addActionListener(e -> submit());
        showForm("Sign in to continue");
    }

    private void showForm(String subtitle) {
        area.removeAll();
        password.setText("");
        repeat.setText("");
        password.setEchoChar(echo);
        repeat.setEchoChar(echo);
        JButton submit = Ui.primary(signup ? "Create account" : "Sign in");
        submit.addActionListener(e -> submit());
        JButton change = Ui.secondary(signup ? "Back to sign in" : "Create customer account");
        change.addActionListener(e -> {
            signup = !signup;
            role = Role.CUSTOMER;
            showForm(signup ? "Use a password of 15 to 128 characters" : "Sign in to continue");
        });
        JCheckBox visible = new JCheckBox("Show password");
        visible.setOpaque(false);
        visible.addActionListener(e -> {
            password.setEchoChar(visible.isSelected() ? (char) 0 : echo);
            repeat.setEchoChar(password.getEchoChar());
        });
        JButton theme = Ui.secondary(Ui.dark() ? "Light mode" : "Dark mode");
        theme.addActionListener(e -> {
            Ui.toggle(LoginPanel.this);
            theme.setText(Ui.dark() ? "Light mode" : "Dark mode");
        });
        JPanel top = Ui.between(Ui.title(signup ? "Join RideEase" : "Welcome back"), theme);
        JPanel form = Ui.stack(15, top, Ui.hint(subtitle),
                signup ? Ui.field("Full name", name) : Ui.grid(2, 8, roleButton(Role.CUSTOMER), roleButton(Role.ADMIN)),
                Ui.field("Email address", email),
                signup ? Ui.field("Mobile number", phone) : Box.createVerticalStrut(0),
                Ui.field("Password", password),
                signup ? Ui.field("Confirm password", repeat) : Box.createVerticalStrut(0),
                visible, submit, change);
        form.setPreferredSize(new Dimension(385, form.getPreferredSize().height));
        area.add(form);
        area.revalidate();
        area.repaint();
    }

    private JButton roleButton(Role option) {
        String title = option == Role.CUSTOMER ? "Customer" : "Admin";
        JButton button = option == role ? Ui.primary(title) : Ui.secondary(title);
        button.addActionListener(e -> {
            if (role != option) {
                role = option;
                showForm("Sign in to continue");
            }
        });
        return button;
    }

    private void submit() {
        char[] secret = password.getPassword();
        if (!signup) {
            controller.login(this, email.getText(), secret, role, user -> {
                password.setText("");
                onLogin.accept(user);
            });
            return;
        }
        char[] confirmation = repeat.getPassword();
        boolean matches = Arrays.equals(secret, confirmation);
        Arrays.fill(confirmation, '\0');
        if (!matches) {
            Arrays.fill(secret, '\0');
            Tasks.error(this, "The two passwords do not match.");
            return;
        }
        controller.register(this, name.getText(), email.getText(), phone.getText(), secret, customer -> {
            signup = false;
            showForm("Account created. Sign in with your new password.");
        });
    }
}
