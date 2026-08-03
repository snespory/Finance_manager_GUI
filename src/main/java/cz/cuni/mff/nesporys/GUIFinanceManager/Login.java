package cz.cuni.mff.nesporys.GUIFinanceManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

/**
 * Controller class for the login and account creation UI.
 * Handles user interactions for logging in, creating accounts, and switching between screens.
 */
public class Login {
    /**
     * Label at the top of the login screen
     */
    @FXML
    private Label topLabel;
    /**
     * Button for final action (login or create account)
     */
    @FXML
    private Button finalButton;
    /**
     * Text field for entering username
     */
    @FXML
    private TextField usernameField;
    /**
     * Password field for entering password
     */
    @FXML
    private PasswordField passwordField, passwordAgainField;
    /**
     * Layout containers for organizing UI elements
     */
    @FXML
    private HBox topButtonBox, usernameBox, passwordBox, passwordAgainBox, bottomButtonBox;

    /**
     * Indicates if the initial screen is displayed
     */
    private boolean initialScreen = true;
    /**
     * Indicates if the create account screen is displayed
     */
    private boolean createAccountScreen = false;

    /**
     * Updates UI elements based on the current screen state.
     * Clears input fields and sets visibility of UI components.
     *
     * @param topText         Text to display at the top label
     * @param finalButtonText Text for the final action button
     */
    private void updateScreen(String topText, String finalButtonText) {
        if (initialScreen) {
            usernameField.clear();
            passwordField.clear();
            passwordAgainField.clear();
        }
        initialScreen = !initialScreen;
        topLabel.setText(topText);
        finalButton.setText(finalButtonText);

        topButtonBox.setVisible(initialScreen);
        bottomButtonBox.setVisible(!initialScreen);
        usernameBox.setVisible(!initialScreen);
        passwordBox.setVisible(!initialScreen);
        passwordAgainBox.setVisible(createAccountScreen);
    }

    /**
     * Handles button actions to switch between login, create account, and welcome screens.
     *
     * @param event ActionEvent triggered by button click
     */
    @FXML
    void changeScene(ActionEvent event) {
        String btn = ((Button) event.getSource()).getText();
        switch (btn) {
            case "Login" -> {
                createAccountScreen = false;
                updateScreen("Login", "Login");
            }
            case "Create Account" -> {
                createAccountScreen = true;
                updateScreen("Create Account", "Create Account");
            }
            case "Back" -> {
                createAccountScreen = false;
                updateScreen("Welcome to Finance Manager", "Login");
            }
            default -> System.out.println("Unknown action: " + btn);
        }
    }

    /**
     * Handles login and account creation actions.
     * Validates input and calls appropriate methods for authentication or user creation.
     *
     * @param event ActionEvent triggered by button click
     */
    @FXML
    void login(ActionEvent event) {
        String btn = ((Button) event.getSource()).getText();
        String username = usernameField.getText();
        String password = passwordField.getText();

        if ("Login".equals(btn)) {
            try {
                GUILoginManager.login(username, password, FMWrapper.getVault());
                Main.setScene("/vault.fxml");
                createAccountScreen = false;
                showAlert("Login successful" + "\n" + "Welcome to Finance Manager.", Alert.AlertType.INFORMATION, "Success");
            } catch (Exception e) {
                showAlert(e.getMessage(), Alert.AlertType.ERROR, "Error");
            }
        } else if ("Create Account".equals(btn)) {
            String passwordAgain = passwordAgainField.getText();
            if (password.equals(passwordAgain)) {
                try{
                GUILoginManager.createUser(username, password);
                createAccountScreen = false;
                updateScreen("Welcome to Finance Manager", "Login");
                showAlert("Account created successfully", Alert.AlertType.INFORMATION, "Success");
                } catch (Exception e) {
                    showAlert(e.getMessage(), Alert.AlertType.ERROR, "Error");
                }
            }
        } else {
            showAlert("Unknown action: " + btn, Alert.AlertType.ERROR, "Error");
        }
    }

    /**
     * Shows an alert dialog with the given message, type, and title.
     *
     * @param msg Error message to display
     * @param type Alert type
     * @param title Alert title
     */
    private void showAlert(String msg, Alert.AlertType type, String title) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(msg);
        alert.showAndWait();
    }
}
