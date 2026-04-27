import java.sql.*;

public class Part3Triangle extends Lab3Base {

    private static final String TABLE_NAME = "triangle_factorial_results";

    // ========== КЛАСС ТРЕУГОЛЬНИК (ООП - стр. 56) ==========
    static class Triangle {
        protected double sideA, sideB, sideC;

        public Triangle(double a, double b, double c) {
            this.sideA = a;
            this.sideB = b;
            this.sideC = c;
        }

        // Периметр
        public double getPerimeter() {
            return sideA + sideB + sideC;
        }

        // Площадь по формуле Герона
        public double getArea() {
            double p = getPerimeter() / 2;
            return Math.sqrt(p * (p - sideA) * (p - sideB) * (p - sideC));
        }
    }

    // ========== КЛАСС-НАСЛЕДНИК: ПРЯМОУГОЛЬНЫЙ ТРЕУГОЛЬНИК ==========
    static class RightTriangle extends Triangle {
        public RightTriangle(double a, double b, double c) {
            super(a, b, c);
        }

        // Проверка, является ли треугольник прямоугольным
        public boolean isRight() {
            double a2 = sideA * sideA;
            double b2 = sideB * sideB;
            double c2 = sideC * sideC;
            return Math.abs(a2 + b2 - c2) < 0.0001 ||
                    Math.abs(a2 + c2 - b2) < 0.0001 ||
                    Math.abs(b2 + c2 - a2) < 0.0001;
        }

        @Override
        public double getArea() {
            // Для прямоугольного: площадь = (катет1 * катет2) / 2
            if (isRight()) {
                // Находим катеты (две меньшие стороны)
                double katet1 = Math.min(sideA, Math.min(sideB, sideC));
                double katet2;
                if (sideA == katet1) {
                    katet2 = Math.min(sideB, sideC);
                } else if (sideB == katet1) {
                    katet2 = Math.min(sideA, sideC);
                } else {
                    katet2 = Math.min(sideA, sideB);
                }
                return (katet1 * katet2) / 2;
            }
            return super.getArea();
        }
    }

    // ========== ВЫЧИСЛЕНИЕ ФАКТОРИАЛА ==========
    private static long factorial(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    // ========== ЧЕТНЫЕ И НЕЧЕТНЫЕ ФАКТОРИАЛЫ ==========
    private static void calculateFactorials() {
        System.out.println("\n--- ВЫЧИСЛЕНИЕ ФАКТОРИАЛОВ ---");
        System.out.print("Введи число N: ");
        int n = scanner.nextInt();

        System.out.println("\n Результаты:");
        System.out.println("Число | Факториал | Четный/Нечетный");
        System.out.println("----------------------------------");

        for (int i = 1; i <= n; i++) {
            long fact = factorial(i);
            String parity = (fact % 2 == 0) ? "четный" : "нечетный";
            System.out.printf("%5d | %10d | %s%n", i, fact, parity);
        }
    }

    // ========== СОЗДАНИЕ ТАБЛИЦЫ ==========
    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "type VARCHAR(50), "
                + "data TEXT, "
                + "result VARCHAR(200)"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Таблица '" + TABLE_NAME + "' создана");
        }
    }

    // ========== СОХРАНЕНИЕ РЕЗУЛЬТАТА ==========
    private static void saveResult(String type, String data, String result) {
        String sql = "INSERT INTO " + TABLE_NAME + " (type, data, result) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type);
            pstmt.setString(2, data);
            pstmt.setString(3, result);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(" Ошибка сохранения: " + e.getMessage());
        }
    }

    // ========== ПУНКТ 3: РЕШЕНИЕ БАЗОВОГО ВАРИАНТА ==========
    private static void solveTasks() {
        System.out.println("\n--- ПОДЗАДАЧА 1: ТРЕУГОЛЬНИК ---");

        System.out.print("Введи сторону a: ");
        double a = scanner.nextDouble();
        System.out.print("Введи сторону b: ");
        double b = scanner.nextDouble();
        System.out.print("Введи сторону c: ");
        double c = scanner.nextDouble();

        // Проверка существования треугольника
        if (a + b <= c || a + c <= b || b + c <= a) {
            System.out.println("Такого треугольника не существует");
            return;
        }

        Triangle triangle = new Triangle(a, b, c);
        RightTriangle rightTriangle = new RightTriangle(a, b, c);

        System.out.println("\nРезультаты для треугольника:");
        System.out.println("  Периметр: " + triangle.getPerimeter());
        System.out.println("  Площадь: " + triangle.getArea());
        System.out.println("  Прямоугольный? " + (rightTriangle.isRight() ? "Да" : "Нет"));

        saveResult("Треугольник",
                "a=" + a + ", b=" + b + ", c=" + c,
                "P=" + triangle.getPerimeter() + ", S=" + triangle.getArea());

        System.out.println("\n--- ПОДЗАДАЧА 2: ФАКТОРИАЛЫ ---");
        calculateFactorials();

        System.out.println("\nРезультаты сохранены");
    }

    // ========== ПУНКТ 4: ВЫВОД ПО ID ==========
    private static void findById() throws SQLException {
        System.out.print("\n🔍 Введи ID строки: ");
        int id = scanner.nextInt();

        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("\n Результат:");
                System.out.println("  ID: " + rs.getInt("id"));
                System.out.println("  Тип: " + rs.getString("type"));
                System.out.println("  Данные: " + rs.getString("data"));
                System.out.println("  Результат: " + rs.getString("result"));
            } else {
                System.out.println(" Запись с ID " + id + " не найдена");
            }
        }
    }

    // ========== ПУНКТ 5: ЭКСПОРТ В EXCEL ==========
    private static void exportToExcel() throws SQLException {
        System.out.println("\n--- ВСЕ РЕЗУЛЬТАТЫ ИЗ БД ---");
        String sql = "SELECT * FROM " + TABLE_NAME;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-4s | %-20s | %-30s | %-30s%n", "ID", "Тип", "Данные", "Результат");
            System.out.println("--------------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-4d | %-20s | %-30s | %-30s%n",
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getString("data"),
                        rs.getString("result"));
            }
        }
        System.out.println("\n В реальном проекте данные экспортируются в Excel файл с заголовками");
    }

    // ========== МЕНЮ ЧАСТИ 3 ==========
    public static void mainMenu() throws SQLException {
        int choice;
        String input;
        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║   ЧАСТЬ 3: ТРЕУГОЛЬНИК И ФАКТОРИАЛЫ ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║  1. Вывести все таблицы           ║");
            System.out.println("║  2. Создать таблицу               ║");
            System.out.println("║  3. Решить задачи                 ║");
            System.out.println("║  4. Вывести по ID                 ║");
            System.out.println("║  5. Сохранить в Excel (просмотр)  ║");
            System.out.println("║  0. Назад                         ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print(" Выбор: ");
            input = scanner.next();

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Введи число");
                continue;
            }

            switch (choice) {
                case 1: showAllTables(); break;
                case 2: createTable(); break;
                case 3: solveTasks(); break;
                case 4: findById(); break;
                case 5: exportToExcel(); break;
                case 0: return;
                default: System.out.println("Неверный пункт");
            }
        }
    }
}