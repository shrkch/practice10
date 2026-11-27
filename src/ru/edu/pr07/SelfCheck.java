package ru.edu.pr07;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;


public class SelfCheck {
    private static final String[] CHECK_NAMES = {
        "Самовывоз: доступность",
        "Самовывоз: нулевая цена",
        "Стандарт: вес 15 кг",
        "Стандарт: чужой тип",
        "Стандарт: вес 25 кг",
        "Стандарт: тариф по расстоянию",
        "Стандарт: минимальная цена",
        "Экспресс: вес 5 кг",
        "Экспресс: вес 15 кг",
        "Экспресс: минимум с надбавкой",
        "Экспресс: тариф с надбавкой",
        "Фабрика: стандарт",
        "Фабрика: экспресс",
        "Фабрика: самовывоз",
        "Сервис: стандарт",
        "Сервис: отклонение запроса",
        "Сервис: самовывоз",
        "Сервис: экспресс",
        "26А: фабрика и доступность постамата",
        "26А: фиксированная цена через сервис",
        "26Б: преобразование экспресс-запроса",
        "26Б: преобразование тяжёлого стандартного запроса",
    };

    public static void main(String[] args) throws IOException {
        if (args.length == 1 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        if (args.length != 0 && !(args.length == 1 && args[0].equals("--data"))) {
            throw new IllegalArgumentException("Usage: SelfCheck [--data | --interactive]");
        }

        int failed = 0;
        if (args.length == 0) {
            for (int i = 0; i < CHECK_NAMES.length; i++) {
                final int id = i + 1;
                try {
                    runCheck(id);
                    System.out.printf("PASS %02d %s%n", id, CHECK_NAMES[i]);
                } catch (RuntimeException | AssertionError e) {
                    System.out.printf("FAIL %02d %s: %s%n", id, CHECK_NAMES[i], e.getMessage());
                    failed++;
                }
            }
            System.out.printf("Unit: %d/%d PASS%n", CHECK_NAMES.length - failed, CHECK_NAMES.length);
        }
        failed += runData();
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runCheck(int id) {
        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);
        DeliveryPolicy standard = factory.get(DeliveryType.STANDARD);
        DeliveryPolicy express = factory.get(DeliveryType.EXPRESS);
        DeliveryPolicy pickup = factory.get(DeliveryType.PICKUP);
        DeliveryRequest standardRequest = req(DeliveryType.STANDARD, 12, 4.5, 12000);
        DeliveryRequest expressRequest = req(DeliveryType.EXPRESS, 5, 1.2, 4000);
        DeliveryRequest heavyRequest = req(DeliveryType.STANDARD, 10, 25, 5000);
        switch (id) {
            // Самовывоз: доступность
            case 1 -> {
                check(pickup.supports(expressRequest));
            }
            // Самовывоз: нулевая цена
            case 2 -> {
                checkCost(0, pickup.calculateCost(expressRequest));
            }
            // Стандарт: вес 15 кг
            case 3 -> {
                check(standard.supports(req(DeliveryType.STANDARD, 12, 15, 12000)));
            }
            // Стандарт: чужой тип
            case 4 -> {
                check(!standard.supports(expressRequest));
            }
            // Стандарт: вес 25 кг
            case 5 -> {
                check(!standard.supports(heavyRequest));
            }
            // Стандарт: тариф по расстоянию
            case 6 -> {
                checkCost(600, standard.calculateCost(standardRequest));
            }
            // Стандарт: минимальная цена
            case 7 -> {
                checkCost(500, standard.calculateCost(req(DeliveryType.STANDARD, 5, 1, 500)));
            }
            // Экспресс: вес 5 кг
            case 8 -> {
                check(express.supports(req(DeliveryType.EXPRESS, 20, 5, 10000)));
            }
            // Экспресс: вес 15 кг
            case 9 -> {
                check(!express.supports(req(DeliveryType.EXPRESS, 5, 15, 3000)));
            }
            // Экспресс: минимум с надбавкой
            case 10 -> {
                checkCost(1040, express.calculateCost(expressRequest));
            }
            // Экспресс: тариф с надбавкой
            case 11 -> {
                checkCost(2100, express.calculateCost(req(DeliveryType.EXPRESS, 20, 5, 10000)));
            }
            // Фабрика: стандарт
            case 12 -> {
                check(factory.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy);
            }
            // Фабрика: экспресс
            case 13 -> {
                check(factory.get(DeliveryType.EXPRESS) instanceof ExpressPolicy);
            }
            // Фабрика: самовывоз
            case 14 -> {
                check(factory.get(DeliveryType.PICKUP) instanceof PickupPolicy);
            }
            // Сервис: стандарт
            case 15 -> {
                checkCost(600, service.calculate(standardRequest));
            }
            // Сервис: отклонение запроса
            case 16 -> {
                try {
                    service.calculate(heavyRequest);
                    throw new AssertionError("exception expected");
                } catch (IllegalArgumentException e) {
                    check("Unsupported delivery".equals(e.getMessage()));
                }
            }
            // Сервис: самовывоз
            case 17 -> {
                checkCost(0, service.calculate(req(DeliveryType.PICKUP, 0, 10, 8000)));
            }
            // Сервис: экспресс
            case 18 -> {
                checkCost(1040, service.calculate(expressRequest));
            }
            // 26А: фабрика и доступность постамата
            case 19 -> {
                DeliveryPolicy locker = factory.get(DeliveryType.LOCKER);
                check(locker instanceof LockerPolicy && locker.supports(req(DeliveryType.LOCKER, 100, 99, 0)));
            }
            // 26А: фиксированная цена через сервис
            case 20 -> {
                checkCost(200, service.calculate(req(DeliveryType.LOCKER, 100, 99, 30000)));
            }
            // 26Б: преобразование экспресс-запроса
            case 21 -> {
                checkCost(200, DeliveryService.addLockerCost(service, expressRequest));
            }
            // 26Б: преобразование тяжёлого стандартного запроса
            case 22 -> {
                checkCost(200, DeliveryService.addLockerCost(service, heavyRequest));
                check(heavyRequest.type() == DeliveryType.STANDARD);
            }
            default -> throw new AssertionError("unknown check " + id);
        }
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("unexpected result");
        }
    }


