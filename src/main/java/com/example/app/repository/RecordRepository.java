package com.example.app.repository;

import com.example.app.model.Record;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface RecordRepository {
    void init();
    List<Record> findAll();
    Optional<Record> findById(long id);
    Record save(Record record);
    void delete(long id);
    void deleteAll();
    List<Record> findByMonth(YearMonth month);
    List<Record> findByDate(LocalDate date);
}