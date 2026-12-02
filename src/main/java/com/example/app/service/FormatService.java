package com.example.app.service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatService {

    public enum DateFormat {
        DMY("ДД.ММ.ГГГГ", "dd.MM.yyyy"),
        YMD("ГГГГ-ММ-ДД", "yyyy-MM-dd"),
        MDY("ММ/ДД/ГГГГ", "MM/dd/yyyy");

        private final String label;
        private final String pattern;
        DateFormat(String label, String pattern) { this.label = label; this.pattern = pattern; }
        public String getLabel() { return label; }
        public DateTimeFormatter formatter() { return DateTimeFormatter.ofPattern(pattern); }
        @Override public String toString() { return label; }
    }

    private final SettingsService settings;
    private DateFormat dateFormat;
    private final NumberFormat moneyFormat;

    public FormatService(SettingsService settings) {
        this.settings = settings;
        String saved = settings.get("dateFormat", DateFormat.DMY.name());
        try {
            this.dateFormat = DateFormat.valueOf(saved);
        } catch (IllegalArgumentException e) {
            this.dateFormat = DateFormat.DMY;
        }
        this.moneyFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU"));
        this.moneyFormat.setMinimumFractionDigits(2);
        this.moneyFormat.setMaximumFractionDigits(2);
    }

    public DateFormat getDateFormat() { return dateFormat; }

    public void setDateFormat(DateFormat f) {
        this.dateFormat = f;
        settings.set("dateFormat", f.name());
    }

    /** Дата в выбранном пользователем формате (для таблицы, заголовков). */
    public String formatDate(LocalDate date) {
        return date == null ? "" : date.format(dateFormat.formatter());
    }

    /** Длинная дата с днём недели — для панели дня. */
    public String formatDateLong(LocalDate date) {
        if (date == null) return "";
        DateTimeFormatter f = DateTimeFormatter.ofPattern(
                "d MMMM yyyy, EEEE", Locale.forLanguageTag("ru"));
        return date.format(f);
    }

    /** Месяц + год — для календаря. */
    public String formatMonth(java.time.YearMonth month) {
        return month == null ? "" : month.format(
                DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru")));
    }

    /** Деньги — с двумя знаками. */
    public String formatMoney(BigDecimal v) {
        return v == null ? "0,00" : moneyFormat.format(v);
    }
}