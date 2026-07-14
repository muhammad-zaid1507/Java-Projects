package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.util.SceneSwitcher;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = authService.login(username, password);
            if (user != null) {
                errorLabel.setText("");
                openDashboard(user);
            } else {
                errorLabel.setText("Invalid username or password");
            }
        } catch (Exception e) {
            errorLabel.setText("Error connecting to database");
            e.printStackTrace();
        }
    }

    private void openDashboard(User user) throws IOException {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        DashboardController controller = SceneSwitcher.switchScene(stage, "/fxml/dashboard.fxml");
        controller.initData(user, stage);
    }
}