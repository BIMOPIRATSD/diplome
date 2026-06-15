package com.example.diplom.service;

import com.example.diplom.dao.MaterialDao;
import com.example.diplom.model.Material;

import java.util.List;
import java.util.Optional;

public class MaterialService {

    private final MaterialDao dao = new MaterialDao();

    public List<Material> getAll()          { return dao.findAll(); }
    public List<Material> getActive()       { return dao.findActive(); }
    public Optional<Material> findById(int id) { return dao.findById(id); }

    public Material create(String name, String description, String category, double pricePerKg) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Название материала обязательно");
        if (pricePerKg < 0)
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        Material m = new Material(name.trim(), description, category, pricePerKg);
        return dao.save(m);
    }

    public void update(Material m) {
        if (m.getName() == null || m.getName().isBlank())
            throw new IllegalArgumentException("Название материала обязательно");
        dao.update(m);
    }

    public void deactivate(int id) { dao.delete(id); }
}
