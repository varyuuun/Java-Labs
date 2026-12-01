import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BankTransferTask {

    public static void main(String[] args) throws InterruptedException {
        int accountCount = 100;
        int transferCount = 3000;

        List<Account> accounts = new ArrayList<>();
        Random random = new Random(2026);

        for (int i = 0; i < accountCount; i++) {
            accounts.add(new Account(i, random.nextInt(1000, 10001)));
        }

        Bank bank = new Bank(accounts);

        long moneyBefore = bank.getTotalMoney();

        AtomicInteger successfulTransfers = new AtomicInteger();
        AtomicInteger rejectedTransfers = new AtomicInteger();

        Thread[] threads = new Thread[transferCount];

        for (int i = 0; i < transferCount; i++) {
            threads[i] = Thread.startVirtualThread(() -> {
                int fromIndex = ThreadLocalRandom.current().nextInt(accountCount);
                int toIndex = ThreadLocalRandom.current().nextInt(accountCount - 1);

                if (toIndex >= fromIndex) {
                    toIndex++;
                }

                long amount = ThreadLocalRandom.current().nextLong(1, 501);

                boolean result = bank.transfer(
                        accounts.get(fromIndex),
                        accounts.get(toIndex),
                        amount
                );

                if (result) {
                    successfulTransfers.incrementAndGet();
                } else {
                    rejectedTransfers.incrementAndGet();
                }
            });
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long moneyAfter = bank.getTotalMoney();

        System.out.println("========== ПЕРЕКАЗ КОШТІВ ==========");
        System.out.println("КІЛЬКІСТЬ РАХУНКІВ: " + accountCount);
        System.out.println("КІЛЬКІСТЬ ПОТОКІВ: " + transferCount);
        System.out.println("УСПІШНІ ПЕРЕКАЗИ: " + successfulTransfers.get());
        System.out.println("ВІДХИЛЕНІ ПЕРЕКАЗИ: " + rejectedTransfers.get());
        System.out.println("СУМА ДО ПЕРЕКАЗІВ: " + moneyBefore);
        System.out.println("СУМА ПІСЛЯ ПЕРЕКАЗІВ: " + moneyAfter);
        System.out.println("ЗАГАЛЬНА СУМА НЕ ЗМІНИЛАСЯ: " + (moneyBefore == moneyAfter ? "ТАК" : "НІ"));
        System.out.println("ВІД'ЄМНИХ БАЛАНСІВ НЕМАЄ: " + (bank.hasNoNegativeBalances() ? "ТАК" : "НІ"));
    }

    private static class Account {
        private final int id;
        private long balance;

        private Account(int id, long balance) {
            this.id = id;
            this.balance = balance;
        }

        private synchronized boolean withdraw(long amount) {
            if (amount <= 0 || balance < amount) {
                return false;
            }

            balance -= amount;
            return true;
        }

        private synchronized void deposit(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }

            balance += amount;
        }

        private synchronized long getBalance() {
            return balance;
        }
    }

    private static class Bank {
        private final List<Account> accounts;

        private Bank(List<Account> accounts) {
            this.accounts = List.copyOf(accounts);
        }

        private boolean transfer(Account from, Account to, long amount) {
            if (from == null || to == null || amount <= 0) {
                return false;
            }

            Account first = from.id < to.id ? from : to;
            Account second = from.id < to.id ? to : from;

            synchronized (first) {
                synchronized (second) {
                    if (!from.withdraw(amount)) {
                        return false;
                    }

                    to.deposit(amount);
                    return true;
                }
            }
        }

        private long getTotalMoney() {
            long total = 0;

            for (Account account : accounts) {
                total += account.getBalance();
            }

            return total;
        }

        private boolean hasNoNegativeBalances() {
            for (Account account : accounts) {
                if (account.getBalance() < 0) {
                    return false;
                }
            }

            return true;
        }
    }
}