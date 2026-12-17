package bank;

/** A bank account. Its methods THROW exceptions when a rule is broken. */
public class Account {
    private final String id;
    private double balance;
    private final double opening;

    public Account(String id, double balance) {
        this.id = id;
        this.balance = balance;
        this.opening = balance;
    }

    public String id() { return id; }
    public double balance() { return balance; }
    public void reset() { balance = opening; }

    public void deposit(double amt) {
        if (!(amt > 0)) throw new InvalidAmountException("Amount must be positive");
        balance += amt;
    }

    /** throws: warns callers that this method may raise a checked exception. */
    public void withdraw(double amt) throws InsufficientFundsException {
        if (!(amt > 0)) throw new InvalidAmountException("Amount must be positive");   // also rejects NaN
        if (amt > balance) throw new InsufficientFundsException(amt - balance);
        balance -= amt;
    }
}
