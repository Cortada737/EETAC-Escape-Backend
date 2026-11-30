package edu.upc.dsa.db.orm;

import edu.upc.dsa.db.orm.util.ObjectHelper;
import edu.upc.dsa.db.orm.util.QueryHelper;
import org.apache.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SessionImpl implements Session {
    private static final Logger logger = Logger.getLogger(SessionImpl.class);
    private final Connection conn;

    public SessionImpl(Connection conn) {
        this.conn = conn;
    }

    public void save(Object entity) {
        String sql = QueryHelper.createQueryINSERT(entity);
        logger.debug(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            int i = 1;
            for (String field : ObjectHelper.getFields(entity)) {
                pstm.setObject(i++, ObjectHelper.getter(entity, field));
            }
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error a save de " + entity.getClass().getSimpleName(), e);
        }
    }

    public <T> T get(Class<T> theClass, Object id) {
        List<T> result = query(QueryHelper.createQuerySELECT(theClass), theClass, id);
        return result.isEmpty() ? null : result.get(0);
    }

    public void update(Object entity) {
        String sql = QueryHelper.createQueryUPDATE(entity);
        logger.debug(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            int i = 1;
            for (String field : ObjectHelper.getFields(entity)) {
                if (field.equals(QueryHelper.ID)) continue;
                pstm.setObject(i++, ObjectHelper.getter(entity, field));
            }
            pstm.setObject(i, ObjectHelper.getter(entity, QueryHelper.ID));
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error a update de " + entity.getClass().getSimpleName(), e);
        }
    }

    public void delete(Object entity) {
        String sql = QueryHelper.createQueryDELETE(entity.getClass());
        logger.debug(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setObject(1, ObjectHelper.getter(entity, QueryHelper.ID));
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Error a delete de " + entity.getClass().getSimpleName(), e);
        }
    }

    public <T> List<T> findAll(Class<T> theClass) {
        return findAll(theClass, null);
    }

    public <T> List<T> findAll(Class<T> theClass, Map<String, ?> params) {
        String sql = QueryHelper.createSelectFindAll(theClass, params);
        Object[] values = params == null ? new Object[0] : params.values().toArray();
        return query(sql, theClass, values);
    }

    public <T> List<T> query(String sql, Class<T> theClass, Object... params) {
        logger.debug(sql);
        List<T> result = new ArrayList<T>();
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstm.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = pstm.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int numColumns = rsmd.getColumnCount();
                while (rs.next()) {
                    T o = theClass.getDeclaredConstructor().newInstance();
                    for (int col = 1; col <= numColumns; col++) {
                        ObjectHelper.setter(o, rsmd.getColumnLabel(col), rs.getObject(col));
                    }
                    result.add(o);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Error a query de " + theClass.getSimpleName(), e);
        } catch (ReflectiveOperationException e) {
            throw new DAOException(theClass.getSimpleName() + " necessita un constructor buit public", e);
        }
        return result;
    }

    public Connection getConnection() {
        return conn;
    }

    public void close() {
        try {
            conn.close();
        } catch (SQLException e) {
            logger.error("Error tancant la connexio", e);
        }
    }
}
