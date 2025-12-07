package com.example.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;

public class DateParser {
    // Основной формат в вашем файле: dd.MM.yyyy (15.05.1970)
    private static final DateTimeFormatter PRIMARY_FORMATTER =
            new DateTimeFormatterBuilder()
                    .appendPattern("dd.MM.yyyy")
                    .toFormatter();

    // Дополнительные форматы на всякий случай
    private static final DateTimeFormatter[] ALTERNATIVE_FORMATTERS = {
            new DateTimeFormatterBuilder()
                    .appendPattern("dd.MM.yy")
                    .parseDefaulting(ChronoField.YEAR_OF_ERA, 2000)
                    .toFormatter(),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy")
    };

    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }

        String trimmed = dateString.trim();

        // Сначала пробуем основной формат (dd.MM.yyyy)
        try {
            return LocalDate.parse(trimmed, PRIMARY_FORMATTER);
        } catch (DateTimeParseException e) {
            // Пробуем альтернативные форматы
            for (DateTimeFormatter formatter : ALTERNATIVE_FORMATTERS) {
                try {
                    LocalDate date = LocalDate.parse(trimmed, formatter);

                    // Корректировка двухзначного года
                    if (date.getYear() <= 99) {
                        // Предполагаем, что 00-99 это 1900-1999
                        date = date.withYear(date.getYear() + 1900);
                    }

                    // Проверяем, что дата разумная
                    if (isReasonableDate(date)) {
                        return date;
                    }
                } catch (DateTimeParseException ex) {
                    // Продолжаем пробовать другие форматы
                }
            }

            // Попробуем ручной парсинг как последний шанс
            try {
                return manualParse(trimmed);
            } catch (Exception ex) {
                throw new IllegalArgumentException(
                        String.format("Cannot parse date '%s'. Expected format: dd.MM.yyyy",
                                dateString), e);
            }
        }
    }

    private static boolean isReasonableDate(LocalDate date) {
        int year = date.getYear();
        int currentYear = LocalDate.now().getYear();

        // Дата должна быть между 1900 и текущим годом
        return year >= 1900 && year <= currentYear + 1; // +1 для будущих дат рождения
    }

    private static LocalDate manualParse(String dateString) {
        // Пытаемся разобрать форматы типа dd.MM.yyyy вручную
        if (dateString.matches("\\d{1,2}\\.\\d{1,2}\\.\\d{2,4}")) {
            String[] parts = dateString.split("\\.");
            if (parts.length == 3) {
                try {
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int year = Integer.parseInt(parts[2]);

                    // Корректировка года
                    if (year < 100) {
                        year += 1900;
                    }

                    return LocalDate.of(year, month, day);
                } catch (NumberFormatException e) {
                    // Не удалось распарсить числа
                }
            }
        }

        throw new DateTimeParseException("Cannot parse date manually", dateString, 0);
    }
}