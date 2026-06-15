package com.example.diplom.model;

public class ReceiptItem {
    private int id;
    private int receiptId;
    private int materialId;
    private String materialName;
    private double weight;
    private double pricePerKg;
    private double amount;

    public ReceiptItem() {}

    public ReceiptItem(int materialId, String materialName, double weight, double pricePerKg) {
        this.materialId   = materialId;
        this.materialName = materialName;
        this.weight       = weight;
        this.pricePerKg   = pricePerKg;
        this.amount       = weight * pricePerKg;
    }

    public void recalcAmount() { this.amount = this.weight * this.pricePerKg; }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public int getReceiptId()               { return receiptId; }
    public void setReceiptId(int v)         { this.receiptId = v; }

    public int getMaterialId()              { return materialId; }
    public void setMaterialId(int v)        { this.materialId = v; }

    public String getMaterialName()         { return materialName; }
    public void setMaterialName(String v)   { this.materialName = v; }

    public double getWeight()               { return weight; }
    public void setWeight(double v)         { this.weight = v; recalcAmount(); }

    public double getPricePerKg()           { return pricePerKg; }
    public void setPricePerKg(double v)     { this.pricePerKg = v; recalcAmount(); }

    public double getAmount()               { return amount; }
    public void setAmount(double v)         { this.amount = v; }
}
