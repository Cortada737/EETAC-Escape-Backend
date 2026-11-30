package edu.upc.dsa.db;

import edu.upc.dsa.db.orm.util.ObjectHelper;
import edu.upc.dsa.models.GameSession;
import edu.upc.dsa.models.User;
import org.junit.Assert;
import org.junit.Test;

public class ObjectHelperTest {

    @Test
    public void testGetFields() {
        Assert.assertArrayEquals(new String[]{"id", "username", "password", "email", "ects", "nivellActual"},
                ObjectHelper.getFields(User.class));
    }

    @Test
    public void testGetter() {
        User u = new User("Pepito", "1234", "pepito@upc.edu", 7);
        Assert.assertEquals("Pepito", ObjectHelper.getter(u, "username"));
        Assert.assertEquals(7, ObjectHelper.getter(u, "ects"));

        GameSession g = new GameSession("u1", "2026-11-26");
        g.setCompletat(true);
        Assert.assertEquals(true, ObjectHelper.getter(g, "completat"));   // isCompletat()
    }

    @Test
    public void testSetter() {
        User u = new User();
        ObjectHelper.setter(u, "username", "Grillo");
        ObjectHelper.setter(u, "NIVELLACTUAL", 3L);                         // case-insensitive + Long -> int
        Assert.assertEquals("Grillo", u.getUsername());
        Assert.assertEquals(3, u.getNivellActual());

        GameSession g = new GameSession();
        ObjectHelper.setter(g, "completat", 1);                             // TINYINT(1) -> boolean
        Assert.assertTrue(g.isCompletat());
    }
}
