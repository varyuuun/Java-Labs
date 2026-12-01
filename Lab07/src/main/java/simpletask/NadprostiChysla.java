
package simpletask;

import java.util.List;
import java.util.Scanner;
import java.util.stream.IntStream;

public class NadprostіChysla {

    public static boolean yeProstym(int chyslo) {

        if (chyslo < 2) {
            return false;
        } else {
            int i = 2;

            while (i <= Math.sqrt(chyslo)) {
                if (chyslo % i == 0) {
                    return false;
                } else {
                    i++;
                }
            }

            return true;
        }
    }

    public static int obernutyChyslo(int chyslo) {

        int rezultat = 0;

        while (chyslo > 0) {
            rezultat = rezultat * 10 + chyslo % 10;
            chyslo /= 10;
        }

        return rezultat;
    }

    public static List<Integer> znaytyNadprosti(int n) {

        return IntStream.rangeClosed(2, n)
                .filter(chyslo -> {
                    if (yeProstym(chyslo)
                            && yeProstym(obernutyChyslo(chyslo))) {
                        return true;
                    } else {
                        return false;
                    }
                })
                .boxed()
                .toList();
    }

    public static long pidrakhuvatyNadprosti(int n) {
        return znaytyNadprosti(n).size();
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== НАДПРОСТІ ЧИСЛА ===");
        System.out.print("Введіть натуральне число n (до 1000): ");

        if (scanner.hasNextInt()) {

            int n = scanner.nextInt();

            if (n >= 1 && n <= 1000) {

                List<Integer> nadprosti = znaytyNadprosti(n);

                System.out.println("\nНадпрості числа до " + n + ":");

                if (nadprosti.isEmpty()) {
                    System.out.println("Надпростих чисел не знайдено.");
                } else {
                    for (int i = 0; i < nadprosti.size(); i++) {

                        System.out.printf("%-5d", nadprosti.get(i));

                        if ((i + 1) % 10 == 0
                                || i == nadprosti.size() - 1) {
                            System.out.println();
                        }
                    }
                }

                System.out.println("Кількість надпростих чисел: "
                        + pidrakhuvatyNadprosti(n));

            } else {
                System.out.println("Число повинно бути від 1 до 1000.");
            }

        } else {
            System.out.println("Помилка: потрібно ввести ціле число.");
        }

        scanner.close();
    }
}
