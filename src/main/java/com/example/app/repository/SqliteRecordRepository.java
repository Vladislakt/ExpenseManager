package com.example.app.repository;

import com.example.app.model.Category;
import com.example.app.model.Record;
import com.example.app.service.CategoryService;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteRecordRepository implements RecordRepository {

    private final String url;
    private final CategoryService categoryService;

    public SqliteRecordRepository(String dbPath, CategoryService categoryService) {
        this.url = "jdbc:sqlite:" + dbPath;
        this.categoryService = categoryService;

    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public void init() {
        String sql = """
            CREATE TABLE IF NOT EXISTS records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT NOT NULL,
                amount TEXT NOT NULL,
                date TEXT NOT NULL,
                category TEXT NOT NULL,
                note TEXT
            )
            """;
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось создать таблицу", e);
        }
    }

    @Override
    public List<Record> findAll() {
        return query("SELECT * FROM records ORDER BY date DESC, id DESC");
    }

    @Override
    public Optional<Record> findById(long id) {
        return query("SELECT * FROM records WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Record save(Record r) {
        if (r.getId() == 0) {
            String sql = "INSERT INTO records(type, amount, date, category, note) VALUES(?,?,?,?,?)";
            try (Connection c = connect();
                 PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(ps, r, false);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) r.setId(keys.getLong(1));
                }
                return r;
            } catch (SQLException e) {
                throw new IllegalStateException("Ошибка вставки", e);
            }
        } else {
            String sql = "UPDATE records SET type=?, amount=?, date=?, category=?, note=? WHERE id=?";
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, r, true);
                ps.executeUpdate();
                return r;
            } catch (SQLException e) {
                throw new IllegalStateException("Ошибка обновления", e);
            }
        }
    }

    private void bind(PreparedStatement ps, Record r, boolean withId) throws SQLException {
        ps.setString(1, r.getType().name());          // EXPENSE / INCOME
        ps.setString(2, r.getAmount().toPlainString());
        ps.setString(3, r.getDate().toString());      // ISO: 2026-12-01
        ps.setString(4, r.getCategory().getId());
        ps.setString(5, r.getNote());
        if (withId) ps.setLong(6, r.getId());
    }

    @Override
    public void delete(long id) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM records WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка удаления", e);
        }
    }

    @Override
    public void deleteAll() {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("DELETE FROM records");
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка очистки", e);
        }
    }

    @Override
    public List<Record> findByMonth(YearMonth month) {
        return query("SELECT * FROM records WHERE date LIKE ? ORDER BY date DESC", month + "%");
    }

    @Override
    public List<Record> findByDate(LocalDate date) {
        return query("SELECT * FROM records WHERE date = ? ORDER BY id DESC", date.toString());
    }

    private List<Record> query(String sql, Object... params) {
        List<Record> result = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка запроса", e);
        }
        return result;
    }

    private Record map(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        Record.Type type = Record.Type.valueOf(rs.getString("type"));
        BigDecimal amount = new BigDecimal(rs.getString("amount"));
        LocalDate date = LocalDate.parse(rs.getString("date"));
        String catId = rs.getString("category");
        Category category = categoryService.findById(catId);
        if (category == null) {
            System.err.println("[WARN] Неизвестная категория '" + catId
                    + "' в записи id=" + id + ", заменена на «Прочее»");
            category = categoryService.fallback(type);
        }
        String note = rs.getString("note");
        Record r = new Record(type, amount, date, category, note);
        r.setId(id);
        return r;
    }
}