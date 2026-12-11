package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Film {

    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne realisateur) {
        this.titre = titre;
        this.id = -1;
        this.id_real = realisateur.getId();
    }

    private Film(int id, int id_real, String titre) {
        this.id = id;
        this.id_real = id_real;
        this.titre = titre;
    }

    public static Film findById(int id) throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        PreparedStatement prep = connect.prepareStatement("SELECT * FROM film WHERE id=?;");
        prep.setInt(1, id);
        prep.execute();
        ResultSet rs = prep.getResultSet();
        Film res = null;
        if (rs.next()) {
            res = new Film(rs.getInt("id"), rs.getInt("id_rea"), rs.getString("titre"));
        }
        return res;
    }

    public Personne getRealisateur() throws SQLException {
        return Personne.findById(this.id_real);
    }

    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        PreparedStatement prep = connect.prepareStatement("SELECT * FROM film WHERE id_rea=?;");
        prep.setInt(1, p.getId());
        ResultSet rs = prep.executeQuery();
        ArrayList<Film> res = new ArrayList<>();
        while (rs.next()) {
            res.add(new Film(rs.getInt("id"), rs.getInt("id_rea"), rs.getString("titre")));
        }
        return res;
    }

    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        String createString = "CREATE TABLE film ( "
                + "id INTEGER AUTO_INCREMENT, "
                + "titre varchar(40) NOT NULL, "
                + "id_rea INTEGER DEFAULT NULL, "
                + "PRIMARY KEY (id), "
                + "FOREIGN KEY (id_rea) REFERENCES personne(id))";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
    }

    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        Statement stmt = connect.createStatement();
        stmt.executeUpdate("DROP TABLE IF EXISTS film");
    }

    public void delete() throws SQLException {
        if (this.id != -1) {
            Connection connect = DBConnection.getInstance().getConnection();
            PreparedStatement prep = connect.prepareStatement("DELETE FROM film WHERE id=?;");
            prep.setInt(1, this.id);
            prep.executeUpdate();
            this.id = -1;
        }
    }

    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        PreparedStatement prep = connect.prepareStatement("INSERT INTO film (titre, id_rea) VALUES (?,?);",
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, this.titre);
        prep.setInt(2, this.id_real);
        prep.executeUpdate();
        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            this.id = rs.getInt(1);
        }
    }

    private void update() throws SQLException {
        Connection connect = DBConnection.getInstance().getConnection();
        PreparedStatement prep = connect.prepareStatement("UPDATE film SET titre=?, id_rea=? WHERE id=?;");
        prep.setString(1, this.titre);
        prep.setInt(2, this.id_real);
        prep.setInt(3, this.id);
        prep.executeUpdate();
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    @Override
    public String toString() {
        return "Film [id=" + id + ", titre=" + titre + ", id_real=" + id_real + "]";
    }
}
