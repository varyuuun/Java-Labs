
package task2.app;

import org.apache.log4j.Logger;
import task2.file.BookFileManager;
import task2.model.Book;
import task2.model.BookCatalog;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

public class KnyzhkovyiDodatok {

    private static final Logger logger =
            Logger.getLogger(KnyzhkovyiDodatok.class);

    private Scanner scanner;
    private Locale currentLocale;
    private ResourceBundle messages;

    public KnyzhkovyiDodatok(Scanner scanner) {
        this.scanner = scanner;
        this.currentLocale = new Locale("uk", "UA");
        this.messages = ResourceBundle.getBundle(
                "location.text", currentLocale
        );
    }

    public void start() {
        logger.info("Програму каталогу книг запущено");

        BookCatalog catalog = new BookCatalog();
        BookFileManager fileManager = new BookFileManager();

        boolean pratsiuie = true;

        while (pratsiuie) {
            System.out.println("\n========== "
                    + messages.getString("app.title") + " ==========");

            System.out.println("1. " + messages.getString("menu.showAll"));
            System.out.println("2. " + messages.getString("menu.searchAuthor"));
            System.out.println("3. " + messages.getString("menu.searchPublisher"));
            System.out.println("4. " + messages.getString("menu.searchYear"));
            System.out.println("5. " + messages.getString("menu.sortPublisher"));
            System.out.println("6. " + messages.getString("menu.save"));
            System.out.println("7. " + messages.getString("menu.load"));
            System.out.println("8. " + messages.getString("menu.chooseLanguage"));
            System.out.println("0. " + messages.getString("menu.exit"));

            int vybir = readInt(messages.getString("prompt.choice"));

            logger.debug("Вибрано пункт меню: " + vybir);

            switch (vybir) {
                case 1:
                    logger.info("Перегляд усіх книг");
                    pokazatyKnyhy(catalog.getBooks());
                    break;

                case 2:
                    poshukZaAvtorom(catalog);
                    break;

                case 3:
                    poshukZaVydavnytstvom(catalog);
                    break;

                case 4:
                    poshukZaRokom(catalog);
                    break;

                case 5:
                    sortuvatyZaVydavnytstvom(catalog);
                    break;

                case 6:
                    System.out.print(messages.getString("prompt.savePath"));
                    String shliakhZberezhennia = scanner.nextLine().trim();

                    if (!shliakhZberezhennia.isEmpty()) {
                        try {
                            logger.info("Збереження каталогу: "
                                    + shliakhZberezhennia);

                            fileManager.saveToFile(
                                    catalog, shliakhZberezhennia
                            );

                            System.out.println(messages.getString("message.saved"));
                            logger.info("Каталог успішно збережено");

                        } catch (IOException e) {
                            System.out.println(
                                    messages.getString("message.saveError")
                                            + " " + e.getMessage()
                            );
                            logger.error("Помилка збереження каталогу", e);
                        }
                    } else {
                        System.out.println(messages.getString("message.emptyPath"));
                        logger.warn("Не вказано шлях для збереження");
                    }
                    break;

                case 7:
                    System.out.print(messages.getString("prompt.loadPath"));
                    String shliakhZavantazhennia = scanner.nextLine().trim();

                    if (!shliakhZavantazhennia.isEmpty()) {
                        try {
                            logger.info("Завантаження каталогу: "
                                    + shliakhZavantazhennia);

                            catalog = fileManager.readFromFile(
                                    shliakhZavantazhennia
                            );

                            System.out.println(messages.getString("message.loaded"));
                            logger.info("Каталог успішно завантажено");

                            pokazatyKnyhy(catalog.getBooks());

                        } catch (IOException | ClassNotFoundException e) {
                            System.out.println(
                                    messages.getString("message.readError")
                                            + " " + e.getMessage()
                            );
                            logger.error("Помилка завантаження каталогу", e);
                        }
                    } else {
                        System.out.println(messages.getString("message.emptyPath"));
                        logger.warn("Не вказано шлях для завантаження");
                    }
                    break;

                case 8:
                    vybratyMovu();
                    break;

                case 0:
                    System.out.println(messages.getString("message.finished"));
                    logger.info("Роботу каталогу завершено");
                    pratsiuie = false;
                    break;

                default:
                    System.out.println(messages.getString("message.invalidChoice"));
                    logger.warn("Вибрано невірний пункт меню: " + vybir);
            }
        }
    }

