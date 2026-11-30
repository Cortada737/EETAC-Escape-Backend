package edu.upc.dsa.db.orm.util;

import java.util.Map;

/**
 * Genera les sentencies SQL a partir de la classe: nom de la classe = taula,
 * atributs = columnes, i "id" com a clau primaria. Els valors sempre van com a "?"
 * (PreparedStatement) per evitar SQL injection.
 */
public class QueryHelper {
    public static final String ID = "id";

    private static String table(Class<?> theClass) {
        return theClass.getSimpleName();
    }

    /** INSERT INTO User (id, username, ...) VALUES (?, ?, ...) */
    public static String createQueryINSERT(Object entity) {
        String[] fields = ObjectHelper.getFields(entity);
        StringBuilder sb = new StringBuilder("INSERT INTO ").append(table(entity.getClass())).append(" (");
        StringBuilder values = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(", ");
                values.append(", ");
            }
            sb.append(fields[i]);
            values.append("?");
        }
        sb.append(") VALUES (").append(values).append(")");
        return sb.toString();
    }

    /** SELECT * FROM User WHERE id = ? */
    public static String createQuerySELECT(Class<?> theClass) {
        return "SELECT * FROM " + table(theClass) + " WHERE " + ID + " = ?";
    }

    /** UPDATE User SET username = ?, ... WHERE id = ?  (l'id va l'ultim) */
    public static String createQueryUPDATE(Object entity) {
        StringBuilder sb = new StringBuilder("UPDATE ").append(table(entity.getClass())).append(" SET ");
        boolean first = true;
        for (String field : ObjectHelper.getFields(entity)) {
            if (field.equals(ID)) continue;
            if (!first) sb.append(", ");
            sb.append(field).append(" = ?");
            first = false;
        }
        sb.append(" WHERE ").append(ID).append(" = ?");
        return sb.toString();
    }

    /** DELETE FROM User WHERE id = ? */
    public static String createQueryDELETE(Class<?> theClass) {
        return "DELETE FROM " + table(theClass) + " WHERE " + ID + " = ?";
    }

    /** SELECT * FROM User WHERE 1=1 AND k1 = ? AND k2 = ?  (en l'ordre d'iteracio del map) */
    public static String createSelectFindAll(Class<?> theClass, Map<String, ?> params) {
        StringBuilder sb = new StringBuilder("SELECT * FROM ").append(table(theClass)).append(" WHERE 1=1");
        if (params != null) {
            for (String key : params.keySet()) {
                checkColumn(theClass, key);
                sb.append(" AND ").append(key).append(" = ?");
            }
        }
        return sb.toString();
    }

    /** Les claus dels filtres es concatenen al SQL: nomes acceptem atributs reals de la classe. */
    private static void checkColumn(Class<?> theClass, String column) {
        for (String f : ObjectHelper.getFields(theClass)) {
            if (f.equals(column)) return;
        }
        throw new IllegalArgumentException("Columna desconeguda '" + column + "' per a " + table(theClass));
    }
}
