package bank;

/** User-defined CHECKED exception (extends Exception): callers must catch it or declare it with throws. */
public class InsufficientFundsException extends Exception {
    private final double shortBy;

    public InsufficientFundsException(double shortBy) {
        super("Insufficient funds: short by Rs " + shortBy);
        this.shortBy = shortBy;
    }

    public double getShortBy() { return shortBy; }
}