    private void vybratyMovu() {
        System.out.println("\n" + messages.getString("prompt.language"));
        System.out.println(messages.getString("language.ua"));
        System.out.println(messages.getString("language.en"));

        int vybir = readInt(messages.getString("prompt.choice"));

        if (vybir == 1) {
            currentLocale = new Locale("uk", "UA");
        } else if (vybir == 2) {
            currentLocale = new Locale("en", "GB");
        } else {
            System.out.println(messages.getString("message.invalidChoice"));
            logger.warn("Вибрано невірний варіант мови: " + vybir);
            return;
        }

        messages = ResourceBundle.getBundle(
                "location.text", currentLocale
        );

        System.out.println(messages.getString("message.languageChanged"));
        logger.info("Мову інтерфейсу змінено: "
                + currentLocale.toLanguageTag());
    }

    private void poshukZaAvtorom(BookCatalog catalog) {
        System.out.print(messages.getString("prompt.author"));
        String avtor = scanner.nextLine().trim();

        logger.info("Пошук книг за автором: " + avtor);

        List<Book> rezultat = new ArrayList<>();

        for (Book book : catalog.getBooks()) {
            if (book.getAvtor().equalsIgnoreCase(avtor)) {
                rezultat.add(book);
            }
        }

        logger.info("Знайдено книг: " + rezultat.size());

        if (rezultat.isEmpty()) {
            logger.warn("Книг за вказаним автором не знайдено");
        }

        pokazatyKnyhy(rezultat);
    }

    private void poshukZaVydavnytstvom(BookCatalog catalog) {
        System.out.print(messages.getString("prompt.publisher"));
        String vydavnytstvo = scanner.nextLine().trim();

        logger.info("Пошук книг за видавництвом: " + vydavnytstvo);

        List<Book> rezultat = new ArrayList<>();

        for (Book book : catalog.getBooks()) {
            if (book.getVydavnytstvo().equalsIgnoreCase(vydavnytstvo)) {
                rezultat.add(book);
            }
        }

        logger.info("Знайдено книг: " + rezultat.size());

        if (rezultat.isEmpty()) {
            logger.warn("Книг за вказаним видавництвом не знайдено");
        }

        pokazatyKnyhy(rezultat);
    }

    private void poshukZaRokom(BookCatalog catalog) {
        int rik = readInt(messages.getString("prompt.year"));

        logger.info("Пошук книг після " + rik + " року");

        List<Book> rezultat = new ArrayList<>();

        for (Book book : catalog.getBooks()) {
            if (book.getRik() > rik) {
                rezultat.add(book);
            }
        }

        logger.info("Знайдено книг: " + rezultat.size());

        if (rezultat.isEmpty()) {
            logger.warn("Книг за заданим роком не знайдено");
        }

        pokazatyKnyhy(rezultat);
    }

    private void sortuvatyZaVydavnytstvom(BookCatalog catalog) {
        logger.info("Сортування книг за видавництвом");

        List<Book> sortedBooks = new ArrayList<>(catalog.getBooks());

        sortedBooks.sort(
                Comparator.comparing(Book::getVydavnytstvo)
        );

        pokazatyKnyhy(sortedBooks);
    }

    private void pokazatyKnyhy(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println(messages.getString("message.noBooks"));
            return;
        }

        for (Book book : books) {
            System.out.println(book.toLocalizedString(messages, currentLocale));
        }
    }

    private int readInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(messages.getString("message.invalidNumber"));
                logger.warn("Введено некоректне ціле число", e);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        KnyzhkovyiDodatok dodatok =
                new KnyzhkovyiDodatok(scanner);
        dodatok.start();
    }
}