    private static int runData() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("data", "sample.csv"), StandardCharsets.UTF_8);
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        int cases = 0;
        int failed = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.stripLeading().startsWith("#")) {
                continue;
            }
            cases++;
            String[] fields = line.split(";", -1);
            try {
                checkData(service, fields);
                System.out.println("PASS data/" + cases);
            } catch (RuntimeException | AssertionError e) {
                failed++;
                System.out.printf("FAIL data/%d (line %d): %s%n", cases, i + 1, e.getMessage());
            }
        }
        System.out.printf("CSV: %d/%d PASS%n", cases - failed, cases);
        return failed;
    }

    private static void checkData(DeliveryService service, String[] fields) {
        if (fields.length != 5) {
            throw new IllegalArgumentException("expected 5 columns");
        }
        String expected = fields[4];
        double actual;
        try {
            actual = service.calculate(parseRequest(fields));
        } catch (IllegalArgumentException e) {
            if (expected.equals("SKIP:" + e.getMessage())) {
                return;
            }
            throw new AssertionError("expected " + expected + ", got SKIP:" + e.getMessage());
        }
        if (!expected.startsWith("OK:cost=")) {
            throw new AssertionError("expected " + expected + ", got OK:cost=" + actual);
        }
        checkCost(Double.parseDouble(expected.substring("OK:cost=".length())), actual);
    }

    private static DeliveryRequest parseRequest(String[] fields) {
        DeliveryType type;
        try {
            type = DeliveryType.valueOf(fields[0]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown delivery type");
        }
        return req(type, nonnegativeNumber(fields[1]), nonnegativeNumber(fields[2]), nonnegativeNumber(fields[3]));
    }

    private static double nonnegativeNumber(String value) {
        double number = Double.parseDouble(value);
        if (!Double.isFinite(number) || number < 0) {
            throw new IllegalArgumentException("expected a finite nonnegative number");
        }
        return number;
    }

    private static DeliveryRequest req(DeliveryType type, double distance, double weight, double amount) {
        return new DeliveryRequest(type, distance, weight, amount);
    }

    private static void checkCost(double expected, double actual) {
        if (!(Math.abs(actual - expected) < 0.001)) {
            throw new AssertionError("expected " + expected + ", got " + actual);
        }
    }

    private static void interactive() {
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("Введите: тип расстояние вес сумма (STANDARD, EXPRESS, PICKUP, LOCKER)");
        System.out.println("Для выхода введите exit или оставьте строку пустой.");
        while (input.hasNextLine()) {
            String line = input.nextLine().strip();
            if (line.isEmpty() || line.equals("exit")) {
                return;
            }
            String[] fields = line.split("\\s+");
            try {
                if (fields.length != 4) {
                    throw new IllegalArgumentException("нужно ввести четыре значения");
                }
                System.out.println("Стоимость: " + service.calculate(parseRequest(fields)));
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
}
