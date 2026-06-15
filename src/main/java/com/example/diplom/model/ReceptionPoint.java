package com.example.diplom.model;

public class ReceptionPoint {
    private int id;
    private String name;
    private String address;
    private String phone;
    private String workingHours;
    private boolean active;

    public ReceptionPoint() {}

    public ReceptionPoint(String name, String address, String phone, String workingHours) {
        this.name         = name;
        this.address      = address;
        this.phone        = phone;
        this.workingHours = workingHours;
        this.active       = true;
    }

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }

    public String getName()              { return name; }
    public void setName(String v)        { this.name = v; }

    public String getAddress()           { return address; }
    public void setAddress(String v)     { this.address = v; }

    public String getPhone()             { return phone; }
    public void setPhone(String v)       { this.phone = v; }

    public String getWorkingHours()      { return workingHours; }
    public void setWorkingHours(String v){ this.workingHours = v; }

    public boolean isActive()            { return active; }
    public void setActive(boolean v)     { this.active = v; }

    @Override
    public String toString() { return name + " — " + address; }
}
