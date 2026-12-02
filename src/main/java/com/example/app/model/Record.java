package com.example.app.model;

import javafx.beans.property.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Record {

    public enum Type { EXPENSE, INCOME }

    private final LongProperty id = new SimpleLongProperty(0);
    private final ObjectProperty<Type> type = new SimpleObjectProperty<>();
    private final ObjectProperty<BigDecimal> amount = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> date = new SimpleObjectProperty<>();
    private final ObjectProperty<Category> category = new SimpleObjectProperty<>();
    private final StringProperty note = new SimpleStringProperty("");

    public Record(Type type, BigDecimal amount, LocalDate date, Category category, String note) {
        this.type.set(type);
        this.amount.set(amount);
        this.date.set(date);
        this.category.set(category);
        this.note.set(note == null ? "" : note);
    }

    public LongProperty idProperty() { return id; }
    public long getId() { return id.get(); }
    public void setId(long v) { id.set(v); }

    public ObjectProperty<Type> typeProperty() { return type; }
    public Type getType() { return type.get(); }
    public void setType(Type v) { type.set(v); }

    public ObjectProperty<BigDecimal> amountProperty() { return amount; }
    public BigDecimal getAmount() { return amount.get(); }
    public void setAmount(BigDecimal v) { amount.set(v); }

    public ObjectProperty<LocalDate> dateProperty() { return date; }
    public LocalDate getDate() { return date.get(); }
    public void setDate(LocalDate v) { date.set(v); }

    public ObjectProperty<Category> categoryProperty() { return category; }
    public Category getCategory() { return category.get(); }
    public void setCategory(Category v) { category.set(v); }

    public StringProperty noteProperty() { return note; }
    public String getNote() { return note.get(); }
    public void setNote(String v) { note.set(v); }
}