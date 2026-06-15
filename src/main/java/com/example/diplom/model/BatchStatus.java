package com.example.diplom.model;

public enum BatchStatus {
    PREPARED("Подготовлена"),
    SENT("Отправлена"),
    ACCEPTED("Принята переработчиком"),
    COMPLETED("Завершена");

    private final String displayName;

    BatchStatus(String d) { this.displayName = d; }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }

    public static BatchStatus fromString(String s) {
        for (BatchStatus v : values()) {
            if (v.name().equalsIgnoreCase(s)) return v;
        }
        return PREPARED;
    }
}
