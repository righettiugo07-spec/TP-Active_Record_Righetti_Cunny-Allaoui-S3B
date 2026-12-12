package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de l'active record Film (Q9 a Q12)
 * Les tables de test reprennent les donnees de testpersonne.sql.
 */
public class TestFilm {

    private Personne spielberg, scott, kubrick, fincher;

    /**
     * 12.1 cree et peuple les tables Personne puis Film
     * (Personne d'abord, a cause de la cle etrangere)
     */
    @BeforeEach
    public void avant() throws SQLException, RealisateurAbsentException {
        Personne.createTable();
        spielberg = new Personne("Spielberg", "Steven");
        spielberg.save();                                   // id 1
        scott = new Personne("Scott", "Ridley");
        scott.save();                                       // id 2
        kubrick = new Personne("Kubrick", "Stanley");
        kubrick.save();                                     // id 3
        fincher = new Personne("Fincher", "David");
        fincher.save();                                     // id 4

        Film.createTable();
        new Film("Arche perdue", spielberg).save();         // id 1
        new Film("Alien", scott).save();                    // id 2
        new Film("Temple Maudit", spielberg).save();        // id 3
        new Film("Blade Runner", scott).save();             // id 4
        new Film("Alien3", fincher).save();                 // id 5
        new Film("Fight Club", fincher).save();             // id 6
        new Film("Orange Mecanique", kubrick).save();       // id 7
    }

    /**
     * 12.1 supprime les tables Film puis Personne
     * (Film d'abord, a cause de la cle etrangere)
     */
    @AfterEach
    public void apres() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    // ===================== 9.1 constructeur =====================

    @Test
    public void testConstructeur() throws SQLException {
        Film f = new Film("Seven", fincher);
        assertEquals(-1, f.getId(), "un nouveau film doit avoir l'id -1");
        assertEquals("Seven", f.getTitre());
        assertEquals(4, f.getRealisateur().getId(), "id_real doit venir de la personne");
    }

    // ===================== 11.1 findById =====================

    @Test
    public void testFindByIdExistant() throws SQLException {
        Film f = Film.findById(2);
        assertNotNull(f);
        assertEquals(2, f.getId());
        assertEquals("Alien", f.getTitre());
    }

    @Test
    public void testFindByIdInexistant() throws SQLException {
        assertNull(Film.findById(42), "findById doit retourner null si l'id n'existe pas");
    }

    // ===================== 11.2 getRealisateur =====================

    @Test
    public void testGetRealisateur() throws SQLException {
        Personne p = Film.findById(7).getRealisateur();
        assertNotNull(p);
        assertEquals(3, p.getId());
        assertEquals("Kubrick", p.getNom());
    }

    // ===================== 12.3 findByRealisateur =====================

    @Test
    public void testFindByRealisateur() throws SQLException {
        ArrayList<Film> films = Film.findByRealisateur(spielberg);
        assertEquals(2, films.size(), "Spielberg a realise 2 films");
        assertEquals("Arche perdue", films.get(0).getTitre());
        assertEquals("Temple Maudit", films.get(1).getTitre());
    }

    @Test
    public void testFindByRealisateurSansFilm() throws SQLException {
        Personne nolan = new Personne("Nolan", "Christopher");
        nolan.save();
        assertTrue(Film.findByRealisateur(nolan).isEmpty());
    }

    // ===================== 12 delete =====================

    @Test
    public void testDelete() throws SQLException {
        Film f = Film.findById(1);
        f.delete();
        assertEquals(-1, f.getId(), "apres delete, l'id doit valoir -1");
        assertNull(Film.findById(1));
        assertEquals(1, Film.findByRealisateur(spielberg).size());
    }

    // ===================== 12 save =====================

    @Test
    public void testSaveNouveau() throws SQLException, RealisateurAbsentException {
        Film f = new Film("Seven", fincher);
        f.save();
        assertEquals(8, f.getId(), "l'id doit etre mis a jour par l'auto-increment");
        Film lu = Film.findById(8);
        assertEquals("Seven", lu.getTitre());
        assertEquals("Fincher", lu.getRealisateur().getNom());
    }

    @Test
    public void testSaveModification() throws SQLException, RealisateurAbsentException {
        Film f = Film.findById(5);
        f.setTitre("Alien 3");
        f.save();
        assertEquals(5, f.getId(), "l'id ne doit pas changer lors d'une mise a jour");
        assertEquals("Alien 3", Film.findById(5).getTitre());
        assertEquals(2, Film.findByRealisateur(fincher).size(), "pas de tuple ajoute");
    }

    // ===================== 12.2 / 12.4 RealisateurAbsentException =====================

    @Test
    public void testSaveRealisateurHorsBase() {
        // personne construite en dehors de la base : id == -1
        Personne nolan = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", nolan);
        assertThrows(RealisateurAbsentException.class, () -> f.save());
        assertEquals(-1, f.getId(), "le film ne doit pas avoir ete sauve");
    }

    @Test
    public void testSaveRealisateurSauveApresFilm() throws SQLException {
        // id_real est recopie a la construction : sauver la personne apres ne suffit pas
        Personne nolan = new Personne("Nolan", "Christopher");
        Film f = new Film("Inception", nolan);
        nolan.save();
        assertThrows(RealisateurAbsentException.class, () -> f.save());
    }

    @Test
    public void testSaveRealisateurSauveAvantFilm() throws SQLException, RealisateurAbsentException {
        Personne nolan = new Personne("Nolan", "Christopher");
        nolan.save();
        Film f = new Film("Inception", nolan);
        f.save();
        assertEquals(8, f.getId());
        assertEquals(1, Film.findByRealisateur(nolan).size());
    }

    @Test
    public void testRealisateurSupprime() throws SQLException {
        // la personne est supprimee apres la construction du film : id_real n'est plus valide
        Personne nolan = new Personne("Nolan", "Christopher");
        nolan.save();
        Film f = new Film("Inception", nolan);
        nolan.delete();
        // la cle etrangere refuse l'insertion d'un film dont le realisateur n'existe plus
        assertThrows(SQLException.class, () -> f.save());
    }

    @Test
    public void testDeleteRealisateurAyantDesFilms() {
        // la cle etrangere empeche de supprimer une personne qui a realise des films
        assertThrows(SQLException.class, () -> spielberg.delete());
    }
}
