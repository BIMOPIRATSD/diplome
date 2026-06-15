package com.example.diplom.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;
    private boolean active;
    private int ecoPoints;
    private LocalDateTime createdAt;

    public User() {}

    public User(String username, String email, String passwordHash,
                String firstName, String lastName, String phone, Role role) {
        this.username     = username;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.firstName    = firstName;
        this.lastName     = lastName;
        this.phone        = phone;
        this.role         = role;
        this.active       = true;
        this.ecoPoints    = 0;
    }

    public String getFullName() {
        return lastName + " " + firstName;
    }

    // Getters & Setters
    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getUsername()             { return username; }
    public void setUsername(String v)       { this.username = v; }

    public String getEmail()                { return email; }
    public void setEmail(String v)          { this.email = v; }

    public String getPasswordHash()         { return passwordHash; }
    public void setPasswordHash(String v)   { this.passwordHash = v; }

    public String getFirstName()            { return firstName; }
    public void setFirstName(String v)      { this.firstName = v; }

    public String getLastName()             { return lastName; }
    public void setLastName(String v)       { this.lastName = v; }

    public String getPhone()                { return phone; }
    public void setPhone(String v)          { this.phone = v; }

    public Role getRole()                   { return role; }
    public void setRole(Role v)             { this.role = v; }

    public boolean isActive()               { return active; }
    public void setActive(boolean v)        { this.active = v; }

    public int getEcoPoints()               { return ecoPoints; }
    public void setEcoPoints(int v)         { this.ecoPoints = v; }

    public LocalDateTime getCreatedAt()     { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    @Override
    public String toString() {
        return getFullName() + " (" + username + ")";
    }
}
