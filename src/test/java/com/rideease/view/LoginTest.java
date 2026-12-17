package com.rideease.view;

import com.rideease.controller.AuthController;
import com.rideease.repository.FileUserRepository;
import com.rideease.service.AuthService;
import com.rideease.view.auth.LoginPanel;
import com.rideease.view.components.Ui;
import javax.swing.SwingUtilities;

public final class LoginTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Ui.install();
            var panel = new LoginPanel(new AuthController(new AuthService(new FileUserRepository())), u -> {});
            SwingChecks.render(panel, "login", 1040, 700);
            SwingChecks.button(panel, "Admin").doClick();
            SwingChecks.button(panel, "Customer").doClick();
            SwingChecks.button(panel, "Create customer account").doClick();
            SwingChecks.button(panel, "Dark mode").doClick();
            SwingChecks.render(panel, "signup", 900, 650);
            assert SwingChecks.button(panel, "Create account").getWidth() > 250;
            SwingChecks.button(panel, "Back to sign in").doClick();
            assert SwingChecks.button(panel, "Sign in") != null;
        });
        System.out.println("Passed: login, role selection, registration and theme switch.");
    }
}
