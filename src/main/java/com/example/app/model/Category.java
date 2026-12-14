package com.example.app.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.ArrayList;
import java.util.List;

public class Category {
    public static final int MAX_NAME_LENGTH = 30;

    private final String id;                // "FOOD", "custom_1720000000"
    private final StringProperty name;
    private final Record.Type type;
    private final boolean builtin;

    public Category(String id, String name, Record.Type type, boolean builtin) {
        this.id = id;
        this.name = new SimpleStringProperty(name);
        this.type = type;
        this.builtin = builtin;
    }

    public String getId() { return id; }
    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String v) { name.set(v); }
    public Record.Type getType() { return type; }
    public boolean isBuiltin() { return builtin; }

    @Override public String toString() { return getName(); }

    // ===================== РЕЕСТР =====================

    private static final List<Category> ALL = new ArrayList<>();

    public static Category register(Category c) {
        ALL.add(c);
        return c;
    }

    public static void unregister(Category c) {
        ALL.remove(c);
    }

    public static List<Category> all() {
        return List.copyOf(ALL);
    }

    public static List<Category> byType(Record.Type type) {
        return ALL.stream().filter(c -> c.getType() == type).toList();
    }

    public static Category byId(String id) {
        return ALL.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    // ===================== БАЗОВЫЕ =====================

    public static final Category FOOD          = register(new Category("FOOD", "Еда", Record.Type.EXPENSE, true));
    public static final Category TRANSPORT     = register(new Category("TRANSPORT", "Транспорт", Record.Type.EXPENSE, true));
    public static final Category HOUSING       = register(new Category("HOUSING", "Жильё", Record.Type.EXPENSE, true));
    public static final Category UTILITIES     = register(new Category("UTILITIES", "Коммунальные", Record.Type.EXPENSE, true));
    public static final Category HEALTH        = register(new Category("HEALTH", "Здоровье", Record.Type.EXPENSE, true));
    public static final Category ENTERTAINMENT = register(new Category("ENTERTAINMENT", "Развлечения", Record.Type.EXPENSE, true));
    public static final Category SHOPPING      = register(new Category("SHOPPING", "Покупки", Record.Type.EXPENSE, true));
    public static final Category EDUCATION     = register(new Category("EDUCATION", "Образование", Record.Type.EXPENSE, true));
    public static final Category OTHER_EXPENSE = register(new Category("OTHER_EXPENSE", "Прочее", Record.Type.EXPENSE, true));

    public static final Category SALARY        = register(new Category("SALARY", "Зарплата", Record.Type.INCOME, true));
    public static final Category FREELANCE     = register(new Category("FREELANCE", "Фриланс", Record.Type.INCOME, true));
    public static final Category INVESTMENT    = register(new Category("INVESTMENT", "Инвестиции", Record.Type.INCOME, true));
    public static final Category GIFT          = register(new Category("GIFT", "Подарок", Record.Type.INCOME, true));
    public static final Category REFUND        = register(new Category("REFUND", "Возврат", Record.Type.INCOME, true));
    public static final Category OTHER_INCOME  = register(new Category("OTHER_INCOME", "Прочее", Record.Type.INCOME, true));
}