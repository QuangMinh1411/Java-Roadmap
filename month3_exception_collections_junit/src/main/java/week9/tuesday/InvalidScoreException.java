package week9.tuesday;

public class InvalidScoreException extends Exception {
    public InvalidScoreException(String message) {
        super(message);
    }

    public InvalidScoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
