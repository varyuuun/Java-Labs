import java.lang.reflect.Field;
import java.util.Scanner;

public class ReflectionTask {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {

            String literal = "Початковий рядок";
            String literalText = new String(literal);

            System.out.println("Початкове значення літерала: " + literalText);

            System.out.print("Введіть нове значення: ");
            String newLiteralValue = scanner.nextLine();

            changeStringValue(literalText, newLiteralValue);

            System.out.println("Значення після зміни: " + literalText);

            System.out.print("\nВведіть рядок з клавіатури: ");
            String keyboardText = new String(scanner.nextLine());

            System.out.println("Початкове значення: " + keyboardText);

            System.out.print("Введіть нове значення: ");
            String newKeyboardValue = scanner.nextLine();

            changeStringValue(keyboardText, newKeyboardValue);

            System.out.println("Значення після зміни: " + keyboardText);

        } catch (Exception e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    private static void changeStringValue(String target, String replacement)
            throws Exception {

        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        if (valueField.getType() == char[].class) {
            char[] newValue = (char[]) valueField.get(replacement);
            valueField.set(target, newValue.clone());

        } else if (valueField.getType() == byte[].class) {
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);

            byte[] newValue = (byte[]) valueField.get(replacement);

            valueField.set(target, newValue.clone());
            coderField.setByte(target, coderField.getByte(replacement));

        } else {
            throw new IllegalStateException("Невідомий тип поля value");
        }
    }
}