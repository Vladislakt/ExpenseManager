package com.example.app.model;

public enum IncomeCategory implements Category {

    SALARY("Зарплата"),
    FREELANCE("Фриланс"),
    INVESTMENT("Инвестиции"),
    GIFT("Подарок"),
    REFUND("Возврат"),
    OTHER("Прочее");

    private final String displayName;

    IncomeCategory(String displayName) { this.displayName = displayName; }

    @Override public String getDisplayName() { return displayName; }

    @Override public Record.Type getType() { return Record.Type.INCOME; }

    @Override public String toString() { return displayName; }
}