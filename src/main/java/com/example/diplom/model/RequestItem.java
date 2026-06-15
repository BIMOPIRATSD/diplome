package com.example.diplom.model;

public class RequestItem {
    private int id;
    private int requestId;
    private int materialId;
    private String materialName;
    private Double estimatedWeight;
    private Double actualWeight;

    public RequestItem() {}

    public RequestItem(int materialId, String materialName, Double estimatedWeight) {
        this.materialId      = materialId;
        this.materialName    = materialName;
        this.estimatedWeight = estimatedWeight;
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getRequestId()                 { return requestId; }
    public void setRequestId(int v)           { this.requestId = v; }

    public int getMaterialId()                { return materialId; }
    public void setMaterialId(int v)          { this.materialId = v; }

    public String getMaterialName()           { return materialName; }
    public void setMaterialName(String v)     { this.materialName = v; }

    public Double getEstimatedWeight()        { return estimatedWeight; }
    public void setEstimatedWeight(Double v)  { this.estimatedWeight = v; }

    public Double getActualWeight()           { return actualWeight; }
    public void setActualWeight(Double v)     { this.actualWeight = v; }
}
