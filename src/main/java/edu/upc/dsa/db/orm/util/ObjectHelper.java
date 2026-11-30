package edu.upc.dsa.db.orm.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Introspeccio d'objectes: llista d'atributs i acces via getters/setters (reflection).
 */
public class ObjectHelper {

    /** Noms dels atributs no estatics de la classe, en l'ordre en que estan declarats. */
    public static String[] getFields(Class<?> theClass) {
        List<String> result = new ArrayList<String>();
        for (Field f : theClass.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers())) {
                result.add(f.getName());
            }
        }
        return result.toArray(new String[0]);
    }

    public static String[] getFields(Object entity) {
        return getFields(entity.getClass());
    }

    private static String capitalize(String property) {
        return Character.toUpperCase(property.charAt(0)) + property.substring(1);
    }

    /** Crida getXxx() (o isXxx() per a booleans) i en retorna el valor. */
    public static Object getter(Object object, String property) {
        String cap = capitalize(property);
        Class<?> theClass = object.getClass();
        try {
            Method m;
            try {
                m = theClass.getMethod("get" + cap);
            } catch (NoSuchMethodException e) {
                m = theClass.getMethod("is" + cap);
            }
            return m.invoke(object);
        } catch (Exception e) {
            throw new RuntimeException("No es pot llegir la propietat '" + property + "' de " + theClass.getSimpleName(), e);
        }
    }

    /**
     * Crida setXxx(value). El nom de la propietat no distingeix majuscules
     * (les columnes de la BBDD poden tornar amb una altra capitalitzacio) i el valor
     * es converteix al tipus del parametre (p.ex. Long/Integer de JDBC a int, 0/1 a boolean).
     */
    public static void setter(Object object, String property, Object value) {
        String setterName = "set" + property;
        for (Method m : object.getClass().getMethods()) {
            if (m.getName().equalsIgnoreCase(setterName) && m.getParameterTypes().length == 1) {
                try {
                    m.invoke(object, convert(value, m.getParameterTypes()[0]));
                    return;
                } catch (Exception e) {
                    throw new RuntimeException("No es pot assignar la propietat '" + property + "' a " + object.getClass().getSimpleName(), e);
                }
            }
        }
        throw new RuntimeException("No hi ha setter per a '" + property + "' a " + object.getClass().getSimpleName());
    }

    private static Object convert(Object value, Class<?> type) {
        if (value == null) {
            if (type == int.class || type == long.class || type == double.class) return 0;
            if (type == boolean.class) return false;
            return null;
        }
        if (type.isInstance(value)) return value;
        if (type == int.class || type == Integer.class) return ((Number) value).intValue();
        if (type == long.class || type == Long.class) return ((Number) value).longValue();
        if (type == double.class || type == Double.class) return ((Number) value).doubleValue();
        if (type == boolean.class || type == Boolean.class) {
            if (value instanceof Number) return ((Number) value).intValue() != 0;
            return Boolean.parseBoolean(value.toString());
        }
        if (type == String.class) return value.toString();
        return value;
    }
}
