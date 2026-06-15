package com.example.diplom.controller;

import com.example.diplom.model.User;
import com.example.diplom.service.ReportService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Map;

public class DashboardController implements TabController {

    @FXML private Label totalUsersLabel;
    @FXML private Label totalClientsLabel;
    @FXML private Label pendingRequestsLabel;
    @FXML private Label receiptsTodayLabel;
    @FXML private Label amountTodayLabel;
    @FXML private Label amountMonthLabel;
    @FXML private Label activeBatchesLabel;
    @FXML private Label welcomeLabel;

    private final ReportService reportService = new ReportService();
    private User currentUser;

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @Override
    public void refresh() {
        if (currentUser != null)
            welcomeLabel.setText("Добро пожаловать, " + currentUser.getFirstName() + "!");
        try {
            Map<String, Object> stats = reportService.getDashboardStats();
            set(totalUsersLabel,    stats.get("totalUsers"));
            set(totalClientsLabel,  stats.get("totalClients"));
            set(pendingRequestsLabel, stats.get("pendingRequests"));
            set(receiptsTodayLabel, stats.get("receiptsToday"));
            amountTodayLabel.setText(String.format("%.2f ₽", stats.get("totalAmountToday")));
            amountMonthLabel.setText(String.format("%.2f ₽", stats.get("totalAmountMonth")));
            set(activeBatchesLabel, stats.get("activeBatches"));
        } catch (Exception e) {
            welcomeLabel.setText("Нет подключения к БД: " + e.getMessage());
        }
    }

    private void set(Label label, Object val) {
        if (label != null && val != null) label.setText(val.toString());
    }
}
