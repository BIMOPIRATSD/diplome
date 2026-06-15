package com.example.diplom.model;

import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int userId;
    private String userName;
    private Integer receiptId;
    private double amount;
    private int ecoPoints;
    private String type;
    private String description;
    private LocalDateTime createdAt;

    public Transaction() {}

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }

    public int getUserId()                   { return userId; }
    public void setUserId(int v)             { this.userId = v; }

    public String getUserName()              { return userName; }
    public void setUserName(String v)        { this.userName = v; }

    public Integer getReceiptId()            { return receiptId; }
    public void setReceiptId(Integer v)      { this.receiptId = v; }

    public double getAmount()                { return amount; }
    public void setAmount(double v)          { this.amount = v; }

    public int getEcoPoints()                { return ecoPoints; }
    public void setEcoPoints(int v)          { this.ecoPoints = v; }

    public String getType()                  { return type; }
    public void setType(String v)            { this.type = v; }

    public String getDescription()           { return description; }
    public void setDescription(String v)     { this.description = v; }

    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime v){ this.createdAt = v; }
}
