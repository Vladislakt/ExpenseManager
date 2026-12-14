package com.example.app.model;

public record UnknownCategory(
        String id,
        String name,
        Record.Type type,
        Source source
) {
    public enum Source { CATEGORY, RECORD }

    public String displayName() {
        return name != null && !name.isBlank() ? name : id;
    }
}