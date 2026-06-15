package com.example.diplom.model;

public enum Role {
    ADMIN("Администратор"),
    OPERATOR("Оператор"),
    DRIVER("Водитель"),
    CLIENT("Клиент");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static Role fromString(String name) {
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(name)) return r;
        }
        throw new IllegalArgumentException("Unknown role: " + name);
    }
}
