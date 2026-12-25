package week9.projects.safetransactionprocessor;

public final class MalformedTransactionException extends Exception {
    public MalformedTransactionException(String message) {
        super(message);
    }
}
