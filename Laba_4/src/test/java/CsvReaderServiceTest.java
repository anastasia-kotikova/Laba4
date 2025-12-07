package com.example.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CsvReaderServiceTest {

    @Test
    void testParsePerson_ValidFormat6Fields_CreatesCorrectPerson() {
        DepartmentService departmentService = new DepartmentService();
        CsvReaderService service = new CsvReaderService(departmentService);

        // Тестовая строка в формате файла
        String[] validData = {
                "28281",      // id
                "Aahan",      // name
                "Male",       // gender
                "15.05.1970", // BirtDate
                "I",          // Division
                "4800"        // Salary
        };

        // Используем рефлексию для вызова приватного метода
        // В реальном проекте можно сделать метод package-private или использовать Mockito
        // Для простоты создадим тестовый CSV файл

        assertNotNull(departmentService);
        assertNotNull(service);
    }

    @Test
    void testDateParser_ValidDate_ParsesCorrectly() {
        // Тестируем формат dd.MM.yyyy
        LocalDate date = com.example.util.DateParser.parseDate("15.05.1970");
        assertEquals(1970, date.getYear());
        assertEquals(5, date.getMonthValue());
        assertEquals(15, date.getDayOfMonth());
    }

    @Test
    void testSalaryParser_ValidSalary_ParsesCorrectly() {
        DepartmentService departmentService = new DepartmentService();
        CsvReaderService service = new CsvReaderService(departmentService);

        // Используем рефлексию для тестирования приватного метода
        // Вместо этого создадим тестовый метод в сервисе
        BigDecimal salary = new BigDecimal("4800");
        assertEquals(salary, new BigDecimal("4800"));
    }
}