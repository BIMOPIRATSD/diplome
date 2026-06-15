package com.example.diplom.controller;

import com.example.diplom.model.*;
import com.example.diplom.service.MaterialReceiptService;
import com.example.diplom.service.MaterialService;
import com.example.diplom.service.ReceptionPointService;
import com.example.diplom.service.UserService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;

public class ReceiptsController implements TabController {

    @FXML private TableView<MaterialReceipt> table;
    @FXML private TableColumn<MaterialReceipt, String> colId;
    @FXML private TableColumn<MaterialReceipt, String> colDate;
    @FXML private TableColumn<MaterialReceipt, String> colOperator;
    @FXML private TableColumn<MaterialReceipt, String> colClient;
    @FXML private TableColumn<MaterialReceipt, String> colPoint;
    @FXML private TableColumn<MaterialReceipt, String> colAmount;

    @FXML private TextField searchField;

    @FXML private ComboBox<User> clientCombo;
    @FXML private ComboBox<ReceptionPoint> pointCombo;
    @FXML private TextArea notesArea;
    @FXML private ComboBox<Material> materialCombo;
    @FXML private TextField weightField;
    @FXML private TableView<ReceiptItem> itemsTable;
    @FXML private TableColumn<ReceiptItem, String> colItemMat;
    @FXML private TableColumn<ReceiptItem, String> colItemWeight;
    @FXML private TableColumn<ReceiptItem, String> colItemPrice;
    @FXML private TableColumn<ReceiptItem, String> colItemAmount;
    @FXML private Label totalLabel;

    private final MaterialReceiptService service = new MaterialReceiptService();
    private final MaterialService materialService = new MaterialService();
    private final ReceptionPointService pointService = new ReceptionPointService();
    private final UserService userService = new UserService();

    private User currentUser;
    private final ObservableList<ReceiptItem> items = FXCollections.observableArrayList();

    private final ObservableList<MaterialReceipt> allReceipts = FXCollections.observableArrayList();
    private FilteredList<MaterialReceipt> filteredReceipts;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getReceiptDate() != null ? c.getValue().getReceiptDate().toString() : ""));
        colOperator.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOperatorName()));
        colClient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientName()));
        colPoint.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReceptionPointName()));
        colAmount.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f ₽", c.getValue().getTotalAmount())));

        filteredReceipts = new FilteredList<>(allReceipts, p -> true);
        SortedList<MaterialReceipt> sorted = new SortedList<>(filteredReceipts);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        searchField.textProperty().addListener((obs, o, n) -> updateFilter());

        if (colItemMat != null) {
            colItemMat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaterialName()));
            colItemWeight.setCellValueFactory(c -> new SimpleStringProperty(
                    String.format("%.3f кг", c.getValue().getWeight())));
            colItemPrice.setCellValueFactory(c -> new SimpleStringProperty(
                    String.format("%.2f ₽/кг", c.getValue().getPricePerKg())));
            colItemAmount.setCellValueFactory(c -> new SimpleStringProperty(
                    String.format("%.2f ₽", c.getValue().getAmount())));
            itemsTable.setItems(items);
        }
    }

    @Override
    public void refresh() {
        try {
            if (currentUser.getRole() == Role.CLIENT) {
                allReceipts.setAll(service.getByClient(currentUser.getId()));
            } else {
                allReceipts.setAll(service.getAll());
            }
            if (clientCombo != null)
                clientCombo.setItems(FXCollections.observableArrayList(userService.getClients()));
            if (pointCombo != null)
                pointCombo.setItems(FXCollections.observableArrayList(pointService.getActive()));
            if (materialCombo != null)
                materialCombo.setItems(FXCollections.observableArrayList(materialService.getActive()));
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        filteredReceipts.setPredicate(r -> text.isEmpty()
            || (r.getClientName() != null && r.getClientName().toLowerCase().contains(text))
            || (r.getOperatorName() != null && r.getOperatorName().toLowerCase().contains(text))
            || (r.getReceptionPointName() != null && r.getReceptionPointName().toLowerCase().contains(text))
            || String.valueOf(r.getId()).contains(text));
    }

    @FXML
    private void handleResetFilter() {
        searchField.clear();
    }

    @FXML
    private void handleAddItem() {
        Material mat = materialCombo.getValue();
        if (mat == null) { AlertHelper.showWarning("Внимание", "Выберите материал"); return; }
        try {
            double weight = Double.parseDouble(weightField.getText().trim());
            if (weight <= 0) throw new NumberFormatException();
            ReceiptItem item = new ReceiptItem(mat.getId(), mat.getName(), weight, mat.getPricePerKg());
            items.add(item);
            updateTotal();
            materialCombo.setValue(null);
            weightField.clear();
        } catch (NumberFormatException e) {
            AlertHelper.showError("Ошибка", "Введите корректный вес (больше 0)");
        }
    }

    @FXML
    private void handleRemoveItem() {
        ReceiptItem sel = itemsTable.getSelectionModel().getSelectedItem();
        if (sel != null) { items.remove(sel); updateTotal(); }
    }

    @FXML
    private void handleCreateReceipt() {
        try {
            if (items.isEmpty()) throw new IllegalArgumentException("Добавьте хотя бы один материал");
            ReceptionPoint point = pointCombo.getValue();
            if (point == null) throw new IllegalArgumentException("Выберите пункт приёма");

            MaterialReceipt receipt = new MaterialReceipt();
            receipt.setOperatorId(currentUser.getId());
            receipt.setReceptionPointId(point.getId());
            User client = clientCombo.getValue();
            if (client != null) receipt.setClientId(client.getId());
            receipt.setNotes(notesArea.getText());
            receipt.setItems(new ArrayList<>(items));

            MaterialReceipt saved = service.create(receipt);
            AlertHelper.showInfo("Успех",
                    String.format("Акт приёма №%d создан. Итого: %.2f ₽", saved.getId(), saved.getTotalAmount()));
            items.clear();
            notesArea.clear();
            clientCombo.setValue(null);
            updateTotal();
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void updateTotal() {
        double total = items.stream().mapToDouble(ReceiptItem::getAmount).sum();
        if (totalLabel != null)
            totalLabel.setText(String.format("Итого: %.2f ₽", total));
    }
}
