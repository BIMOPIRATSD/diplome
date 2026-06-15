package com.example.diplom.service;

import com.example.diplom.dao.MaterialReceiptDao;
import com.example.diplom.dao.TransactionDao;
import com.example.diplom.dao.UserDao;
import com.example.diplom.model.MaterialReceipt;
import com.example.diplom.model.ReceiptItem;
import com.example.diplom.model.Transaction;

import java.util.List;
import java.util.Optional;

public class MaterialReceiptService {

    private final MaterialReceiptDao receiptDao = new MaterialReceiptDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final UserDao userDao = new UserDao();

    public List<MaterialReceipt> getAll()                     { return receiptDao.findAll(); }
    public List<MaterialReceipt> getByClient(int clientId)    { return receiptDao.findByClient(clientId); }
    public Optional<MaterialReceipt> findById(int id)         { return receiptDao.findById(id); }

    public MaterialReceipt create(MaterialReceipt receipt) {
        if (receipt.getItems().isEmpty())
            throw new IllegalArgumentException("Добавьте хотя бы один материал в акт");

        double total = receipt.getItems().stream()
                .mapToDouble(ReceiptItem::getAmount).sum();
        receipt.setTotalAmount(total);

        MaterialReceipt saved = receiptDao.save(receipt);

        if (receipt.getClientId() != null) {
            int points = (int) (total / 10);
            userDao.updateEcoPoints(receipt.getClientId(), points);

            Transaction tx = new Transaction();
            tx.setUserId(receipt.getClientId());
            tx.setReceiptId(saved.getId());
            tx.setAmount(total);
            tx.setEcoPoints(points);
            tx.setType("PAYMENT");
            tx.setDescription("Приём вторсырья, акт №" + saved.getId());
            transactionDao.save(tx);
        }
        return saved;
    }
}
