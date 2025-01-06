package Controller;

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

    // Méthode pour ajouter un comic à la base de données
    public void addComic(Connection conn) {
        if (title == null || dateOfRelease == null) {
            System.out.println("Les informations du comic sont incomplètes.");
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
}
