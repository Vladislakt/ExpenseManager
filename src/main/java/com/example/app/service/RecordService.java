package com.example.app.service;

import com.example.app.model.Category;
import com.example.app.model.Record;
import com.example.app.repository.RecordRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecordService {

    private final ObservableList<Record> records = FXCollections.observableArrayList();
    private final RecordRepository repository;

    public RecordService(RecordRepository repository) {
        this.repository = repository;
    }

    public void load() {
        records.setAll(repository.findAll());
    }

    public ObservableList<Record> getAll() {
        return FXCollections.unmodifiableObservableList(records);
    }

    public Record add(Record r) {
        validate(r);
        Record saved = repository.save(r);
        records.add(saved);
        return saved;
    }

    public void delete(Record r) {
        repository.delete(r.getId());
        records.remove(r);
    }

    public void update(Record r) {
        validate(r);
        repository.save(r);
        // если Record mutable и TableView подписан на property — обновление не нужно.
    }

    public Optional<Record> findById(long id) {
        return records.stream().filter(r -> r.getId() == id).findFirst();
    }

    public List<Record> findByDate(LocalDate date) {
        return records.stream().filter(r -> date.equals(r.getDate())).toList();
    }

    public BigDecimal totalByTypeAndMonth(Record.Type type, YearMonth month) {
        return records.stream()
                .filter(r -> r.getType() == type)
                .filter(r -> YearMonth.from(r.getDate()).equals(month))
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal balance(YearMonth month) {
        return totalByTypeAndMonth(Record.Type.INCOME, month)
                .subtract(totalByTypeAndMonth(Record.Type.EXPENSE, month));
    }

    private void validate(Record r) {
        if (r.getAmount() == null || r.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (r.getDate() == null) {
            throw new IllegalArgumentException("Дата обязательна");
        }
        if (r.getCategory() == null) {
            throw new IllegalArgumentException("Категория обязательна");
        }
        if (r.getCategory().getType() != r.getType()) {
            throw new IllegalArgumentException("Категория не соответствует типу");
        }
    }

    public void reassignCategory(Category from, Category to) {
        if (from == null || to == null || from == to) return;
        for (Record r : records) {
            if (r.getCategory() == from) {
                r.setCategory(to);
                repository.save(r);
            }
        }
    }

    public long countByCategory(Category category) {
        return records.stream().filter(r -> r.getCategory() == category).count();
    }
}