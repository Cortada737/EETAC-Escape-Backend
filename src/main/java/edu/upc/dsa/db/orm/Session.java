package edu.upc.dsa.db.orm;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * ORM minim: CRUD generic sobre qualsevol model amb atribut "id",
 * constructor buit i getters/setters.
 */
public interface Session extends AutoCloseable {
    void save(Object entity);                                              // Crud

    <T> T get(Class<T> theClass, Object id);                               // cRud

    void update(Object entity);                                            // crUd

    void delete(Object entity);                                            // cruD

    <T> List<T> findAll(Class<T> theClass);

    <T> List<T> findAll(Class<T> theClass, Map<String, ?> params);

    /** Consulta SQL lliure amb parametres posicionals (?). */
    <T> List<T> query(String query, Class<T> theClass, Object... params);

    Connection getConnection();

    void close();
}
