package com.example.app.model;

public enum ExpenseCategory implements Category {

    FOOD("Еда"),
    TRANSPORT("Транспорт"),
    HOUSING("Жильё"),
    UTILITIES("Коммунальные"),
    HEALTH("Здоровье"),
    ENTERTAINMENT("Развлечения"),
    SHOPPING("Покупки"),
    EDUCATION("Образование"),
    OTHER("Прочее");

    private final String displayName;

    ExpenseCategory(String displayName) { this.displayName = displayName; }

    @Override public String getDisplayName() { return displayName; }

    @Override public Record.Type getType() { return Record.Type.EXPENSE; }

    @Override public String toString() { return displayName; }
}