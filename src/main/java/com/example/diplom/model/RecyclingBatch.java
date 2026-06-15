package com.example.diplom.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RecyclingBatch {
    private int id;
    private int operatorId;
    private String operatorName;
    private int materialId;
    private String materialName;
    private int receptionPointId;
    private String receptionPointName;
    private double totalWeight;
    private String recyclerName;
    private String recyclerContract;
    private BatchStatus status;
    private LocalDate sentDate;
    private String notes;
    private LocalDateTime createdAt;

    public RecyclingBatch() {}

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }

    public int getOperatorId()                    { return operatorId; }
    public void setOperatorId(int v)              { this.operatorId = v; }

    public String getOperatorName()               { return operatorName; }
    public void setOperatorName(String v)         { this.operatorName = v; }

    public int getMaterialId()                    { return materialId; }
    public void setMaterialId(int v)              { this.materialId = v; }

    public String getMaterialName()               { return materialName; }
    public void setMaterialName(String v)         { this.materialName = v; }

    public int getReceptionPointId()              { return receptionPointId; }
    public void setReceptionPointId(int v)        { this.receptionPointId = v; }

    public String getReceptionPointName()         { return receptionPointName; }
    public void setReceptionPointName(String v)   { this.receptionPointName = v; }

    public double getTotalWeight()                { return totalWeight; }
    public void setTotalWeight(double v)          { this.totalWeight = v; }

    public String getRecyclerName()               { return recyclerName; }
    public void setRecyclerName(String v)         { this.recyclerName = v; }

    public String getRecyclerContract()           { return recyclerContract; }
    public void setRecyclerContract(String v)     { this.recyclerContract = v; }

    public BatchStatus getStatus()                { return status; }
    public void setStatus(BatchStatus v)          { this.status = v; }

    public LocalDate getSentDate()                { return sentDate; }
    public void setSentDate(LocalDate v)          { this.sentDate = v; }

    public String getNotes()                      { return notes; }
    public void setNotes(String v)                { this.notes = v; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime v)     { this.createdAt = v; }
}
