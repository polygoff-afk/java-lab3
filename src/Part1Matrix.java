import java.sql.*;

public class Part1Matrix extends Lab3Base {

    private static final String TABLE_NAME = "matrix_results";
    private static int[][] matrixA;
    private static int[][] matrixB;
    private static final int SIZE = 7;  // матрица 7x7

    // ========== СОЗДАНИЕ ТАБЛИЦЫ ==========
    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "operation VARCHAR(50), "
                + "matrix_data TEXT"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Таблица '" + TABLE_NAME + "' создана!");
        }
    }

    // ========== СОХРАНЕНИЕ МАТРИЦЫ В БД ==========
    private static void saveMatrix(String operation, int[][] matrix) {
        // Преобразуем матрицу в строку для сохранения
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                sb.append(matrix[i][j]).append(" ");
            }
            sb.append("\n");
        }

        String sql = "INSERT INTO " + TABLE_NAME + " (operation, matrix_data) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, operation);
            pstmt.setString(2, sb.toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // ========== ВЫВОД МАТРИЦЫ НА ЭКРАН (форматированный) ==========
    private static void printMatrix(String name, int[][] matrix) {
        System.out.println("\n " + name + ":");
        for (int i = 0; i < SIZE; i++) {
            System.out.print("  ");
            for (int j = 0; j < SIZE; j++) {
                System.out.printf("%5d ", matrix[i][j]);
            }
            System.out.println();
        }
    }

    // ========== ВВОД МАТРИЦЫ С КЛАВИАТУРЫ ==========
    private static int[][] inputMatrix(String name) {
        int[][] matrix = new int[SIZE][SIZE];
        System.out.println("\n Ввод матрицы " + name + " (" + SIZE + "x" + SIZE + "):");
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                System.out.print("  Элемент [" + i + "][" + j + "]: ");
                matrix[i][j] = scanner.nextInt();
            }
        }
        return matrix;
    }

    // ========== ПУНКТ 3: ВВОД ДВУХ МАТРИЦ ==========
    private static void inputMatrices() {
        System.out.println("\n--- ВВОД МАТРИЦ ---");
        matrixA = inputMatrix("A");
        matrixB = inputMatrix("B");

        printMatrix("Матрица A", matrixA);
        printMatrix("Матрица B", matrixB);

        // Сохраняем в БД
        saveMatrix("MatrixA", matrixA);
        saveMatrix("MatrixB", matrixB);
        System.out.println("Матрицы сохранены");
    }

    // ========== СЛОЖЕНИЕ МАТРИЦ ==========
    private static int[][] addMatrices(int[][] a, int[][] b) {
        int[][] result = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                result[i][j] = a[i][j] + b[i][j];
            }
        }
        return result;
    }

    // ========== ВЫЧИТАНИЕ МАТРИЦ ==========
    private static int[][] subtractMatrices(int[][] a, int[][] b) {
        int[][] result = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                result[i][j] = a[i][j] - b[i][j];
            }
        }
        return result;
    }

    // ========== УМНОЖЕНИЕ МАТРИЦ ==========
    private static int[][] multiplyMatrices(int[][] a, int[][] b) {
        int[][] result = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                result[i][j] = 0;
                for (int k = 0; k < SIZE; k++) {
                    result[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return result;
    }

    // ========== ВОЗВЕДЕНИЕ МАТРИЦЫ В СТЕПЕНЬ ==========
    private static int[][] powerMatrix(int[][] a, int power) {
        int[][] result = new int[SIZE][SIZE];
        // Копируем матрицу A в result
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                result[i][j] = a[i][j];
            }
        }
        // Умножаем result на a (power-1) раз
        for (int p = 1; p < power; p++) {
            result = multiplyMatrices(result, a);
        }
        return result;
    }

    // ========== ПУНКТ 4: ВСЕ ОПЕРАЦИИ С МАТРИЦАМИ ==========
    private static void performOperations() {
        if (matrixA == null || matrixB == null) {
            System.out.println(" Сначала введи матрицы");
            return;
        }

        System.out.println("\n--- ВЫПОЛНЕНИЕ ОПЕРАЦИЙ ---");

        // Сложение
        int[][] sum = addMatrices(matrixA, matrixB);
        printMatrix("A + B", sum);
        saveMatrix("Сложение", sum);

        // Вычитание
        int[][] diff = subtractMatrices(matrixA, matrixB);
        printMatrix("A - B", diff);
        saveMatrix("Вычитание", diff);

        // Умножение
        int[][] product = multiplyMatrices(matrixA, matrixB);
        printMatrix("A * B", product);
        saveMatrix("Умножение", product);

        // Возведение в степень (вводим степень с клавиатуры)
        System.out.print("\n Введите степень для возведения матрицы A: ");
        int power = scanner.nextInt();
        int[][] powered = powerMatrix(matrixA, power);
        printMatrix("A ^ " + power, powered);
        saveMatrix("Степень_" + power, powered);

        System.out.println(" Все результаты сохранены в БД!");
    }

    // ========== ПУНКТ 5: ЭКСПОРТ В EXCEL (ПРОСМОТР) ==========
    private static void exportToExcel() throws SQLException {
        System.out.println("\n--- РЕЗУЛЬТАТЫ ИЗ БД ---");
        String query = "SELECT * FROM " + TABLE_NAME;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.printf("%-4s | %-20s | %-50s%n", "ID", "Операция", "Данные матрицы");
            System.out.println("--------------------------------------------------------------");

            while (rs.next()) {
                String data = rs.getString("matrix_data");
                // Показываем только первую строку матрицы для краткости
                String firstLine = data.split("\n")[0];
                System.out.printf("%-4d | %-20s | %-50s%n",
                        rs.getInt("id"),
                        rs.getString("operation"),
                        firstLine + "...");
            }
        }
        System.out.println("\n💡 В реальном проекте данные экспортируются в Excel файл");
    }

    // ========== МЕНЮ ЧАСТИ 1 ==========
    public static void mainMenu() throws SQLException {
        int choice;
        String input;
        while (true) {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║     ЧАСТЬ 1: МАТРИЦЫ (7x7)        ║");
            System.out.println("╠════════════════════════════════════╣");
            System.out.println("║  1. Вывести все таблицы           ║");
            System.out.println("║  2. Создать таблицу               ║");
            System.out.println("║  3. Ввести две матрицы            ║");
            System.out.println("║  4. Операции с матрицами          ║");
            System.out.println("║  5. Сохранить в Excel (просмотр)  ║");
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
                case 3: inputMatrices(); break;
                case 4: performOperations(); break;
                case 5: exportToExcel(); break;
                case 0: return;
                default: System.out.println("Неверный пункт");
            }
        }
    }
}