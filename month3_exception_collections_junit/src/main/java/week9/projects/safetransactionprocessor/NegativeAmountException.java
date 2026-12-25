package week9.projects.safetransactionprocessor;

public final class NegativeAmountException extends Exception {
    public NegativeAmountException(String message) {
        super(message);
    }
}
