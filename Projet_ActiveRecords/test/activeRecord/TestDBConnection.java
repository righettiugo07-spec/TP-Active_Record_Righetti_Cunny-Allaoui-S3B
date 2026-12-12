package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Q4 : tests du Singleton DBConnection
 * (necessite une seconde base nommee testpersonne2)
 */
public class TestDBConnection {

    @AfterEach
    public void apres() throws SQLException {
        // on remet la base par defaut pour ne pas perturber les autres tests
        DBConnection.getInstance().setNomDB("testpersonne");
    }

    @Test
    public void testUneSeuleInstance() {
        assertSame(DBConnection.getInstance(), DBConnection.getInstance(), "il ne doit exister qu'une instance de DBConnection");
    }

    @Test
    public void testTypeConnexion() throws SQLException {
        Object c = DBConnection.getInstance().getConnection();
        assertTrue(c instanceof java.sql.Connection, "la connexion doit etre de type java.sql.Connection");
    }

    @Test
    public void testUneSeuleConnexion() throws SQLException {
        Connection c1 = DBConnection.getInstance().getConnection();
        Connection c2 = DBConnection.getInstance().getConnection();
        Connection c3 = DBConnection.getInstance().getConnection();
        assertSame(c1, c2, "les connexions doivent etre le meme objet");
        assertSame(c1, c3, "les connexions doivent etre le meme objet");
    }

    @Test
    public void testChangementBase() throws SQLException {
        Connection c1 = DBConnection.getInstance().getConnection();
        assertEquals("testpersonne", c1.getCatalog(), "base de depart incorrecte");

        DBConnection.getInstance().setNomDB("testpersonne2");
        Connection c2 = DBConnection.getInstance().getConnection();
        assertNotSame(c1, c2, "une nouvelle connexion doit etre creee apres setNomDB");
        assertEquals("testpersonne2", c2.getCatalog(), "la base n'a pas ete changee");

        // apres le changement, c'est toujours la meme connexion qui est rendue
        assertSame(c2, DBConnection.getInstance().getConnection(), "la nouvelle connexion doit etre unique");
    }
}
