package com.example.diplom.controller;

import com.example.diplom.model.Role;
import com.example.diplom.model.User;
import com.example.diplom.service.UserService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UsersController implements TabController {

    @FXML private TableView<User> table;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colStatus;
    @FXML private TableColumn<User, String> colPoints;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterRole;

    @FXML private TextField usernameField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleCombo;
    @FXML private Label formTitle;
    @FXML private Button saveBtn;

    private final UserService userService = new UserService();
    private User currentUser;
    private User editingUser;

    private final ObservableList<User> allUsers = FXCollections.observableArrayList();
    private FilteredList<User> filteredUsers;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colUsername.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colFullName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().getDisplayName()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Активен" : "Заблокирован"));
        colPoints.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getEcoPoints())));

        filteredUsers = new FilteredList<>(allUsers, p -> true);
        SortedList<User> sorted = new SortedList<>(filteredUsers);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        roleCombo.setItems(FXCollections.observableArrayList(Role.values()));
        roleCombo.setValue(Role.CLIENT);

        ObservableList<String> roleOptions = FXCollections.observableArrayList("Все роли");
        for (Role r : Role.values()) roleOptions.add(r.getDisplayName());
        filterRole.setItems(roleOptions);
        filterRole.setValue("Все роли");

        searchField.textProperty().addListener((obs, o, n) -> updateFilter());
        filterRole.valueProperty().addListener((obs, o, n) -> updateFilter());

        // Клик по строке — показывает данные в режиме просмотра (поля заблокированы)
        table.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                populateForm(n);
                setFormEditable(false);
            }
        });

        setFormEditable(false);
    }

    @Override
    public void refresh() {
        try {
            allUsers.setAll(userService.getAllUsers());
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void setFormEditable(boolean editable) {
        usernameField.setEditable(editable);
        firstNameField.setEditable(editable);
        lastNameField.setEditable(editable);
        emailField.setEditable(editable);
        phoneField.setEditable(editable);
        passwordField.setEditable(editable);
        roleCombo.setDisable(!editable);
        saveBtn.setDisable(!editable);
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        String role = filterRole.getValue();
        filteredUsers.setPredicate(u -> {
            boolean textMatch = text.isEmpty()
                || u.getUsername().toLowerCase().contains(text)
                || u.getFullName().toLowerCase().contains(text)
                || (u.getEmail() != null && u.getEmail().toLowerCase().contains(text))
                || (u.getPhone() != null && u.getPhone().contains(text));
            boolean roleMatch = role == null || role.equals("Все роли")
                || u.getRole().getDisplayName().equals(role);
            return textMatch && roleMatch;
        });
    }

    private void populateForm(User u) {
        editingUser = u;
        formTitle.setText("Просмотр: " + u.getUsername());
        usernameField.setText(u.getUsername());
        firstNameField.setText(u.getFirstName());
        lastNameField.setText(u.getLastName());
        emailField.setText(u.getEmail());
        phoneField.setText(u.getPhone());
        passwordField.clear();
        roleCombo.setValue(u.getRole());
    }

    @FXML
    private void handleNew() {
        editingUser = null;
        formTitle.setText("Новый пользователь");
        usernameField.clear(); firstNameField.clear(); lastNameField.clear();
        emailField.clear(); phoneField.clear(); passwordField.clear();
        roleCombo.setValue(Role.CLIENT);
        table.getSelectionModel().clearSelection();
        setFormEditable(true);
        usernameField.requestFocus();
    }

    @FXML
    private void handleEdit() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Внимание", "Выберите пользователя для редактирования");
            return;
        }
        populateForm(selected);
        formTitle.setText("Редактирование: " + selected.getUsername());
        setFormEditable(true);
        usernameField.requestFocus();
    }

    @FXML
    private void handleSave() {
        try {
            String username  = usernameField.getText().trim();
            String firstName = firstNameField.getText().trim();
            String lastName  = lastNameField.getText().trim();
            String email     = emailField.getText().trim();
            String phone     = phoneField.getText().trim();
            String password  = passwordField.getText();
            Role   role      = roleCombo.getValue();

            if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || email.isEmpty())
                throw new IllegalArgumentException("Заполните обязательные поля");

            if (editingUser == null) {
                if (password.isEmpty()) throw new IllegalArgumentException("Введите пароль");
                userService.createUser(username, email, password, firstName, lastName, phone, role);
                AlertHelper.showInfo("Успех", "Пользователь создан");
            } else {
                editingUser.setUsername(username);
                editingUser.setFirstName(firstName);
                editingUser.setLastName(lastName);
                editingUser.setEmail(email);
                editingUser.setPhone(phone);
                editingUser.setRole(role);
                userService.updateUser(editingUser);
                if (!password.isEmpty()) userService.resetPassword(editingUser.getId(), password);
                AlertHelper.showInfo("Успех", "Пользователь обновлён");
            }
            handleClear();
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleToggleActive() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите пользователя"); return; }
        String action = selected.isActive() ? "заблокировать" : "разблокировать";
        if (AlertHelper.showConfirm("Подтверждение", "Вы хотите " + action + " пользователя " + selected.getUsername() + "?")) {
            userService.toggleActive(selected.getId());
            refresh();
        }
    }

    @FXML
    private void handleClear() {
        editingUser = null;
        formTitle.setText("Новый пользователь");
        usernameField.clear(); firstNameField.clear(); lastNameField.clear();
        emailField.clear(); phoneField.clear(); passwordField.clear();
        roleCombo.setValue(Role.CLIENT);
        table.getSelectionModel().clearSelection();
        setFormEditable(false);
    }
}
