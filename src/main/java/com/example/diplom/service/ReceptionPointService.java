package com.example.diplom.service;

import com.example.diplom.dao.ReceptionPointDao;
import com.example.diplom.model.ReceptionPoint;

import java.util.List;
import java.util.Optional;

public class ReceptionPointService {

    private final ReceptionPointDao dao = new ReceptionPointDao();

    public List<ReceptionPoint> getAll()        { return dao.findAll(); }
    public List<ReceptionPoint> getActive()     { return dao.findActive(); }
    public Optional<ReceptionPoint> findById(int id) { return dao.findById(id); }

    public ReceptionPoint create(String name, String address, String phone, String hours) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Название пункта обязательно");
        if (address == null || address.isBlank())
            throw new IllegalArgumentException("Адрес обязателен");
        ReceptionPoint p = new ReceptionPoint(name.trim(), address.trim(), phone, hours);
        return dao.save(p);
    }

    public void update(ReceptionPoint p) {
        if (p.getName() == null || p.getName().isBlank())
            throw new IllegalArgumentException("Название пункта обязательно");
        dao.update(p);
    }

    public void deactivate(int id) { dao.delete(id); }
}
