package com.example.diplom.controller;

import com.example.diplom.model.ReceptionPoint;
import com.example.diplom.model.User;
import com.example.diplom.service.ReceptionPointService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ReceptionPointsController implements TabController {

    @FXML private TableView<ReceptionPoint> table;
    @FXML private TableColumn<ReceptionPoint, String> colName;
    @FXML private TableColumn<ReceptionPoint, String> colAddress;
    @FXML private TableColumn<ReceptionPoint, String> colPhone;
    @FXML private TableColumn<ReceptionPoint, String> colHours;
    @FXML private TableColumn<ReceptionPoint, String> colStatus;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterStatus;

    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField hoursField;
    @FXML private CheckBox activeCheck;
    @FXML private Label formTitle;
    @FXML private Button saveBtn;

    private final ReceptionPointService service = new ReceptionPointService();
    private User currentUser;
    private ReceptionPoint editingPoint;

    private final ObservableList<ReceptionPoint> allPoints = FXCollections.observableArrayList();
    private FilteredList<ReceptionPoint> filteredPoints;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colAddress.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colHours.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getWorkingHours()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Активен" : "Неактивен"));

        filteredPoints = new FilteredList<>(allPoints, p -> true);
        SortedList<ReceptionPoint> sorted = new SortedList<>(filteredPoints);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        filterStatus.setItems(FXCollections.observableArrayList("Все", "Активен", "Неактивен"));
        filterStatus.setValue("Все");

        searchField.textProperty().addListener((obs, o, n) -> updateFilter());
        filterStatus.valueProperty().addListener((obs, o, n) -> updateFilter());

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
            allPoints.setAll(service.getAll());
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void setFormEditable(boolean editable) {
        nameField.setEditable(editable);
        addressField.setEditable(editable);
        phoneField.setEditable(editable);
        hoursField.setEditable(editable);
        activeCheck.setDisable(!editable);
        saveBtn.setDisable(!editable);
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        String status = filterStatus.getValue();
        filteredPoints.setPredicate(p -> {
            boolean textMatch = text.isEmpty()
                || p.getName().toLowerCase().contains(text)
                || (p.getAddress() != null && p.getAddress().toLowerCase().contains(text))
                || (p.getPhone() != null && p.getPhone().contains(text));
            boolean statusMatch = status == null || status.equals("Все")
                || (status.equals("Активен") && p.isActive())
                || (status.equals("Неактивен") && !p.isActive());
            return textMatch && statusMatch;
        });
    }

    private void populateForm(ReceptionPoint p) {
        editingPoint = p;
        formTitle.setText("Просмотр: " + p.getName());
        nameField.setText(p.getName());
        addressField.setText(p.getAddress());
        phoneField.setText(p.getPhone());
        hoursField.setText(p.getWorkingHours());
        activeCheck.setSelected(p.isActive());
    }

    @FXML
    private void handleNew() {
        editingPoint = null;
        formTitle.setText("Новый пункт приёма");
        nameField.clear(); addressField.clear(); phoneField.clear(); hoursField.clear();
        activeCheck.setSelected(true);
        table.getSelectionModel().clearSelection();
        setFormEditable(true);
        nameField.requestFocus();
    }

    @FXML
    private void handleEdit() {
        ReceptionPoint selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Внимание", "Выберите пункт приёма для редактирования");
            return;
        }
        populateForm(selected);
        formTitle.setText("Редактирование: " + selected.getName());
        setFormEditable(true);
        nameField.requestFocus();
    }

    @FXML
    private void handleSave() {
        try {
            String name    = nameField.getText().trim();
            String address = addressField.getText().trim();
            String phone   = phoneField.getText().trim();
            String hours   = hoursField.getText().trim();

            if (editingPoint == null) {
                service.create(name, address, phone, hours);
                AlertHelper.showInfo("Успех", "Пункт приёма добавлен");
            } else {
                editingPoint.setName(name);
                editingPoint.setAddress(address);
                editingPoint.setPhone(phone);
                editingPoint.setWorkingHours(hours);
                editingPoint.setActive(activeCheck.isSelected());
                service.update(editingPoint);
                AlertHelper.showInfo("Успех", "Пункт приёма обновлён");
            }
            handleClear();
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleDeactivate() {
        ReceptionPoint selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите пункт приёма"); return; }
        if (AlertHelper.showConfirm("Подтверждение", "Деактивировать пункт «" + selected.getName() + "»?")) {
            service.deactivate(selected.getId());
            refresh();
        }
    }

    @FXML
    private void handleClear() {
        editingPoint = null;
        formTitle.setText("Новый пункт приёма");
        nameField.clear(); addressField.clear(); phoneField.clear(); hoursField.clear();
        activeCheck.setSelected(true);
        table.getSelectionModel().clearSelection();
        setFormEditable(false);
    }
}
