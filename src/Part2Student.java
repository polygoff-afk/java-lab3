import java.sql.*;

public class Part2Student extends Lab3Base {

    private static final String TABLE_NAME = "students";

    // Класс Student (как в лекции стр. 56)
    static class Student {
        private int id;
        private String fullName;
        private String direction;
        private String group;

        public Student(int id, String fullName, String direction, String group) {
            this.id = id;
            this.fullName = fullName;
            this.direction = direction;
            this.group = group;
        }

        // Геттеры (инкапсуляция - стр. 65-68)
        public int getId() { return id; }
        public String getFullName() { return fullName; }
        public String getDirection() { return direction; }
        public String getGroup() { return group; }
    }

    // Класс-наследник 1 (полиморфизм - стр. 71-73)
    static class StudentView1 extends Student {
        public StudentView1(int id, String fullName, String direction, String group) {
            super(id, fullName, direction, group);
        }

        public void display() {
            System.out.printf("%-5d | %-25s | %-20s | %-8s%n",
                    getId(), getFullName(), getDirection(), getGroup());
        }
    }

    // Класс-наследник 2 (полиморфизм)
    static class StudentView2 extends Student {
        public StudentView2(int id, String fullName, String direction, String group) {
            super(id, fullName, direction, group);
        }

        public void display() {
            System.out.println("   Студент: " + getFullName());
            System.out.println("   ID: " + getId());
            System.out.println("   Направление: " + getDirection());
            System.out.println("   Группа: " + getGroup());
            System.out.println("   ---");
        }
    }

    // ========== СОЗДАНИЕ ТАБЛИЦЫ ==========
    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                + "id INT PRIMARY KEY, "
                + "full_name VARCHAR(100), "
                + "direction VARCHAR(100), "
                + "student_group VARCHAR(50)"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("таблица '" + TABLE_NAME + "' создана");
        }
    }

    // ========== СОХРАНЕНИЕ СТУДЕНТА ==========
    private static void saveStudent(Student s) {
        String sql = "INSERT INTO " + TABLE_NAME + " (id, full_name, direction, student_group) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, s.getId());
            pstmt.setString(2, s.getFullName());
            pstmt.setString(3, s.getDirection());
            pstmt.setString(4, s.getGroup());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // ========== ПУНКТ 3: ВВОД СТУДЕНТОВ ==========
    private static void inputStudents() {
        System.out.println("\n--- ВВОД ДАННЫХ О СТУДЕНТАХ ---");
        System.out.print("Сколько студентов ввести? (минимум 5): ");
        int count = scanner.nextInt();

        if (count < 5) {
            System.out.println(" Нужно минимум 5 студентов");
            return;
        }

        System.out.println("\n ФОРМАТИРОВАННЫЙ ВЫВОД (StudentView1):");
        System.out.printf("%-5s | %-25s | %-20s | %-8s%n", "ID", "ФИО", "Направление", "Группа");
        System.out.println("---------------------------------------------------------------");

        for (int i = 0; i < count; i++) {
            System.out.println("\n--- Студент " + (i+1) + " ---");
            System.out.print("  ID: ");
            int id = scanner.nextInt();
            scanner.nextLine();
            System.out.print("  ФИО: ");
            String fullName = scanner.nextLine();
            System.out.print("  Направление подготовки: ");
            String direction = scanner.nextLine();
            System.out.print("  Группа: ");
            String group = scanner.nextLine();

            Student s = new Student(id, fullName, direction, group);
            StudentView1 view = new StudentView1(id, fullName, direction, group);
            view.display();

            saveStudent(s);
        }

        System.out.println("\n Все студенты сохранены в БД!");
    }

    // ========== ПУНКТ 4: ВЫВОД ПО ID ==========
    private static void findById() throws SQLException {
        System.out.print("\n Введи ID студента: ");
        int id = scanner.nextInt();

        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("\nНайден студент:");
                System.out.printf("%-5s | %-25s | %-20s | %-8s%n", "ID", "ФИО", "Направление", "Группа");
                System.out.println("---------------------------------------------------------------");
                System.out.printf("%-5d | %-25s | %-20s | %-8s%n",
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("direction"),
                        rs.getString("student_group"));
            } else {
                System.out.println("Студент с ID " + id + " не найден");
            }
        }
    }

    // ========== УДАЛЕНИЕ ПО ID ==========
    private static void deleteById() throws SQLException {
        System.out.print("\n🗑Введи ID студента : ");
        int id = scanner.nextInt();

        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int deleted = pstmt.executeUpdate();
            if (deleted > 0) {
                System.out.println("Студент с ID " + id + " удален");
            } else {
                System.out.println("Студент с ID " + id + " не найден");
            }
        }
    }

    // ========== ПУНКТ 5: ЭКСПОРТ В EXCEL ==========
    private static void exportToExcel() throws SQLException {
        System.out.println("\n--- ВСЕ СТУДЕНТЫ ИЗ БД ---");
        String sql = "SELECT * FROM " + TABLE_NAME;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s | %-25s | %-20s | %-8s%n", "ID", "ФИО", "Направление", "Группа");
            System.out.println("---------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-5d | %-25s | %-20s | %-8s%n",
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("direction"),
                        rs.getString("student_group"));
            }
        }
        System.out.println("\nВ реальном проекте данные экспортируются в Excel файл");
    }

    // ========== МЕНЮ ЧАСТИ 2 ==========
    public static void mainMenu() throws SQLException {
        int choice;
        String input;
        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║     ЧАСТЬ 2: СТУДЕНТЫ             ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║  1. Вывести все таблицы           ║");
            System.out.println("║  2. Создать таблицу               ║");
            System.out.println("║  3. Ввести студентов              ║");
            System.out.println("║  4. Найти студента по ID          ║");
            System.out.println("║  5. Удалить студента по ID        ║");
            System.out.println("║  6. Сохранить в Excel (просмотр)  ║");
            System.out.println("║  0. Назад                         ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.print("Выбор: ");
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
                case 3: inputStudents(); break;
                case 4: findById(); break;
                case 5: deleteById(); break;
                case 6: exportToExcel(); break;
                case 0: return;
                default: System.out.println("Неверный пункт");
            }
        }
    }
}