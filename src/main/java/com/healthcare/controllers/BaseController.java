package com.healthcare.controllers;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.util.Duration;

public class BaseController {
    // Theme tracking
    protected static boolean isDarkMode = false;

    /**
     * Applies the current active theme to a given layout root.
     */
    protected void applyTheme(Parent root) {
        if (root == null) return;
        root.getStylesheets().clear();
        root.getStylesheets().add(getClass().getResource("/css/common.css").toExternalForm());
        if (isDarkMode) {
            root.getStylesheets().add(getClass().getResource("/css/dark-mode.css").toExternalForm());
        } else {
            root.getStylesheets().add(getClass().getResource("/css/light-mode.css").toExternalForm());
        }
    }

    /**
     * Toggles the global theme and runs a beautiful double FadeTransition.
     */
    protected void toggleTheme(Parent root) {
        isDarkMode = !isDarkMode;
        
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), root);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.4);
        fadeOut.setOnFinished(e -> {
            applyTheme(root);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(150), root);
            fadeIn.setFromValue(0.4);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    /**
     * Applies a beautiful TranslateTransition on panel switching.
     */
    protected void animateViewSwitch(Parent view) {
        if (view == null) return;
        view.setOpacity(0);
        view.setTranslateY(15);
        
        FadeTransition fade = new FadeTransition(Duration.millis(200), view);
        fade.setFromValue(0);
        fade.setToValue(1);
        
        TranslateTransition translate = new TranslateTransition(Duration.millis(200), view);
        translate.setFromY(15);
        translate.setToY(0);
        
        fade.play();
        translate.play();
    }

    /**
     * Displays a styled, monochromatic warning/info alert.
     */
    protected void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        applyTheme(alert.getDialogPane());
        alert.showAndWait();
    }
}
