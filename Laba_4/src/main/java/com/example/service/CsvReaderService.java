package com.example.service;

import com.example.model.Department;
import com.example.model.Person;
import com.example.util.DateParser;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvReaderService {
    private static final char CSV_SEPARATOR = ';';
    private static final boolean HAS_HEADER = true;

    private final DepartmentService departmentService;

    public CsvReaderService() {
        this.departmentService = new DepartmentService();
    }

    public CsvReaderService(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    public List<Person> readPersonsFromCsv(String csvFilePath) throws IOException, CsvValidationException {
        List<Person> persons = new ArrayList<>();

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(csvFilePath);
             CSVReader reader = in == null ? null :
                     // Реализовать чтение CSVReader по разделителю separator не вышло
                     // Реализовала свою версию через CSVReaderBuilder
                     new CSVReaderBuilder(new InputStreamReader(in))
                             .withCSVParser(new com.opencsv.CSVParserBuilder()
                                     .withSeparator(CSV_SEPARATOR)
                                     .build())
                             .build()){

            if (reader == null) {
                throw new FileNotFoundException("File not found: " + csvFilePath);
            }

            // Пропускаем заголовок, если он есть
            if (HAS_HEADER) {
                reader.readNext();
            }

            String[] nextLine;
            int lineNumber = HAS_HEADER ? 1 : 0;
            int successCount = 0;
            int errorCount = 0;

            while ((nextLine = reader.readNext()) != null) {
                lineNumber++;

                // Пропускаем пустые строки
                if (nextLine.length == 0 || (nextLine.length == 1 && nextLine[0].isEmpty())) {
                    continue;
                }

                try {
                    Person person = parsePerson(nextLine, lineNumber);
                    if (person != null) {
                        persons.add(person);
                        successCount++;
                    }
                } catch (Exception e) {
                    errorCount++;
                    System.err.println("Error parsing line " + lineNumber + ": " + String.join(";", nextLine));
                    System.err.println("Error: " + e.getMessage());

                    // Для отладки: попробуем обработать строку вручную, если она не разделилась
                    if (nextLine.length == 1 && nextLine[0].contains(";")) {
                        System.err.println("Debug: Line contains " + nextLine[0].split(";").length +
                                " fields when split manually");
                    }
                }

                // Выводим прогресс каждые 1000 строк
                if (lineNumber % 1000 == 0) {
                    System.out.printf("Processed %d lines: %d success, %d errors%n",
                            lineNumber, successCount, errorCount);
                }
            }

            System.out.println("\n" + "=".repeat(50));
            System.out.println("PROCESSING SUMMARY");
            System.out.println("=".repeat(50));
            System.out.println("Total lines processed: " + (lineNumber - (HAS_HEADER ? 1 : 0)));
            System.out.println("Successfully parsed: " + successCount);
            System.out.println("Errors: " + errorCount);
            System.out.println("Success rate: " +
                    String.format("%.2f%%", (successCount * 100.0 / (lineNumber - (HAS_HEADER ? 1 : 0)))));

        }

        return persons;
    }

    private Person parsePerson(String[] fields, int lineNumber) {

        // Проверяем количество полей
        if (fields.length != 6) {
            // Возможно, в строке есть лишние или недостающие поля
            // Попробуем исправить, если есть дополнительные разделители
            if (fields.length > 6) {
                // Слишком много полей - возможно, имя содержит точку с запятой
                // Собираем обратно и переразбиваем с учетом экранирования
                return handleExtraFields(fields, lineNumber);
            } else if (fields.length == 1 && fields[0].contains(";")) {
                // Строка не разделилась - разбиваем вручную
                String[] manualFields = fields[0].split(";", -1); // -1 сохраняет пустые строки
                if (manualFields.length == 6) {
                    return parseValidFields(manualFields, lineNumber);
                }
            }

            throw new IllegalArgumentException(
                    String.format("Line %d: Expected 6 fields, got %d", lineNumber, fields.length));
        }

        return parseValidFields(fields, lineNumber);
    }

    private Person parseValidFields(String[] fields, int lineNumber) {
        // Парсим ID
        Integer id = parseInteger(fields[0].trim(), lineNumber, "ID");

        // Имя
        String name = fields[1].trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Line " + lineNumber + ": Name cannot be empty");
        }

        // Пол
        String gender = fields[2].trim();
        if (gender.isEmpty()) {
            throw new IllegalArgumentException("Line " + lineNumber + ": Gender cannot be empty");
        }

        // Дата рождения
        LocalDate birthDate;
        try {
            birthDate = DateParser.parseDate(fields[3].trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    String.format("Line %d: Invalid birth date '%s'", lineNumber, fields[3]), e);
        }

        // Подразделение
        String divisionCode = fields[4].trim();
        if (divisionCode.isEmpty()) {
            throw new IllegalArgumentException("Line " + lineNumber + ": Division cannot be empty");
        }

        // Создаем или получаем отдел
        String departmentName = "Division_" + divisionCode;
        Department department = departmentService.getOrCreateDepartment(departmentName);

        // Зарплата
        BigDecimal salary = parseSalary(fields[5].trim(), lineNumber);

        return new Person(id, name, gender, department, salary, birthDate);
    }

    private Person handleExtraFields(String[] fields, int lineNumber) {
        // Если полей больше 6, возможно, имя содержит точку с запятой
        // Пытаемся восстановить корректную структуру

        if (fields.length >= 6) {
            // Пытаемся взять первые 6 полей
            try {
                return parseValidFields(fields, lineNumber);
            } catch (Exception e) {
                // Не получилось с первыми 6 полями
            }

            // Пытаемся скомбинировать поля
            // ID всегда должно быть первым и числовым
            try {
                Integer.parseInt(fields[0].trim());

                // Последнее поле должно быть зарплатой (число)
                try {
                    new BigDecimal(fields[fields.length - 1].trim().replace(",", "."));

                    // Предпоследнее поле - подразделение (1 символ)
                    String lastField = fields[fields.length - 1].trim();
                    String secondLastField = fields[fields.length - 2].trim();

                    // Собираем имя из средних полей
                    StringBuilder nameBuilder = new StringBuilder();
                    for (int i = 1; i < fields.length - 4; i++) {
                        if (i > 1) nameBuilder.append(";");
                        nameBuilder.append(fields[i].trim());
                    }

                    String[] reconstructedFields = new String[6];
                    reconstructedFields[0] = fields[0].trim(); // ID
                    reconstructedFields[1] = nameBuilder.toString(); // Имя
                    reconstructedFields[2] = fields[fields.length - 4].trim(); // Пол
                    reconstructedFields[3] = fields[fields.length - 3].trim(); // Дата
                    reconstructedFields[4] = fields[fields.length - 2].trim(); // Подразделение
                    reconstructedFields[5] = fields[fields.length - 1].trim(); // Зарплата

                    return parseValidFields(reconstructedFields, lineNumber);

                } catch (NumberFormatException nfe) {
                    // Не удалось
                }
            } catch (NumberFormatException nfe) {
                // ID не число
            }
        }

        throw new IllegalArgumentException(
                String.format("Line %d: Cannot parse malformed line with %d fields",
                        lineNumber, fields.length));
    }

    private Integer parseInteger(String value, int lineNumber, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    String.format("Line %d: Invalid %s '%s'", lineNumber, fieldName, value), e);
        }
    }

    private BigDecimal parseSalary(String value, int lineNumber) {
        try {
            // Убираем пробелы и заменяем запятые на точки
            String cleanedValue = value.trim()
                    .replace(" ", "")
                    .replace(",", ".")
                    .replace("'", ""); // Убираем апострофы, если есть

            // Проверяем, что это число
            if (!cleanedValue.matches("-?\\d+(\\.\\d+)?")) {
                throw new NumberFormatException("Not a valid number");
            }

            return new BigDecimal(cleanedValue);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    String.format("Line %d: Invalid salary format '%s'. Expected number.",
                            lineNumber, value), e);
        }
    }

    public DepartmentService getDepartmentService() {
        return departmentService;
    }
}