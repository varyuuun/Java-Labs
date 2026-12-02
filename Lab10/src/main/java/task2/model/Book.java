
package task2.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.ResourceBundle;

public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nazva;
    private String avtor;
    private String vydavnytstvo;
    private int rik;
    private int storinky;
    private double tsina;

    public Book(String nazva, String avtor, String vydavnytstvo,
                int rik, int storinky, double tsina) {
        this.nazva = nazva;
        this.avtor = avtor;
        this.vydavnytstvo = vydavnytstvo;
        this.rik = rik;
        this.storinky = storinky;
        this.tsina = tsina;
    }

    public String getNazva() {
        return nazva;
    }

    public String getAvtor() {
        return avtor;
    }

    public String getVydavnytstvo() {
        return vydavnytstvo;
    }

    public int getRik() {
        return rik;
    }

    public int getStorinky() {
        return storinky;
    }

    public double getTsina() {
        return tsina;
    }

    public String toLocalizedString(ResourceBundle messages, Locale locale) {
        return messages.getString("book.title") + " " + nazva
                + ", " + messages.getString("book.author") + " " + avtor
                + ", " + messages.getString("book.publisher") + " " + vydavnytstvo
                + ", " + messages.getString("book.year") + " " + rik
                + ", " + messages.getString("book.pages") + " " + storinky
                + ", " + messages.getString("book.price") + " "
                + String.format(locale, "%.2f", tsina)
                + " " + messages.getString("book.currency");
    }

    @Override
    public String toString() {
        return "Назва: " + nazva
                + ", Автор: " + avtor
                + ", Видавництво: " + vydavnytstvo
                + ", Рік: " + rik
                + ", Сторінок: " + storinky
                + ", Ціна: " + tsina + " грн";
    }
}
