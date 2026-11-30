package edu.upc.dsa.db;

import org.apache.log4j.Logger;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Llegeix la configuracio de la BBDD de db.properties (classpath) i obre connexions JDBC.
 * Qualsevol valor es pot sobreescriure amb una propietat de sistema, p.ex. -Ddb.password=xxx
 */
public class DBUtils {
    private static final Logger logger = Logger.getLogger(DBUtils.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream in = DBUtils.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            } else {
                logger.warn("No s'ha trobat db.properties, s'usen els valors per defecte");
            }
        } catch (Exception e) {
            logger.error("Error llegint db.properties", e);
        }
    }

    private static String get(String key, String def) {
        return System.getProperty(key, props.getProperty(key, def));
    }

    public static String getDbHost() {
        return get("db.host", "127.0.0.1");
    }

    public static String getDbPort() {
        return get("db.port", "3306");
    }

    public static String getDb() {
        return get("db.name", "dsaDB");
    }

    public static String getDbUser() {
        return get("db.user", "userDB");
    }

    public static String getDbPasswd() {
        return get("db.password", "");
    }

    public static String getUrl() {
        return "jdbc:mariadb://" + getDbHost() + ":" + getDbPort() + "/" + getDb();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), getDbUser(), getDbPasswd());
    }
}
