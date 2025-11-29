import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final String accountId;
    private double balance;
    private final ReentrantLock lock = new ReentrantLock();
    private final List<String> history = new ArrayList<>();

    public Account(String accountId) {
        this.accountId = accountId;
        this.balance = 0.0;
        history.add("Account " + accountId + " created with balance 0.0");
    }

    public String getAccountId() {
        return accountId;
    }

    public void deposit(double amount) {
        lock.lock();
        try {
            if (amount <= 0) {
                history.add("FAILED DEPOSIT: " + amount + " (non-positive)");
                return;
            }
            balance += amount;
            history.add("DEPOSIT: +" + amount + ", new balance=" + balance);
        } finally {
            lock.unlock();
        }
    }

    public boolean withdraw(double amount) {
        lock.lock();
        try {
            if (amount <= 0 || amount > balance) {
                history.add("FAILED WITHDRAWAL: " + amount + " attempted, balance=" + balance);
                return false;
            }
            balance -= amount;
            history.add("WITHDRAW: -" + amount + ", new balance=" + balance);
            return true;
        } finally {
            lock.unlock();
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public List<String> getHistorySnapshot() {
        lock.lock();
        try {
            return new ArrayList<>(history);
        } finally {
            lock.unlock();
        }
    }
}

    

