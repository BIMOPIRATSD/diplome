package com.example.diplom.controller;

import com.example.diplom.model.Role;
import com.example.diplom.model.User;
import com.example.diplom.service.AuthService;
import com.example.diplom.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Label userInfoLabel;
    @FXML private Label ecoPointsLabel;

    private final AuthService authService = new AuthService();
    private User currentUser;

    public void initialize(User user) {
        this.currentUser = user;
        userInfoLabel.setText(user.getFullName() + " | " + user.getRole().getDisplayName());
        ecoPointsLabel.setText("Эко-баллы: " + user.getEcoPoints());

        tabPane.getTabs().clear();

        addTab("Дашборд",   "views/dashboard.fxml");

        Role role = user.getRole();
        if (role == Role.ADMIN) {
            addTab("Пользователи",  "views/users.fxml");
            addTab("Материалы",     "views/materials.fxml");
            addTab("Пункты приёма", "views/reception-points.fxml");
            addTab("Заявки",        "views/client-requests.fxml");
            addTab("Отчёты",        "views/reports.fxml");
        } else if (role == Role.OPERATOR) {
            addTab("Материалы",     "views/materials.fxml");
            addTab("Заявки",        "views/client-requests.fxml");
            addTab("Акты приёма",   "views/receipts.fxml");
            addTab("Партии",        "views/recycling-batches.fxml");
            addTab("Отчёты",        "views/reports.fxml");
        } else if (role == Role.DRIVER) {
            addTab("Мои маршруты",  "views/client-requests.fxml");
        } else if (role == Role.CLIENT) {
            addTab("Мои заявки",    "views/client-requests.fxml");
            addTab("История",       "views/receipts.fxml");
        }

        addTab("Профиль", "views/profile.fxml");
    }

    private void addTab(String title, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/diplom/" + fxmlPath));
            Node content = loader.load();

            Object ctrl = loader.getController();
            if (ctrl instanceof TabController tc) {
                tc.setCurrentUser(currentUser);
            }

            Tab tab = new Tab(title, content);
            tab.setClosable(false);
            tab.setOnSelectionChanged(e -> {
                if (tab.isSelected() && ctrl instanceof TabController tc) {
                    tc.refresh();
                }
            });
            tabPane.getTabs().add(tab);
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", "Не удалось загрузить вкладку «" + title + "»: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (AlertHelper.showConfirm("Выход", "Вы уверены, что хотите выйти?")) {
            authService.logout();
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/example/diplom/login.fxml"));
                Scene scene = new Scene(loader.load(), 480, 400);
                scene.getStylesheets().add(
                        getClass().getResource("/styles/app.css").toExternalForm());
                Stage stage = (Stage) tabPane.getScene().getWindow();
                stage.setScene(scene);
                stage.setResizable(false);
                stage.setTitle("ЭкоЦентр — Приём и переработка вторсырья");
            } catch (Exception e) {
                AlertHelper.showError("Ошибка", e.getMessage());
            }
        }
    }
}
