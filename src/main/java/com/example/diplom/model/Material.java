package com.example.diplom.model;

public class Material {
    private int id;
    private String name;
    private String description;
    private String category;
    private double pricePerKg;
    private boolean active;

    public Material() {}

    public Material(String name, String description, String category, double pricePerKg) {
        this.name        = name;
        this.description = description;
        this.category    = category;
        this.pricePerKg  = pricePerKg;
        this.active      = true;
    }

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getName()          { return name; }
    public void setName(String v)    { this.name = v; }

    public String getDescription()        { return description; }
    public void setDescription(String v)  { this.description = v; }

    public String getCategory()           { return category; }
    public void setCategory(String v)     { this.category = v; }

    public double getPricePerKg()         { return pricePerKg; }
    public void setPricePerKg(double v)   { this.pricePerKg = v; }

    public boolean isActive()             { return active; }
    public void setActive(boolean v)      { this.active = v; }

    @Override
    public String toString() { return name; }
}
