
package app;

import database.DatabaseOperations;

import java.sql.SQLException;
import java.util.Scanner;

public class Holovna {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseOperations operations = new DatabaseOperations();

        boolean pratsiuie = true;

        while (pratsiuie) {
            System.out.println("\n========== РОБОТА З БАЗОЮ ДАНИХ ==========");
            System.out.println("1. Показати всіх співробітників");
            System.out.println("2. Показати всі завдання");
            System.out.println("3. Показати співробітників відділу");
            System.out.println("4. Додати завдання співробітнику");
            System.out.println("5. Показати завдання співробітника");
            System.out.println("6. Видалити співробітника");
            System.out.println("0. Вихід");

            int vybir = readInt(scanner, "Ваш вибір: ");

            try {
                switch (vybir) {
                    case 1:
                        operations.pokazatyVsikhSpivrobitnykiv();
                        break;

                    case 2:
                        operations.pokazatyVsikhZavdan();
                        break;

                    case 3:
                        int departmentId = readInt(
                                scanner, "Введіть номер відділу: "
                        );
                        operations.pokazatySpivrobitnykivViddilu(departmentId);
                        break;

                    case 4:
                        int employeeId = readInt(
                                scanner, "Введіть ID співробітника: "
                        );

                        System.out.print("Введіть опис завдання: ");
                        String description = scanner.nextLine();

                        operations.dodatyZavdannia(description, employeeId);
                        break;

                    case 5:
                        int taskEmployeeId = readInt(
                                scanner, "Введіть ID співробітника: "
                        );
                        operations.pokazatyZavdanniaSpivrobitnyka(
                                taskEmployeeId
                        );
                        break;

                    case 6:
                        int deleteEmployeeId = readInt(
                                scanner, "Введіть ID співробітника для видалення: "
                        );
                        operations.vydalytySpivrobitnyka(deleteEmployeeId);
                        break;

                    case 0:
                        System.out.println("Роботу програми завершено.");
                        pratsiuie = false;
                        break;

                    default:
                        System.out.println("Невірний пункт меню.");
                }

            } catch (SQLException e) {
                System.out.println("Помилка роботи з базою даних: "
                        + e.getMessage());
            }
        }

        scanner.close();
    }

    private static int readInt(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Потрібно ввести ціле число.");
            }
        }
    }
}
