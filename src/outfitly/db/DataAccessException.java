package outfitly.db;

/** A database operation failed. Unchecked, so the screens and services do not need try/catch everywhere. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
