package com.example.diplom.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MaterialReceipt {
    private int id;
    private int operatorId;
    private String operatorName;
    private Integer clientId;
    private String clientName;
    private int receptionPointId;
    private String receptionPointName;
    private Integer requestId;
    private LocalDateTime receiptDate;
    private double totalAmount;
    private String notes;
    private List<ReceiptItem> items = new ArrayList<>();

    public MaterialReceipt() {}

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }

    public int getOperatorId()                    { return operatorId; }
    public void setOperatorId(int v)              { this.operatorId = v; }

    public String getOperatorName()               { return operatorName; }
    public void setOperatorName(String v)         { this.operatorName = v; }

    public Integer getClientId()                  { return clientId; }
    public void setClientId(Integer v)            { this.clientId = v; }

    public String getClientName()                 { return clientName; }
    public void setClientName(String v)           { this.clientName = v; }

    public int getReceptionPointId()              { return receptionPointId; }
    public void setReceptionPointId(int v)        { this.receptionPointId = v; }

    public String getReceptionPointName()         { return receptionPointName; }
    public void setReceptionPointName(String v)   { this.receptionPointName = v; }

    public Integer getRequestId()                 { return requestId; }
    public void setRequestId(Integer v)           { this.requestId = v; }

    public LocalDateTime getReceiptDate()         { return receiptDate; }
    public void setReceiptDate(LocalDateTime v)   { this.receiptDate = v; }

    public double getTotalAmount()                { return totalAmount; }
    public void setTotalAmount(double v)          { this.totalAmount = v; }

    public String getNotes()                      { return notes; }
    public void setNotes(String v)                { this.notes = v; }

    public List<ReceiptItem> getItems()           { return items; }
    public void setItems(List<ReceiptItem> v)     { this.items = v; }
}
