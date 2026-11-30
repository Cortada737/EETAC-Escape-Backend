package edu.upc.dsa.db.orm;

/** Error d'acces a dades (embolcalla les SQLException perque no siguin checked). */
public class DAOException extends RuntimeException {
    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
