package com.example.diplom.controller;

import com.example.diplom.model.*;
import com.example.diplom.service.MaterialService;
import com.example.diplom.service.ReceptionPointService;
import com.example.diplom.service.RecyclingBatchService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RecyclingBatchesController implements TabController {

    @FXML private TableView<RecyclingBatch> table;
    @FXML private TableColumn<RecyclingBatch, String> colId;
    @FXML private TableColumn<RecyclingBatch, String> colMaterial;
    @FXML private TableColumn<RecyclingBatch, String> colPoint;
    @FXML private TableColumn<RecyclingBatch, String> colWeight;
    @FXML private TableColumn<RecyclingBatch, String> colRecycler;
    @FXML private TableColumn<RecyclingBatch, String> colStatus;
    @FXML private TableColumn<RecyclingBatch, String> colDate;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterStatus;

    @FXML private ComboBox<Material> materialCombo;
    @FXML private ComboBox<ReceptionPoint> pointCombo;
    @FXML private TextField weightField;
    @FXML private TextField recyclerField;
    @FXML private TextField contractField;
    @FXML private DatePicker sentDatePicker;
    @FXML private TextArea notesArea;

    private final RecyclingBatchService service = new RecyclingBatchService();
    private final MaterialService materialService = new MaterialService();
    private final ReceptionPointService pointService = new ReceptionPointService();
    private User currentUser;

    private final ObservableList<RecyclingBatch> allBatches = FXCollections.observableArrayList();
    private FilteredList<RecyclingBatch> filteredBatches;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colMaterial.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaterialName()));
        colPoint.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReceptionPointName()));
        colWeight.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.3f кг", c.getValue().getTotalWeight())));
        colRecycler.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecyclerName()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        colDate.setCellValueFactory(c -> {
            var d = c.getValue().getSentDate();
            return new SimpleStringProperty(d != null ? d.toString() : "—");
        });

        filteredBatches = new FilteredList<>(allBatches, p -> true);
        SortedList<RecyclingBatch> sorted = new SortedList<>(filteredBatches);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        ObservableList<String> statusOptions = FXCollections.observableArrayList("Все статусы");
        for (BatchStatus s : BatchStatus.values()) statusOptions.add(s.getDisplayName());
        filterStatus.setItems(statusOptions);
        filterStatus.setValue("Все статусы");

        searchField.textProperty().addListener((obs, o, n) -> updateFilter());
        filterStatus.valueProperty().addListener((obs, o, n) -> updateFilter());
    }

    @Override
    public void refresh() {
        try {
            allBatches.setAll(service.getAll());
            materialCombo.setItems(FXCollections.observableArrayList(materialService.getActive()));
            pointCombo.setItems(FXCollections.observableArrayList(pointService.getActive()));
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        String status = filterStatus.getValue();
        filteredBatches.setPredicate(b -> {
            boolean textMatch = text.isEmpty()
                || (b.getMaterialName() != null && b.getMaterialName().toLowerCase().contains(text))
                || (b.getRecyclerName() != null && b.getRecyclerName().toLowerCase().contains(text))
                || (b.getReceptionPointName() != null && b.getReceptionPointName().toLowerCase().contains(text))
                || String.valueOf(b.getId()).contains(text);
            boolean statusMatch = status == null || status.equals("Все статусы")
                || b.getStatus().getDisplayName().equals(status);
            return textMatch && statusMatch;
        });
    }

    @FXML
    private void handleResetFilter() {
        searchField.clear();
        filterStatus.setValue("Все статусы");
    }

    @FXML
    private void handleCreate() {
        try {
            Material mat = materialCombo.getValue();
            ReceptionPoint point = pointCombo.getValue();
            if (mat == null) throw new IllegalArgumentException("Выберите материал");
            if (point == null) throw new IllegalArgumentException("Выберите пункт приёма");
            double weight = Double.parseDouble(weightField.getText().trim());
            String recycler = recyclerField.getText().trim();

            RecyclingBatch batch = new RecyclingBatch();
            batch.setOperatorId(currentUser.getId());
            batch.setMaterialId(mat.getId());
            batch.setReceptionPointId(point.getId());
            batch.setTotalWeight(weight);
            batch.setRecyclerName(recycler);
            batch.setRecyclerContract(contractField.getText().trim());
            batch.setSentDate(sentDatePicker.getValue());
            batch.setNotes(notesArea.getText());

            service.create(batch);
            AlertHelper.showInfo("Успех", "Партия создана");
            clearForm();
            refresh();
        } catch (NumberFormatException e) {
            AlertHelper.showError("Ошибка", "Некорректный вес");
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleAdvanceStatus() {
        RecyclingBatch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите партию"); return; }
        try {
            service.advanceStatus(selected.getId());
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        RecyclingBatch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите партию"); return; }
        if (AlertHelper.showConfirm("Подтверждение", "Удалить партию №" + selected.getId() + "?")) {
            service.delete(selected.getId());
            refresh();
        }
    }

    private void clearForm() {
        materialCombo.setValue(null); pointCombo.setValue(null);
        weightField.clear(); recyclerField.clear(); contractField.clear();
        sentDatePicker.setValue(null); notesArea.clear();
    }
}
