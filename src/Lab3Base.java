import java.sql.*;
import java.util.Scanner;

public class Lab3Base {

    protected static Scanner scanner = new Scanner(System.in);

    // ИЗМЕНИ НА СВОИ ДАННЫЕ!
    protected static final String DB_URL = "jdbc:mysql://localhost:3306/lab3_db";
    protected static final String DB_USER = "root";
    protected static final String DB_PASSWORD = "root";  // твой пароль

    protected static Connection connection;

    static {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Соединение с БД установлено");
        } catch (SQLException e) {
            System.err.println(" Ошибка подключения к БД");
            throw new RuntimeException(e);
        }
    }

    // Метод для вывода всех таблиц (пункт 1 во всех частях)
    public static void showAllTables() throws SQLException {
        System.out.println("\n--- Список таблиц в базе данных ---");
        String query = "SHOW TABLES";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(" папка " + rs.getString(1));
            }
        }
    }

    // ГЛАВНОЕ МЕНЮ
    public static void main(String[] args) throws SQLException {
        int choice;
        String input;

        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║     ЛАБОРАТОРНАЯ РАБОТА №3        ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║  1. Часть 1: Матрицы (7x7)        ║");
            System.out.println("║  2. Часть 2: Студенты             ║");
            System.out.println("║  3. Часть 3: Треугольник          ║");
            System.out.println("║  0. Выход                         ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("выбор: ");
            input = scanner.next();

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Введи число");
                continue;
            }

            switch (choice) {
                case 1: Part1Matrix.mainMenu(); break;
                case 2: Part2Student.mainMenu(); break;
                case 3: Part3Triangle.mainMenu(); break;
                case 0:
                    System.out.println("Пока");
                    connection.close();
                    scanner.close();
                    return;
                default: System.out.println("Неверный пункт");
            }
        }
    }
}