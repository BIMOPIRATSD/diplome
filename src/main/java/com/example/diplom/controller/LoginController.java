package com.example.diplom.controller;

import com.example.diplom.model.User;
import com.example.diplom.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Введите логин и пароль");
            return;
        }

        try {
            User user = authService.login(username, password);
            openMainWindow(user);
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        }
    }

    private void openMainWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/diplom/main.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/styles/app.css").toExternalForm());

            MainController controller = loader.getController();
            controller.initialize(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setTitle("ЭкоЦентр — " + user.getRole().getDisplayName() + ": " + user.getFullName());
        } catch (Exception e) {
            errorLabel.setText("Ошибка загрузки интерфейса: " + e.getMessage());
        }
    }

    @FXML
    private void handleEnterKey() {
        handleLogin();
    }
}
