package com.example.diplom.controller;

import com.example.diplom.model.User;
import com.example.diplom.service.ReportService;
import com.example.diplom.util.AlertHelper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportsController implements TabController {

    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;
    @FXML private TableView<Map.Entry<String, Double>> materialTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> colMatName;
    @FXML private TableColumn<Map.Entry<String, Double>, String> colMatWeight;
    @FXML private Spinner<Integer> yearSpinner;
    @FXML private TableView<Map.Entry<String, Double>> revenueTable;
    @FXML private TableColumn<Map.Entry<String, Double>, String> colRevMonth;
    @FXML private TableColumn<Map.Entry<String, Double>, String> colRevAmount;

    private final ReportService reportService = new ReportService();
    private User currentUser;

    private Map<String, Double> lastMaterialStats = new LinkedHashMap<>();
    private Map<String, Double> lastMonthlyRevenue = new LinkedHashMap<>();

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        fromDate.setValue(LocalDate.now().withDayOfMonth(1));
        toDate.setValue(LocalDate.now());

        if (yearSpinner != null) {
            yearSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                    2020, 2030, LocalDate.now().getYear()));
        }

        colMatName.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getKey()));
        colMatWeight.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("%.3f кг", c.getValue().getValue())));

        if (colRevMonth != null) {
            colRevMonth.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getKey()));
            colRevAmount.setCellValueFactory(c ->
                    new SimpleStringProperty(String.format("%.2f ₽", c.getValue().getValue())));
        }
    }

    @Override
    public void refresh() {
        loadMaterialStats();
        loadRevenue();
    }

    @FXML
    private void loadMaterialStats() {
        try {
            LocalDate from = fromDate.getValue();
            LocalDate to   = toDate.getValue();
            if (from == null || to == null) return;
            lastMaterialStats = reportService.getMaterialStats(from, to);
            materialTable.setItems(FXCollections.observableArrayList(lastMaterialStats.entrySet()));
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void loadRevenue() {
        if (yearSpinner == null || revenueTable == null) return;
        try {
            int year = yearSpinner.getValue();
            lastMonthlyRevenue = reportService.getMonthlyRevenue(year);
            revenueTable.setItems(FXCollections.observableArrayList(lastMonthlyRevenue.entrySet()));
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleExportPdf() {
        try {
            // Убеждаемся, что данные загружены
            if (lastMaterialStats.isEmpty()) loadMaterialStats();
            if (lastMonthlyRevenue.isEmpty()) loadRevenue();

            LocalDate from = fromDate.getValue() != null ? fromDate.getValue() : LocalDate.now().withDayOfMonth(1);
            LocalDate to   = toDate.getValue()   != null ? toDate.getValue()   : LocalDate.now();
            int year = yearSpinner != null ? yearSpinner.getValue() : LocalDate.now().getYear();

            Path saved = reportService.exportToPdf(lastMaterialStats, from, to, lastMonthlyRevenue, year);
            AlertHelper.showInfo("PDF сохранён", "Файл сохранён на рабочем столе:\n" + saved.getFileName());
        } catch (Exception e) {
            AlertHelper.showError("Ошибка экспорта", e.getMessage());
        }
    }
}
