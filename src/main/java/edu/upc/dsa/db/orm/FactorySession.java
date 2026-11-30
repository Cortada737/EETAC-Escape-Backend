package edu.upc.dsa.db.orm;

import edu.upc.dsa.db.DBUtils;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Obre sessions contra la BBDD. Us:
 * <pre>
 * try (Session session = FactorySession.openSession()) {
 *     session.save(user);
 * }
 * </pre>
 */
public class FactorySession {

    public static Session openSession() {
        try {
            return new SessionImpl(DBUtils.getConnection());
        } catch (SQLException e) {
            throw new DAOException("No es pot connectar a " + DBUtils.getUrl(), e);
        }
    }

    public static Session openSession(String url, String user, String password) {
        try {
            return new SessionImpl(DriverManager.getConnection(url, user, password));
        } catch (SQLException e) {
            throw new DAOException("No es pot connectar a " + url, e);
        }
    }
}
