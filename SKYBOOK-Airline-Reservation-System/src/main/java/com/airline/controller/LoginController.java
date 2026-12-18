package com.airline.controller;

import com.airline.MainApp;
import com.airline.model.Role;
import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.util.AlertUtils;
import com.airline.util.AnimationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controller for SKYBOOK 2.0 Split-Hero Login and Customer Registration screen.
 */
public class LoginController {

    @FXML private TabPane authTabPane;
    @FXML private Label heroPlaneIcon;

    // --- Sign In Tab Controls ---
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private TextField loginPasswordVisibleField;
    @FXML private CheckBox showPasswordCheckBox;
    @FXML private CheckBox rememberMeCheckBox;
    @FXML private Label loginErrorLabel;

    // --- Register Tab Controls ---
    @FXML private TextField regFullNameField;
    @FXML private TextField regUsernameField;
    @FXML private TextField regPhoneField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private TextField regPasswordVisibleField;
    @FXML private PasswordField regConfirmPasswordField;
    @FXML private CheckBox showRegPasswordCheckBox;
    @FXML private Label regErrorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        AnimationUtils.enableSmoothTabTransitions(authTabPane);
        AnimationUtils.startGentleFlightFloat(heroPlaneIcon);
        loginErrorLabel.setVisible(false);
        regErrorLabel.setVisible(false);

        // Bind hidden & visible password fields for Login
        if (loginPasswordVisibleField != null && loginPasswordField != null) {
            loginPasswordVisibleField.managedProperty().bind(loginPasswordVisibleField.visibleProperty());
            loginPasswordField.managedProperty().bind(loginPasswordField.visibleProperty());
            loginPasswordVisibleField.setVisible(false);

            loginPasswordVisibleField.textProperty().bindBidirectional(loginPasswordField.textProperty());
        }

        // Bind hidden & visible password fields for Register
        if (regPasswordVisibleField != null && regPasswordField != null) {
            regPasswordVisibleField.managedProperty().bind(regPasswordVisibleField.visibleProperty());
            regPasswordField.managedProperty().bind(regPasswordField.visibleProperty());
            regPasswordVisibleField.setVisible(false);

            regPasswordVisibleField.textProperty().bindBidirectional(regPasswordField.textProperty());
        }
    }

    @FXML
    public void toggleShowPassword() {
        if (showPasswordCheckBox == null || loginPasswordField == null || loginPasswordVisibleField == null) return;
        boolean show = showPasswordCheckBox.isSelected();
        loginPasswordVisibleField.setVisible(show);
        loginPasswordField.setVisible(!show);
    }

    @FXML
    public void toggleShowRegPassword() {
        if (showRegPasswordCheckBox == null || regPasswordField == null || regPasswordVisibleField == null) return;
        boolean show = showRegPasswordCheckBox.isSelected();
        regPasswordVisibleField.setVisible(show);
        regPasswordField.setVisible(!show);
    }

    @FXML
    public void handleForgotPassword() {
        AlertUtils.showInfo("Password Recovery Demo",
                "In this college demonstration mode, default credentials are:\n" +
                "- Administrator: admin / admin123\n" +
                "- Customer: john_doe / customer123\n\n" +
                "You can also use the 1-click Demo buttons below to sign in instantly.");
    }

    @FXML
    public void handleLogin() {
        loginErrorLabel.setVisible(false);
        String username = loginUsernameField.getText();
        String password = loginPasswordField.getText();

        try {
            User user = authService.login(username, password);
            if (user.getRole() == Role.ADMIN) {
                MainApp.showAdminDashboard();
            } else {
                MainApp.showCustomerDashboard();
            }
        } catch (IllegalArgumentException ex) {
            loginErrorLabel.setText(ex.getMessage());
            loginErrorLabel.setVisible(true);
        } catch (Exception ex) {
            loginErrorLabel.setText("Database error: Could not connect to MySQL server (" + ex.getMessage() + ")");
            loginErrorLabel.setVisible(true);
        }
    }

    @FXML
    public void handleRegister() {
        regErrorLabel.setVisible(false);

        String fullName = regFullNameField.getText();
        String username = regUsernameField.getText();
        String phone = regPhoneField.getText();
        String email = regEmailField.getText();
        String password = regPasswordField.getText();
        String confirmPassword = regConfirmPasswordField.getText();

        try {
            User newUser = authService.registerCustomer(username, password, confirmPassword, fullName, email, phone);
            AlertUtils.showInfo("Registration Successful", "Welcome aboard SKYBOOK, " + newUser.getFullName() +
                    "! You can now sign in with your credentials.");

            // Clear registration fields and switch to sign in
            regFullNameField.clear();
            regUsernameField.clear();
            regPhoneField.clear();
            regEmailField.clear();
            regPasswordField.clear();
            regConfirmPasswordField.clear();

            loginUsernameField.setText(newUser.getUsername());
            loginPasswordField.clear();
            authTabPane.getSelectionModel().select(0);

        } catch (IllegalArgumentException ex) {
            regErrorLabel.setText(ex.getMessage());
            regErrorLabel.setVisible(true);
        } catch (Exception ex) {
            regErrorLabel.setText("Registration failed: " + ex.getMessage());
            regErrorLabel.setVisible(true);
        }
    }

    @FXML
    public void fillDemoAdmin() {
        loginUsernameField.setText("admin");
        loginPasswordField.setText("admin123");
        loginErrorLabel.setVisible(false);
    }

    @FXML
    public void fillDemoCustomer() {
        loginUsernameField.setText("john_doe");
        loginPasswordField.setText("customer123");
        loginErrorLabel.setVisible(false);
    }
}
