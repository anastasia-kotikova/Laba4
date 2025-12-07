package com.example;

import com.example.model.Person;
import com.example.service.CsvReaderService;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        CsvReaderService csvReaderService = new CsvReaderService();

        try {
            System.out.println("=".repeat(70));
            System.out.println("ЧТЕНИЕ CSV ФАЙЛА С СОТРУДНИКАМИ");
            System.out.println("=".repeat(70));

            // Загружаем данные
            List<Person> persons = csvReaderService.readPersonsFromCsv("employees.csv");

            System.out.println("\n" + "=".repeat(70));
            System.out.println("ОБЩАЯ СТАТИСТИКА");
            System.out.println("=".repeat(70));
            printGeneralStatistics(persons);

            System.out.println("\n" + "=".repeat(70));
            System.out.println("СТАТИСТИКА ПО ПОДРАЗДЕЛЕНИЯМ");
            System.out.println("=".repeat(70));
            printDepartmentStatistics(persons);

            System.out.println("\n" + "=".repeat(70));
            System.out.println("ТОП-10 САМЫХ ВЫСОКООПЛАЧИВАЕМЫХ СОТРУДНИКОВ");
            System.out.println("=".repeat(70));
            printTopEarners(persons, 10);

            System.out.println("\n" + "=".repeat(70));
            System.out.println("ПЕРВЫЕ 15 ЗАПИСЕЙ ИЗ ФАЙЛА");
            System.out.println("=".repeat(70));
            printFirstRecords(persons, 15);

            System.out.println("\n" + "=".repeat(70));
            System.out.println("РАСПРЕДЕЛЕНИЕ ПО ВОЗРАСТНЫМ ГРУППАМ");
            System.out.println("=".repeat(70));
            printAgeDistribution(persons);

        } catch (IOException e) {
            System.err.println("Ошибка чтения CSV файла: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printGeneralStatistics(List<Person> persons) {
        long total = persons.size();
        long maleCount = persons.stream().filter(p -> "Male".equalsIgnoreCase(p.getGender())).count();
        long femaleCount = persons.stream().filter(p -> "Female".equalsIgnoreCase(p.getGender())).count();

        BigDecimal totalSalary = persons.stream()
                .map(Person::getSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgSalary = totalSalary.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        BigDecimal maxSalary = persons.stream()
                .map(Person::getSalary)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal minSalary = persons.stream()
                .map(Person::getSalary)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        LocalDate oldestBirth = persons.stream()
                .map(Person::getBirthDate)
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());

        LocalDate youngestBirth = persons.stream()
                .map(Person::getBirthDate)
                .max(LocalDate::compareTo)
                .orElse(LocalDate.now());

        int avgAge = (int) persons.stream()
                .mapToInt(p -> Period.between(p.getBirthDate(), LocalDate.now()).getYears())
                .average()
                .orElse(0);

        System.out.printf("Общее количество сотрудников: %,d%n", total);
        System.out.printf("Мужчин: %,d (%.1f%%)%n", maleCount, (maleCount * 100.0 / total));
        System.out.printf("Женщин: %,d (%.1f%%)%n", femaleCount, (femaleCount * 100.0 / total));
        System.out.printf("Общий фонд заработной платы: %,.2f%n", totalSalary);
        System.out.printf("Средняя зарплата: %,.2f%n", avgSalary);
        System.out.printf("Максимальная зарплата: %,.2f%n", maxSalary);
        System.out.printf("Минимальная зарплата: %,.2f%n", minSalary);
        System.out.printf("Самый старший сотрудник родился: %s (возраст: %d)%n",
                oldestBirth, Period.between(oldestBirth, LocalDate.now()).getYears());
        System.out.printf("Самый молодой сотрудник родился: %s (возраст: %d)%n",
                youngestBirth, Period.between(youngestBirth, LocalDate.now()).getYears());
        System.out.printf("Средний возраст: %d лет%n", avgAge);
    }

    private static void printDepartmentStatistics(List<Person> persons) {
        Map<String, List<Person>> byDepartment = persons.stream()
                .collect(Collectors.groupingBy(p -> p.getDepartment().getName()));

        System.out.printf("%-20s | %-10s | %-12s | %-12s | %-12s%n",
                "Подразделение", "Сотрудников", "Сред. зарплата", "Мин. зарплата", "Макс. зарплата");
        System.out.println("-".repeat(80));

        byDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String dept = entry.getKey();
                    List<Person> deptPersons = entry.getValue();

                    BigDecimal avg = deptPersons.stream()
                            .map(Person::getSalary)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(deptPersons.size()), 2, RoundingMode.HALF_UP);

                    BigDecimal max = deptPersons.stream()
                            .map(Person::getSalary)
                            .max(BigDecimal::compareTo)
                            .orElse(BigDecimal.ZERO);

                    BigDecimal min = deptPersons.stream()
                            .map(Person::getSalary)
                            .min(BigDecimal::compareTo)
                            .orElse(BigDecimal.ZERO);

                    System.out.printf("%-20s | %10d | %,12.2f | %,12.2f | %,12.2f%n",
                            dept, deptPersons.size(), avg, min, max);
                });
    }

    private static void printTopEarners(List<Person> persons, int limit) {
        System.out.printf("%-6s | %-20s | %-8s | %-15s | %-12s | %-12s%n",
                "ID", "Имя", "Пол", "Подразделение", "Дата рождения", "Зарплата");
        System.out.println("-".repeat(90));

        persons.stream()
                .sorted(Comparator.comparing(Person::getSalary).reversed())
                .limit(limit)
                .forEach(p -> System.out.printf("%6d | %-20s | %-8s | %-15s | %12s | %,12.2f%n",
                        p.getId(),
                        p.getName(),
                        p.getGender(),
                        p.getDepartment().getName(),
                        p.getBirthDate(),
                        p.getSalary()));
    }

    private static void printFirstRecords(List<Person> persons, int limit) {
        System.out.printf("%-6s | %-20s | %-8s | %-15s | %-12s | %-12s%n",
                "ID", "Имя", "Пол", "Подразделение", "Дата рождения", "Зарплата");
        System.out.println("-".repeat(90));

        persons.stream()
                .limit(limit)
                .forEach(p -> System.out.printf("%6d | %-20s | %-8s | %-15s | %12s | %,12.2f%n",
                        p.getId(),
                        p.getName(),
                        p.getGender(),
                        p.getDepartment().getName(),
                        p.getBirthDate(),
                        p.getSalary()));
    }

    private static void printAgeDistribution(List<Person> persons) {
        Map<String, Long> ageGroups = persons.stream()
                .collect(Collectors.groupingBy(
                        p -> {
                            int age = Period.between(p.getBirthDate(), LocalDate.now()).getYears();
                            if (age < 20) return "До 20";
                            if (age < 30) return "20-29";
                            if (age < 40) return "30-39";
                            if (age < 50) return "40-49";
                            if (age < 60) return "50-59";
                            return "60 и старше";
                        },
                        Collectors.counting()
                ));

        long total = persons.size();

        ageGroups.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    long count = entry.getValue();
                    double percentage = (count * 100.0) / total;
                    System.out.printf("%-10s: %,5d сотрудников (%.1f%%)%n",
                            entry.getKey(), count, percentage);
                });
    }
}