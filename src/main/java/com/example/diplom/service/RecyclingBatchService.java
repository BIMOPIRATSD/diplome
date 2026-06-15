package com.example.diplom.service;

import com.example.diplom.dao.RecyclingBatchDao;
import com.example.diplom.model.BatchStatus;
import com.example.diplom.model.RecyclingBatch;

import java.util.List;
import java.util.Optional;

public class RecyclingBatchService {

    private final RecyclingBatchDao dao = new RecyclingBatchDao();

    public List<RecyclingBatch> getAll()              { return dao.findAll(); }
    public Optional<RecyclingBatch> findById(int id)  { return dao.findById(id); }

    public RecyclingBatch create(RecyclingBatch batch) {
        if (batch.getTotalWeight() <= 0)
            throw new IllegalArgumentException("Вес партии должен быть больше нуля");
        if (batch.getRecyclerName() == null || batch.getRecyclerName().isBlank())
            throw new IllegalArgumentException("Укажите переработчика");
        batch.setStatus(BatchStatus.PREPARED);
        return dao.save(batch);
    }

    public void advanceStatus(int id) {
        RecyclingBatch b = dao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Партия не найдена"));
        BatchStatus next = switch (b.getStatus()) {
            case PREPARED -> BatchStatus.SENT;
            case SENT     -> BatchStatus.ACCEPTED;
            case ACCEPTED -> BatchStatus.COMPLETED;
            case COMPLETED -> throw new IllegalStateException("Партия уже завершена");
        };
        dao.updateStatus(id, next);
    }

    public void delete(int id) { dao.delete(id); }
}
