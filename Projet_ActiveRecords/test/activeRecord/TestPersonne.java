package activeRecord;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestPersonne {

    private Personne p1;
    private Personne p2;
    private Personne p3;
    private Personne p4;

    @BeforeEach
    public void setUp() throws SQLException {
        Personne.createTable();

        p1 = new Personne("Spielberg", "Steven");
        p2 = new Personne("Scott", "Ridley");
        p3 = new Personne("Kubrick", "Stanley");
        p4 = new Personne("Fincher", "David");

        p1.save();
        p2.save();
        p3.save();
        p4.save();
    }

    @AfterEach
    public void tearDown() throws SQLException {
        Personne.deleteTable();
    }

    // 1. Constructeur : id vaut -1 avant sauvegarde
    @Test
    public void testConstructeurIdMoinsUn() {
        Personne p = new Personne("Nolan", "Christopher");
        assertEquals(-1, p.getId());
        assertEquals("Nolan", p.getNom());
        assertEquals("Christopher", p.getPrenom());
    }

    // 2. findAll : retourne les 4 personnes insérées
    @Test
    public void testFindAll() throws SQLException {
        ArrayList<Personne> liste = Personne.findAll();
        assertEquals(4, liste.size());
    }

    // 3. findById : personne existante
    @Test
    public void testFindByIdExistant() throws SQLException {
        Personne trouvee = Personne.findById(p1.getId());
        assertNotNull(trouvee);
        assertEquals("Spielberg", trouvee.getNom());
        assertEquals("Steven", trouvee.getPrenom());
    }

    // 4. findById : id inexistant -> retourne null
    @Test
    public void testFindByIdInexistant() throws SQLException {
        Personne trouvee = Personne.findById(9999);
        assertNull(trouvee);
    }

    // 5. findByName : un seul résultat
    @Test
    public void testFindByNameUnSeul() throws SQLException {
        ArrayList<Personne> res = Personne.findByName("Kubrick");
        assertEquals(1, res.size());
        assertEquals("Stanley", res.get(0).getPrenom());
    }

    // 6. findByName : plusieurs résultats avec le même nom
    @Test
    public void testFindByNamePlusieurs() throws SQLException {
        Personne autreScott = new Personne("Scott", "Tony");
        autreScott.save();

        ArrayList<Personne> res = Personne.findByName("Scott");
        assertEquals(2, res.size());
    }

    // 7. findByName : aucun résultat -> liste vide
    @Test
    public void testFindByNameAucun() throws SQLException {
        ArrayList<Personne> res = Personne.findByName("Inconnu");
        assertTrue(res.isEmpty());
    }

    // 8. delete : suppression normale et id remis à -1
    @Test
    public void testDeleteNormal() throws SQLException {
        int ancienId = p2.getId();
        p2.delete();

        assertEquals(-1, p2.getId());
        assertNull(Personne.findById(ancienId));
        assertEquals(3, Personne.findAll().size());
    }

    // 9. delete : appeler delete deux fois de suite ne plante pas
    @Test
    public void testDeleteDeuxFois() throws SQLException {
        p3.delete();
        assertEquals(-1, p3.getId());

        assertDoesNotThrow(() -> p3.delete());
        assertEquals(-1, p3.getId());
        assertEquals(3, Personne.findAll().size());
    }

    // 10. delete : personne hors table (id == -1) ne modifie rien
    @Test
    public void testDeletePersonneHorsTable() throws SQLException {
        Personne horsTable = new Personne("Tarantino", "Quentin");
        assertDoesNotThrow(() -> horsTable.delete());
        assertEquals(-1, horsTable.getId());
        assertEquals(4, Personne.findAll().size());
    }

    // 11. save : insertion d'une nouvelle personne (récupération auto-incrément)
    @Test
    public void testSaveInsertion() throws SQLException {
        Personne nouvelle = new Personne("Villeneuve", "Denis");
        assertEquals(-1, nouvelle.getId());

        nouvelle.save();
        assertTrue(nouvelle.getId() > 0);
        assertEquals(5, Personne.findAll().size());

        Personne enBase = Personne.findById(nouvelle.getId());
        assertNotNull(enBase);
        assertEquals("Villeneuve", enBase.getNom());
    }

    // 12. save : mise à jour d'une personne déjà enregistrée
    @Test
    public void testSaveMiseAJour() throws SQLException {
        int idAvant = p4.getId();
        p4.setNom("Fincher-Modifie");
        p4.setPrenom("Dave");
        p4.save();

        assertEquals(idAvant, p4.getId());
        assertEquals(4, Personne.findAll().size());

        Personne enBase = Personne.findById(idAvant);
        assertEquals("Fincher-Modifie", enBase.getNom());
        assertEquals("Dave", enBase.getPrenom());
    }

    // 13. save : réinsertion après un delete (id était revenu à -1)
    @Test
    public void testSaveApresDelete() throws SQLException {
        p1.delete();
        assertEquals(-1, p1.getId());

        p1.save();
        assertTrue(p1.getId() > 0);
        assertEquals(4, Personne.findAll().size());
    }
}
