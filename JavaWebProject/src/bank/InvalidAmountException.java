package bank;

/** User-defined UNCHECKED exception (extends RuntimeException): no throws needed. */
public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException(String message) { super(message); }
}
