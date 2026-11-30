package edu.upc.dsa.db;

import edu.upc.dsa.db.orm.FactorySession;
import edu.upc.dsa.db.orm.Session;
import edu.upc.dsa.models.GameSession;
import edu.upc.dsa.models.Item;
import edu.upc.dsa.models.User;
import org.junit.After;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;

/**
 * Test d'integracio contra la MariaDB local (db.properties + db/schema.sql carregat).
 * Si no hi ha BBDD disponible, els tests se salten en lloc de fallar.
 */
public class SessionDBTest {
    private Session session;
    private User user;

    @Before
    public void setUp() {
        try {
            Connection c = DBUtils.getConnection();
            c.close();
        } catch (Exception e) {
            Assume.assumeNoException("MariaDB no disponible, se salta el test", e);
        }
        session = FactorySession.openSession();
        user = new User("test_" + System.nanoTime(), "pw", "test@upc.edu", 5);
    }

    @After
    public void tearDown() {
        if (session != null) {
            session.delete(user);   // GameSession s'esborra en cascada
            session.close();
        }
    }

    @Test
    public void testCrudUser() {
        session.save(user);

        User loaded = session.get(User.class, user.getId());
        Assert.assertNotNull(loaded);
        Assert.assertEquals(user.getUsername(), loaded.getUsername());
        Assert.assertEquals(5, loaded.getEcts());
        Assert.assertEquals(1, loaded.getNivellActual());

        loaded.setEcts(42);
        session.update(loaded);
        Assert.assertEquals(42, session.get(User.class, user.getId()).getEcts());

        HashMap<String, Object> params = new HashMap<String, Object>();
        params.put("username", user.getUsername());
        Assert.assertEquals(1, session.findAll(User.class, params).size());

        session.delete(loaded);
        Assert.assertNull(session.get(User.class, user.getId()));
    }

    @Test
    public void testGameSessionBoolean() {
        session.save(user);
        GameSession g = new GameSession(user.getId(), "2026-11-26");
        g.setCompletat(true);
        g.setPuntuacio(80);
        session.save(g);

        GameSession loaded = session.get(GameSession.class, g.getId());
        Assert.assertTrue(loaded.isCompletat());
        Assert.assertEquals(80, loaded.getPuntuacio());
    }

    @Test
    public void testSeedData() {
        List<Item> shop = session.query("SELECT * FROM Item WHERE tipus = ? ORDER BY preu", Item.class, "BOTIGA");
        Assert.assertEquals(3, shop.size());
        Assert.assertEquals("CAFE", shop.get(0).getId());
    }
}
