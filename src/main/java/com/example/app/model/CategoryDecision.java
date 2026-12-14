package com.example.app.model;

public sealed interface CategoryDecision
        permits CategoryDecision.UseExisting,
        CategoryDecision.CreateNew,
        CategoryDecision.Skip {

    record UseExisting(Category category) implements CategoryDecision {}
    record CreateNew(String name, Record.Type type) implements CategoryDecision {}
    record Skip() implements CategoryDecision {}
}