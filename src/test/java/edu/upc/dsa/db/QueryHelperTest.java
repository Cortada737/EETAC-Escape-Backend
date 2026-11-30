package edu.upc.dsa.db;

import edu.upc.dsa.db.orm.util.QueryHelper;
import edu.upc.dsa.models.Item;
import edu.upc.dsa.models.User;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class QueryHelperTest {

    @Test
    public void testInsert() {
        Assert.assertEquals("INSERT INTO User (id, username, password, email, ects, nivellActual) VALUES (?, ?, ?, ?, ?, ?)",
                QueryHelper.createQueryINSERT(new User("toni", "1234", "toni@upc.edu", 0)));
        Assert.assertEquals("INSERT INTO Item (id, nom, descripcio, preu, tipus) VALUES (?, ?, ?, ?, ?)",
                QueryHelper.createQueryINSERT(new Item("CAFE", "Cafe", "desc", 5, "BOTIGA")));
    }

    @Test
    public void testSelect() {
        Assert.assertEquals("SELECT * FROM User WHERE id = ?", QueryHelper.createQuerySELECT(User.class));
    }

    @Test
    public void testUpdate() {
        Assert.assertEquals("UPDATE User SET username = ?, password = ?, email = ?, ects = ?, nivellActual = ? WHERE id = ?",
                QueryHelper.createQueryUPDATE(new User()));
    }

    @Test
    public void testDelete() {
        Assert.assertEquals("DELETE FROM Item WHERE id = ?", QueryHelper.createQueryDELETE(Item.class));
    }

    @Test
    public void testFindAll() {
        Assert.assertEquals("SELECT * FROM User WHERE 1=1", QueryHelper.createSelectFindAll(User.class, null));

        LinkedHashMap<String, Object> params = new LinkedHashMap<String, Object>();
        params.put("username", "toni");
        params.put("ects", 10);
        Assert.assertEquals("SELECT * FROM User WHERE 1=1 AND username = ? AND ects = ?",
                QueryHelper.createSelectFindAll(User.class, params));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testFindAllRejectsUnknownColumn() {
        HashMap<String, Object> params = new HashMap<String, Object>();
        params.put("1=1; DROP TABLE User; --", "x");
        QueryHelper.createSelectFindAll(User.class, params);
    }
}
