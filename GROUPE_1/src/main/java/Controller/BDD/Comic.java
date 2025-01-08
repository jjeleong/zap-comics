package Controller.BDD;

import java.sql.*;
import java.sql.Date;

public class Comic {
    private int id;
    private String title;
    private Date dateOfRelease;

    // Constructeur
    public Comic(String title, Date dateOfRelease) {
        this.title = title;
        this.dateOfRelease = dateOfRelease;
    }
    public double getAverageRating() {
        String query = "SELECT AVG(rating) AS average_rating FROM ratings WHERE comic_id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, this.id);  // ID du comic
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Récupérer la moyenne des notes
                return rs.getDouble("average_rating");
            } else {
                return 0.0;  // Aucun rating trouvé, retourner 0
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Méthode pour ajouter un comic à la base de données
    public void addComic(Connection conn) {
        if (title == null || dateOfRelease == null) {
            System.out.println("Les informations du comic sont incomplètes.");
            return;
        }
        if (isComicExists(conn)) {
            System.out.println("Le comic existe déjà dans la base de données.");
            return;
        }

        String query = "INSERT INTO comics (title, date_of_release) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setDate(2, dateOfRelease);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
                System.out.println("Comic ajouté avec succès : " + title + " (ID : " + this.id + ")");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + title);
            e.printStackTrace();
        }
    }

    // Getter pour l'ID du comic
    public int getId() {
        return id;
    }
    
    public boolean isComicExists(Connection conn) {
        String query = "SELECT COUNT(*) FROM comics WHERE title = ? AND date_of_release = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, this.title);
            stmt.setDate(2, this.dateOfRelease);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Retourne true si un doublon existe
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    
}
