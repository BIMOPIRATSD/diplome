package com.example.diplom.controller;

import com.example.diplom.model.*;
import com.example.diplom.service.ClientRequestService;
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
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClientRequestsController implements TabController {

    @FXML private TableView<ClientRequest> table;
    @FXML private TableColumn<ClientRequest, String> colId;
    @FXML private TableColumn<ClientRequest, String> colClient;
    @FXML private TableColumn<ClientRequest, String> colStatus;
    @FXML private TableColumn<ClientRequest, String> colAddress;
    @FXML private TableColumn<ClientRequest, String> colDate;
    @FXML private TableColumn<ClientRequest, String> colDriver;
    @FXML private TableColumn<ClientRequest, String> colPoint;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterStatus;

    @FXML private VBox formPanel;
    @FXML private TextField addressField;
    @FXML private DatePicker datePicker;
    @FXML private TextArea notesArea;
    @FXML private ComboBox<ReceptionPoint> pointCombo;
    @FXML private ComboBox<Material> materialCombo;
    @FXML private TextField weightField;
    @FXML private TableView<RequestItem> itemsTable;
    @FXML private TableColumn<RequestItem, String> colItemMat;
    @FXML private TableColumn<RequestItem, String> colItemWeight;

    @FXML private ComboBox<User> driverCombo;
    @FXML private ComboBox<RequestStatus> statusCombo;
    @FXML private VBox adminPanel;

    private final ClientRequestService service = new ClientRequestService();
    private final MaterialService materialService = new MaterialService();
    private final ReceptionPointService pointService = new ReceptionPointService();
    private final UserService userService = new UserService();

    private User currentUser;
    private final ObservableList<RequestItem> items = FXCollections.observableArrayList();

    private final ObservableList<ClientRequest> allRequests = FXCollections.observableArrayList();
    private FilteredList<ClientRequest> filteredRequests;

    @Override
    public void setCurrentUser(User user) { this.currentUser = user; }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colClient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientName()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDisplayName()));
        colAddress.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPickupAddress()));
        colDate.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getScheduledDate();
            return new SimpleStringProperty(d != null ? d.toString() : "");
        });
        colDriver.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDriverName()));
        colPoint.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReceptionPointName()));

        filteredRequests = new FilteredList<>(allRequests, p -> true);
        SortedList<ClientRequest> sorted = new SortedList<>(filteredRequests);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        ObservableList<String> statusOptions = FXCollections.observableArrayList("Все статусы");
        for (RequestStatus s : RequestStatus.values()) statusOptions.add(s.getDisplayName());
        filterStatus.setItems(statusOptions);
        filterStatus.setValue("Все статусы");

        searchField.textProperty().addListener((obs, o, n) -> updateFilter());
        filterStatus.valueProperty().addListener((obs, o, n) -> updateFilter());

        if (colItemMat != null) {
            colItemMat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaterialName()));
            colItemWeight.setCellValueFactory(c -> {
                Double w = c.getValue().getEstimatedWeight();
                return new SimpleStringProperty(w != null ? w + " кг" : "—");
            });
            itemsTable.setItems(items);
        }
    }

    @Override
    public void refresh() {
        try {
            List<ClientRequest> list;
            Role role = currentUser.getRole();
            if (role == Role.CLIENT) {
                list = service.getByClient(currentUser.getId());
            } else if (role == Role.DRIVER) {
                list = service.getByDriver(currentUser.getId());
            } else {
                list = service.getAll();
            }
            allRequests.setAll(list);

            if (pointCombo != null)
                pointCombo.setItems(FXCollections.observableArrayList(pointService.getActive()));
            if (materialCombo != null)
                materialCombo.setItems(FXCollections.observableArrayList(materialService.getActive()));
            if (driverCombo != null)
                driverCombo.setItems(FXCollections.observableArrayList(userService.getDrivers()));
            if (statusCombo != null)
                statusCombo.setItems(FXCollections.observableArrayList(RequestStatus.values()));

            boolean isClient = role == Role.CLIENT;
            if (formPanel != null) formPanel.setVisible(true);
            if (adminPanel != null) adminPanel.setVisible(!isClient);
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    private void updateFilter() {
        String text = searchField.getText().toLowerCase().trim();
        String status = filterStatus.getValue();
        filteredRequests.setPredicate(r -> {
            boolean textMatch = text.isEmpty()
                || (r.getClientName() != null && r.getClientName().toLowerCase().contains(text))
                || (r.getPickupAddress() != null && r.getPickupAddress().toLowerCase().contains(text))
                || (r.getDriverName() != null && r.getDriverName().toLowerCase().contains(text))
                || String.valueOf(r.getId()).contains(text);
            boolean statusMatch = status == null || status.equals("Все статусы")
                || r.getStatus().getDisplayName().equals(status);
            return textMatch && statusMatch;
        });
    }

    @FXML
    private void handleResetFilter() {
        searchField.clear();
        filterStatus.setValue("Все статусы");
    }

    @FXML
    private void handleAddItem() {
        Material mat = materialCombo.getValue();
        if (mat == null) { AlertHelper.showWarning("Внимание", "Выберите материал"); return; }
        Double weight = null;
        if (!weightField.getText().isBlank()) {
            try { weight = Double.parseDouble(weightField.getText().trim()); }
            catch (NumberFormatException e) { AlertHelper.showError("Ошибка", "Некорректный вес"); return; }
        }
        items.add(new RequestItem(mat.getId(), mat.getName(), weight));
        materialCombo.setValue(null);
        weightField.clear();
    }

    @FXML
    private void handleRemoveItem() {
        RequestItem sel = itemsTable.getSelectionModel().getSelectedItem();
        if (sel != null) items.remove(sel);
    }

    @FXML
    private void handleCreateRequest() {
        try {
            if (addressField.getText().isBlank())
                throw new IllegalArgumentException("Введите адрес вывоза");
            ClientRequest req = new ClientRequest();
            req.setClientId(currentUser.getId());
            req.setPickupAddress(addressField.getText().trim());
            req.setScheduledDate(datePicker.getValue());
            req.setNotes(notesArea.getText());
            if (pointCombo.getValue() != null)
                req.setReceptionPointId(pointCombo.getValue().getId());
            req.setItems(new ArrayList<>(items));
            service.create(req);
            AlertHelper.showInfo("Успех", "Заявка создана");
            clearForm();
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleAssignDriver() {
        ClientRequest selected = table.getSelectionModel().getSelectedItem();
        User driver = driverCombo.getValue();
        if (selected == null || driver == null) {
            AlertHelper.showWarning("Внимание", "Выберите заявку и водителя");
            return;
        }
        service.assignDriver(selected.getId(), driver.getId());
        refresh();
    }

    @FXML
    private void handleUpdateStatus() {
        ClientRequest selected = table.getSelectionModel().getSelectedItem();
        RequestStatus status = statusCombo.getValue();
        if (selected == null || status == null) {
            AlertHelper.showWarning("Внимание", "Выберите заявку и статус");
            return;
        }
        try {
            if (status == RequestStatus.COMPLETED) {
                service.completeWithReceipt(selected.getId(), currentUser.getId());
            } else {
                service.updateStatus(selected.getId(), status);
            }
            refresh();
        } catch (Exception e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    @FXML
    private void handleCancelRequest() {
        ClientRequest selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Внимание", "Выберите заявку"); return; }
        if (AlertHelper.showConfirm("Подтверждение", "Отменить заявку №" + selected.getId() + "?")) {
            service.cancel(selected.getId());
            refresh();
        }
    }

    private void clearForm() {
        addressField.clear();
        datePicker.setValue(null);
        notesArea.clear();
        items.clear();
    }
}
