package com.example.diplom.controller;

import com.example.diplom.model.Material;
import com.example.diplom.model.Role;
import com.example.diplom.model.User;
import com.example.diplom.service.MaterialService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MaterialsController implements TabController {

    @FXML private TableView<Material> table;
    @FXML private TableColumn<Material, String> colName;
    @FXML private TableColumn<Material, String> colCategory;
    @FXML private TableColumn<Material, String> colPrice;
    @FXML private TableColumn<Material, String> colStatus;
    @FXML private TableColumn<Material, String> colDesc;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterStatus;

    @FXML private TextField nameField;
    @FXML private TextField categoryField;
    @FXML private TextField priceField;
    @FXML private TextArea descArea;
    @FXML private CheckBox activeCheck;
    @FXML private Label formTitle;
    @FXML private Button saveBtn;
    @FXML private Button newBtn;
    @FXML private Button editBtn;
    @FXML private Button deactivateBtn;

    private final MaterialService service = new MaterialService();
    private User currentUser;
    private Material editingMaterial;

    private final ObservableList<Material> allMaterials = FXCollections.observableArrayList();
    private FilteredList<Material> filteredMaterials;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f ₽/кг", c.getValue().getPricePerKg())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isActive() ? "Активен" : "Неактивен"));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));

        filteredMaterials = new FilteredList<>(allMaterials, p -> true);
        SortedList<Material> sorted = new SortedList<>(filteredMaterials);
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
            allMaterials.setAll(service.getAll());
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
        boolean editable = currentUser != null && currentUser.getRole() != Role.CLIENT;
        if (saveBtn != null) saveBtn.setVisible(editable);
        if (newBtn != null) newBtn.setVisible(editable);
        if (editBtn != null) editBtn.setVisible(editable);
        if (deactivateBtn != null) deactivateBtn.setVisible(editable);
    }

    private void setFormEditable(boolean editable) {
        nameField.setEditable(editable);
        categoryField.setEditable(editable);
        priceField.setEditable(editable);
        descArea.setEditable(editable);
        activeCheck.setDisable(!editable);
        saveBtn.setDisable(!editable);
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        String status = filterStatus.getValue();
        filteredMaterials.setPredicate(m -> {
            boolean textMatch = text.isEmpty()
                || m.getName().toLowerCase().contains(text)
                || (m.getCategory() != null && m.getCategory().toLowerCase().contains(text))
                || (m.getDescription() != null && m.getDescription().toLowerCase().contains(text));
            boolean statusMatch = status == null || status.equals("Все")
                || (status.equals("Активен") && m.isActive())
                || (status.equals("Неактивен") && !m.isActive());
            return textMatch && statusMatch;
        });
    }

    private void populateForm(Material m) {
        editingMaterial = m;
        formTitle.setText("Просмотр: " + m.getName());
        nameField.setText(m.getName());
        categoryField.setText(m.getCategory());
        priceField.setText(String.valueOf(m.getPricePerKg()));
        descArea.setText(m.getDescription());
        activeCheck.setSelected(m.isActive());
    }

    @FXML
    private void handleNew() {
        editingMaterial = null;
        formTitle.setText("Новый материал");
        nameField.clear(); categoryField.clear(); priceField.clear();
        descArea.clear(); activeCheck.setSelected(true);
        table.getSelectionModel().clearSelection();
        setFormEditable(true);
        nameField.requestFocus();
    }

    @FXML
    private void handleEdit() {
        Material selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("Внимание", "Выберите материал для редактирования");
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
            String name     = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price    = Double.parseDouble(priceField.getText().trim());
            String desc     = descArea.getText().trim();

            if (editingMaterial == null) {
                service.create(name, desc, category, price);
                AlertHelper.showInfo("Успех", "Материал добавлен");
            } else {
                editingMaterial.setName(name);
                editingMaterial.setCategory(category);
                editingMaterial.setPricePerKg(price);
                editingMaterial.setDescription(desc);
                editingMaterial.setActive(activeCheck.isSelected());
                service.update(editingMaterial);
                AlertHelper.showInfo("Успех", "Материал обновлён");
            }
            handleClear();
            refresh();
        } catch (NumberFormatException e) {
            AlertHelper.showError("Ошибка", "Некорректная цена");
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleDeactivate() {
        Material selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите материал"); return; }
        if (AlertHelper.showConfirm("Подтверждение", "Деактивировать материал «" + selected.getName() + "»?")) {
            service.deactivate(selected.getId());
            refresh();
        }
    }

    @FXML
    private void handleClear() {
        editingMaterial = null;
        formTitle.setText("Новый материал");
        nameField.clear(); categoryField.clear(); priceField.clear();
        descArea.clear(); activeCheck.setSelected(true);
        table.getSelectionModel().clearSelection();
        setFormEditable(false);
    }
}
