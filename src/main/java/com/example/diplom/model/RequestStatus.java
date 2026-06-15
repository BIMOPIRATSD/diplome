package com.example.diplom.model;

public enum RequestStatus {
    PENDING("Ожидает"),
    ASSIGNED("Назначен водитель"),
    IN_PROGRESS("В пути"),
    COMPLETED("Выполнена"),
    CANCELLED("Отменена");

    private final String displayName;

    RequestStatus(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }

    public static RequestStatus fromString(String s) {
        for (RequestStatus v : values()) {
            if (v.name().equalsIgnoreCase(s)) return v;
        }
        return PENDING;
    }
}
