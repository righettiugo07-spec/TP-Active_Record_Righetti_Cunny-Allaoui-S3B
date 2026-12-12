package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Personne {

    private int id;
    private String nom;
    private String prenom;

    public Personne(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
        this.id = -1;
    }

    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    public int getId(){
        return this.id;
    }

    public static Personne findById(int id) throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM personne WHERE id = ?;";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, id);

        ResultSet rs = prep.executeQuery();
        Personne p = null;

        if (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            p = new Personne(id, nom, prenom);
        }
        return p;
    }

    public static ArrayList<Personne> findByName(String nom) throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM personne WHERE nom = ?;";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, nom);

        ResultSet rs = prep.executeQuery();
        ArrayList<Personne> lp = new ArrayList<>();

        while (rs.next()) {
            int id = rs.getInt("id");
            String prenom = rs.getString("prenom");
            lp.add(new Personne(id, nom, prenom));
        }
        return lp;
    }

    public static ArrayList<Personne> findAll() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM personne;";
        PreparedStatement prep = connect.prepareStatement(sql);

        ResultSet rs = prep.executeQuery();
        ArrayList<Personne> lp = new ArrayList<>();

        while (rs.next()) {
            int id = rs.getInt("id");
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            lp.add(new Personne(id, nom, prenom));
        }
        return lp;
    }

    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String createString = "CREATE TABLE personne ("
                + "id INTEGER AUTO_INCREMENT, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL, "
                + "PRIMARY KEY (id))";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
    }

    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String deleteString = "DROP TABLE personne;";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(deleteString);
    }

    // --- Partie 3 : toString ---
    @Override
    public String toString() {
        return "Personne [id=" + this.id + ", nom=" + this.nom + ", prenom=" + this.prenom + "]";
    }

    // --- Partie 4 (Q8.4) : delete ---
    public void delete() throws SQLException {
        if (this.id == -1) {
            return;
        }
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "DELETE FROM personne WHERE id = ?";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, this.id);
        prep.executeUpdate();
        this.id = -1;
    }

    // --- Partie 5 (Q8.5) : save, saveNew, update ---
    public void save() throws SQLException {
        if (this.id == -1) {
            this.saveNew();
        } else {
            this.update();
        }
    }

    private void saveNew() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";
        PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, this.nom);
        prep.setString(2, this.prenom);
        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            this.id = rs.getInt(1);
        }
    }

    private void update() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String sql = "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, this.nom);
        prep.setString(2, this.prenom);
        prep.setInt(3, this.id);
        prep.executeUpdate();
    }

    public String getNom(){
        return this.nom;
    }

    public String getPrenom(){
        return this.prenom;
    }

    public void setNom(String nom){
        this.nom = nom;
    }

    public void setPrenom(String prenom){
        this.prenom = prenom;
    }
}
