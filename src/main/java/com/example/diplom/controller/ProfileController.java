package com.example.diplom.controller;

import com.example.diplom.dao.TransactionDao;
import com.example.diplom.model.Transaction;
import com.example.diplom.model.User;
import com.example.diplom.service.UserService;
import com.example.diplom.util.AlertHelper;
import com.example.diplom.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.List;

public class ProfileController implements TabController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;
    @FXML private Label ecoPointsLabel;
    @FXML private Button editProfileBtn;
    @FXML private HBox editActionsBox;

    @FXML private PasswordField oldPassField;
    @FXML private PasswordField newPassField;
    @FXML private PasswordField confirmPassField;

    @FXML private TableView<Transaction> txTable;
    @FXML private TableColumn<Transaction, String> colTxDate;
    @FXML private TableColumn<Transaction, String> colTxDesc;
    @FXML private TableColumn<Transaction, String> colTxAmount;
    @FXML private TableColumn<Transaction, String> colTxPoints;

    private final UserService userService = new UserService();
    private final TransactionDao transactionDao = new TransactionDao();
    private User currentUser;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        if (colTxDate != null) {
            colTxDate.setCellValueFactory(c -> new SimpleStringProperty(
                    c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().toString() : ""));
            colTxDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
            colTxAmount.setCellValueFactory(c -> new SimpleStringProperty(
                    String.format("%.2f ₽", c.getValue().getAmount())));
            colTxPoints.setCellValueFactory(c -> new SimpleStringProperty(
                    String.valueOf(c.getValue().getEcoPoints())));
        }
        setProfileEditable(false);
    }

    @Override
    public void refresh() {
        User u = SessionManager.getInstance().getCurrentUser();
        if (u == null) return;
        userService.findById(u.getId()).ifPresent(fresh -> {
            currentUser = fresh;
            SessionManager.getInstance().login(fresh);
        });

        populateFields();

        if (txTable != null) {
            try {
                List<Transaction> txList = transactionDao.findByUser(currentUser.getId());
                txTable.setItems(FXCollections.observableArrayList(txList));
            } catch (Exception ignored) {}
        }

        setProfileEditable(false);
    }

    private void populateFields() {
        firstNameField.setText(currentUser.getFirstName());
        lastNameField.setText(currentUser.getLastName());
        emailField.setText(currentUser.getEmail());
        phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        usernameLabel.setText(currentUser.getUsername());
        roleLabel.setText(currentUser.getRole().getDisplayName());
        ecoPointsLabel.setText(String.valueOf(currentUser.getEcoPoints()));
    }

    private void setProfileEditable(boolean editable) {
        firstNameField.setEditable(editable);
        lastNameField.setEditable(editable);
        emailField.setEditable(editable);
        phoneField.setEditable(editable);
        editActionsBox.setVisible(editable);
        editActionsBox.setManaged(editable);
        editProfileBtn.setDisable(editable);
    }

    @FXML
    private void handleEditProfile() {
        setProfileEditable(true);
        firstNameField.requestFocus();
    }

    @FXML
    private void handleSaveProfile() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName  = lastNameField.getText().trim();
            String email     = emailField.getText().trim();
            String phone     = phoneField.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty())
                throw new IllegalArgumentException("Имя, фамилия и email обязательны");

            currentUser.setFirstName(firstName);
            currentUser.setLastName(lastName);
            currentUser.setEmail(email);
            currentUser.setPhone(phone);
            userService.updateUser(currentUser);
            SessionManager.getInstance().login(currentUser);

            AlertHelper.showInfo("Успех", "Профиль обновлён");
            setProfileEditable(false);
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleCancelEdit() {
        populateFields();
        setProfileEditable(false);
    }

    @FXML
    private void handleChangePassword() {
        try {
            userService.changePassword(
                    currentUser.getId(),
                    oldPassField.getText(),
                    newPassField.getText(),
                    confirmPassField.getText());
            AlertHelper.showInfo("Успех", "Пароль успешно изменён");
            oldPassField.clear(); newPassField.clear(); confirmPassField.clear();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }
}
