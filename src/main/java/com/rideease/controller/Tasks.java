package com.rideease.controller;

import com.rideease.exception.RideEaseException;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

/** Serialize UI submissions per window, keeping slow work off the event thread. */
public final class Tasks {
    private Tasks() {}

    public static <T> void run(Component parent, Callable<T> work, Consumer<T> success) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        Timer indicator = new Timer(180, event -> {
            if (window instanceof RootPaneContainer root) {
                JPanel overlay = new JPanel(new GridBagLayout());
                overlay.setOpaque(false);
                JProgressBar progress = new JProgressBar();
                progress.setIndeterminate(true);
                progress.setForeground(com.rideease.view.components.Ui.BRAND);
                overlay.add(com.rideease.view.components.Ui.card(14, progress));
                root.setGlassPane(overlay);
                overlay.setVisible(true);
            }
        });
        indicator.setRepeats(false);
        if (window != null) {
            if (!window.isEnabled()) {
                return;
            }
            indicator.start();
            window.setEnabled(false);
            window.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                if (window != null) {
                    indicator.stop();
                    if (window instanceof RootPaneContainer root) {
                        root.getGlassPane().setVisible(false);
                    }
                    window.setEnabled(true);
                    window.setCursor(Cursor.getDefaultCursor());
                    if (!window.isDisplayable()) {
                        return;
                    }
                }
                try {
                    success.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (!(cause instanceof RideEaseException || cause instanceof IllegalArgumentException)) {
                        cause.printStackTrace();
                    }
                    error(parent, cause instanceof RideEaseException || cause instanceof IllegalArgumentException
                            ? cause.getMessage() : "Could not complete this action. Please try again.");
                }
            }
        }.execute();
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "RideEase", JOptionPane.WARNING_MESSAGE);
    }
}
