package com.example.diplom.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClientRequest {
    private int id;
    private int clientId;
    private String clientName;
    private Integer receptionPointId;
    private String receptionPointName;
    private Integer driverId;
    private String driverName;
    private RequestStatus status;
    private String pickupAddress;
    private LocalDate scheduledDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RequestItem> items = new ArrayList<>();

    public ClientRequest() {}

    // Getters & Setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getClientId()                    { return clientId; }
    public void setClientId(int v)              { this.clientId = v; }

    public String getClientName()               { return clientName; }
    public void setClientName(String v)         { this.clientName = v; }

    public Integer getReceptionPointId()         { return receptionPointId; }
    public void setReceptionPointId(Integer v)   { this.receptionPointId = v; }

    public String getReceptionPointName()        { return receptionPointName; }
    public void setReceptionPointName(String v)  { this.receptionPointName = v; }

    public Integer getDriverId()                 { return driverId; }
    public void setDriverId(Integer v)           { this.driverId = v; }

    public String getDriverName()                { return driverName; }
    public void setDriverName(String v)          { this.driverName = v; }

    public RequestStatus getStatus()             { return status; }
    public void setStatus(RequestStatus v)       { this.status = v; }

    public String getPickupAddress()             { return pickupAddress; }
    public void setPickupAddress(String v)       { this.pickupAddress = v; }

    public LocalDate getScheduledDate()          { return scheduledDate; }
    public void setScheduledDate(LocalDate v)    { this.scheduledDate = v; }

    public String getNotes()                     { return notes; }
    public void setNotes(String v)               { this.notes = v; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime v)    { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()          { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)    { this.updatedAt = v; }

    public List<RequestItem> getItems()          { return items; }
    public void setItems(List<RequestItem> v)    { this.items = v; }
}
