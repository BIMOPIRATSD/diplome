package com.example.diplom.service;

import com.example.diplom.dao.ClientRequestDao;
import com.example.diplom.dao.MaterialDao;
import com.example.diplom.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRequestService {

    private final ClientRequestDao dao = new ClientRequestDao();
    private final MaterialReceiptService receiptService = new MaterialReceiptService();
    private final MaterialDao materialDao = new MaterialDao();

    public List<ClientRequest> getAll()                   { return dao.findAll(); }
    public List<ClientRequest> getByClient(int clientId)  { return dao.findByClient(clientId); }
    public List<ClientRequest> getByDriver(int driverId)  { return dao.findByDriver(driverId); }
    public List<ClientRequest> getPending()               { return dao.findPending(); }
    public Optional<ClientRequest> findById(int id)       { return dao.findById(id); }

    public ClientRequest create(ClientRequest request) {
        if (request.getPickupAddress() == null || request.getPickupAddress().isBlank())
            throw new IllegalArgumentException("Адрес вывоза обязателен");
        if (request.getItems().isEmpty())
            throw new IllegalArgumentException("Добавьте хотя бы один вид вторсырья");
        request.setStatus(RequestStatus.PENDING);
        return dao.save(request);
    }

    public void assignDriver(int requestId, int driverId) {
        dao.updateStatus(requestId, RequestStatus.ASSIGNED, driverId);
    }

    public void updateStatus(int requestId, RequestStatus status) {
        dao.updateStatus(requestId, status, null);
    }

    public void completeWithReceipt(int requestId, int operatorId) {
        ClientRequest req = dao.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (req.getReceptionPointId() == null)
            throw new IllegalArgumentException("Для завершения укажите пункт приёма в заявке");

        List<ReceiptItem> receiptItems = new ArrayList<>();
        for (RequestItem ri : req.getItems()) {
            double weight = ri.getActualWeight() != null ? ri.getActualWeight()
                          : ri.getEstimatedWeight() != null ? ri.getEstimatedWeight() : 0.0;
            if (weight <= 0) continue;
            materialDao.findById(ri.getMaterialId()).ifPresent(mat -> {
                receiptItems.add(new ReceiptItem(
                        ri.getMaterialId(), mat.getName(), weight, mat.getPricePerKg()));
            });
        }

        if (!receiptItems.isEmpty()) {
            MaterialReceipt receipt = new MaterialReceipt();
            receipt.setOperatorId(operatorId);
            receipt.setClientId(req.getClientId());
            receipt.setReceptionPointId(req.getReceptionPointId());
            receipt.setRequestId(requestId);
            receipt.setItems(receiptItems);
            receiptService.create(receipt);
        }

        dao.updateStatus(requestId, RequestStatus.COMPLETED, null);
    }

    public void cancel(int requestId) {
        dao.updateStatus(requestId, RequestStatus.CANCELLED, null);
    }

    public void delete(int requestId) {
        dao.delete(requestId);
    }
}
