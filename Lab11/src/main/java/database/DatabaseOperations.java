
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseOperations {

    public void pokazatyVsikhSpivrobitnykiv() throws SQLException {
        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name,
                       e.position, d.department_name
                FROM employees e
                LEFT JOIN departments d
                ON e.department_id = d.department_id
                ORDER BY e.employee_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n===== СПИСОК СПІВРОБІТНИКІВ =====");

            boolean yeZapysy = false;

            while (resultSet.next()) {
                yeZapysy = true;

                System.out.printf(
                        "ID: %d | Прізвище: %s | Ім'я: %s | Посада: %s | Відділ: %s%n",
                        resultSet.getInt("employee_id"),
                        resultSet.getString("last_name"),
                        resultSet.getString("first_name"),
                        resultSet.getString("position"),
                        resultSet.getString("department_name")
                );
            }

            if (!yeZapysy) {
                System.out.println("Співробітників не знайдено.");
            }
        }
    }

    public void pokazatyVsikhZavdan() throws SQLException {
        String sql = """
                SELECT t.task_id, t.task_description,
                       e.employee_id, e.last_name, e.first_name
                FROM tasks t
                LEFT JOIN employees e
                ON t.employee_id = e.employee_id
                ORDER BY t.task_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n===== СПИСОК ЗАВДАНЬ =====");

            boolean yeZapysy = false;

            while (resultSet.next()) {
                yeZapysy = true;

                System.out.printf(
                        "ID завдання: %d | Опис: %s | Співробітник: %s %s (ID: %d)%n",
                        resultSet.getInt("task_id"),
                        resultSet.getString("task_description"),
                        resultSet.getString("last_name"),
                        resultSet.getString("first_name"),
                        resultSet.getInt("employee_id")
                );
            }

            if (!yeZapysy) {
                System.out.println("Завдань не знайдено.");
            }
        }
    }

    public void pokazatySpivrobitnykivViddilu(int departmentId)
            throws SQLException {

        String sql = """
                SELECT e.employee_id, e.last_name, e.first_name,
                       e.position, d.department_name
                FROM employees e
                LEFT JOIN departments d
                ON e.department_id = d.department_id
                WHERE e.department_id = ?
                ORDER BY e.employee_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, departmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                System.out.println("\n===== СПІВРОБІТНИКИ ВІДДІЛУ =====");

                boolean yeZapysy = false;

                while (resultSet.next()) {
                    yeZapysy = true;

                    System.out.printf(
                            "ID: %d | Прізвище: %s | Ім'я: %s | Посада: %s | Відділ: %s%n",
                            resultSet.getInt("employee_id"),
                            resultSet.getString("last_name"),
                            resultSet.getString("first_name"),
                            resultSet.getString("position"),
                            resultSet.getString("department_name")
                    );
                }

                if (!yeZapysy) {
                    System.out.println("У цьому відділі співробітників не знайдено.");
                }
            }
        }
    }

    public void dodatyZavdannia(String description, int employeeId)
            throws SQLException {

        if (description == null || description.isBlank()
                || description.length() > 50) {
            System.out.println("Опис має містити від 1 до 50 символів.");
            return;
        }

        String sql = """
                INSERT INTO tasks (task_description, employee_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, description);
            statement.setInt(2, employeeId);

            int result = statement.executeUpdate();

            if (result > 0) {
                System.out.println("Завдання успішно додано.");
            }
        }
    }

    public void pokazatyZavdanniaSpivrobitnyka(int employeeId)
            throws SQLException {

        String sql = """
                SELECT task_id, task_description
                FROM tasks
                WHERE employee_id = ?
                ORDER BY task_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                System.out.println("\n===== ЗАВДАННЯ СПІВРОБІТНИКА =====");

                boolean yeZapysy = false;

                while (resultSet.next()) {
                    yeZapysy = true;

                    System.out.printf(
                            "ID завдання: %d | Опис: %s%n",
                            resultSet.getInt("task_id"),
                            resultSet.getString("task_description")
                    );
                }

                if (!yeZapysy) {
                    System.out.println("Завдань для цього співробітника не знайдено.");
                }
            }
        }
    }

    public void vydalytySpivrobitnyka(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            int result = statement.executeUpdate();

            if (result > 0) {
                System.out.println("Співробітника успішно видалено.");
            } else {
                System.out.println("Співробітника з таким ID не знайдено.");
            }
        }
    }
}
