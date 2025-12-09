package com.cabinet.backend.utils;



import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.sql.Date;

public class DateUtils {

    // --- FORMATS ---
    private static final String DEFAULT_PATTERN = "dd/MM/yyyy";
    private static final DateTimeFormatter LOCAL_DATE_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);

    // ----------------------------
    // 1) String → java.util.Date
    // ----------------------------
    public static java.util.Date parseToUtilDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;

        try {
            return new SimpleDateFormat(DEFAULT_PATTERN).parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException("Format de date invalide : " + dateStr);
        }
    }

    // ----------------------------
    // 2) java.util.Date → String
    // ----------------------------
    public static String formatUtilDate(java.util.Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(DEFAULT_PATTERN).format(date);
    }

    // ----------------------------
    // 3) String → LocalDate
    // ----------------------------
    public static LocalDate parseToLocalDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        return LocalDate.parse(dateStr, LOCAL_DATE_FORMATTER);
    }

    // ----------------------------
    // 4) LocalDate → String
    // ----------------------------
    public static String formatLocalDate(LocalDate localDate) {
        if (localDate == null) return null;
        return localDate.format(LOCAL_DATE_FORMATTER);
    }

    // -----------------------------------
    // 5) LocalDate → java.sql.Date
    // -----------------------------------
    public static Date toSqlDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.valueOf(localDate);
    }

    // -----------------------------------
    // 6) java.sql.Date → LocalDate
    // -----------------------------------
    public static LocalDate toLocalDate(Date sqlDate) {
        if (sqlDate == null) return null;
        return sqlDate.toLocalDate();
    }

    // -----------------------------------
    // 7) java.util.Date → LocalDate
    // -----------------------------------
    public static LocalDate utilDateToLocalDate(java.util.Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    // -----------------------------------
    // 8) Vérifier si une date est valide
    // -----------------------------------
    public static boolean isValidDate(String dateStr) {
        try {
            LocalDate.parse(dateStr, LOCAL_DATE_FORMATTER);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

