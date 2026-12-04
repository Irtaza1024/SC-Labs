// Lab11_Task4.java
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

// Shared bank account (thread-safe)
class BankAccount {
    private int balance;

    public BankAccount(int initialBalance) {
        this.balance = initialBalance;
    }

    public synchronized void deposit(int amount) {
        balance += amount;
        System.out.println(Thread.currentThread().getName()
                + " deposited " + amount + " | Balance: " + balance);
    }

    // returns true if withdrawal succeeded, false if funds were insufficient
    public synchronized boolean withdraw(int amount) {
        if (amount <= balance) {
            balance -= amount;
            System.out.println(Thread.currentThread().getName()
                    + " withdrew  " + amount + " | Balance: " + balance);
            return true;
        } else {
            System.out.println(Thread.currentThread().getName()
                    + " FAILED to withdraw " + amount + " (insufficient funds) | Balance: " + balance);
            return false;
        }
    }

    public synchronized int getBalance() {
        return balance;
    }
}

// Each client performs random deposits and withdrawals
class ClientTask implements Runnable {
    private final BankAccount account;
    private final AtomicInteger totalDeposited;
    private final AtomicInteger totalWithdrawn;
    private final Random random = new Random();

    public ClientTask(BankAccount account, AtomicInteger totalDeposited, AtomicInteger totalWithdrawn) {
        this.account = account;
        this.totalDeposited = totalDeposited;
        this.totalWithdrawn = totalWithdrawn;
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            int amount = random.nextInt(500) + 1; // 1 to 500
            if (random.nextBoolean()) {
                account.deposit(amount);
                totalDeposited.addAndGet(amount);
            } else {
                if (account.withdraw(amount)) {
                    totalWithdrawn.addAndGet(amount);
                }
            }
            try {
                Thread.sleep(random.nextInt(50));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class Lab11_Task4 {
    public static void main(String[] args) throws InterruptedException {
        int initialBalance = 1000;
        BankAccount account = new BankAccount(initialBalance);

        // atomic counters used only to verify the final balance
        AtomicInteger totalDeposited = new AtomicInteger(0);
        AtomicInteger totalWithdrawn = new AtomicInteger(0);

        int numClients = 5;
        Thread[] clients = new Thread[numClients];

        for (int i = 0; i < numClients; i++) {
            clients[i] = new Thread(new ClientTask(account, totalDeposited, totalWithdrawn),
                    "Client-" + (i + 1));
            clients[i].start();
        }

        for (Thread t : clients) {
            t.join();
        }

        int expected = initialBalance + totalDeposited.get() - totalWithdrawn.get();

        System.out.println("\n===== Summary =====");
        System.out.println("Initial balance:  " + initialBalance);
        System.out.println("Total deposited:  " + totalDeposited.get());
        System.out.println("Total withdrawn:  " + totalWithdrawn.get());
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance:   " + account.getBalance());
        System.out.println(expected == account.getBalance() ? "Balance is accurate." : "Balance MISMATCH!");
    }
}