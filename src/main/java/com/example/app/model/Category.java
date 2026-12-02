package com.example.app.model;

public interface Category {

    String getDisplayName();

    Record.Type getType();

    String name();

    static Category fromName(Record.Type type, String name) {
        return switch (type) {
            case EXPENSE -> ExpenseCategory.valueOf(name);
            case INCOME  -> IncomeCategory.valueOf(name);
        };
    }
}