package Controller.BDD;

import java.sql.*;

public class Rating {
    // Ajouter une note pour un comic
    public void addRating(int userId, int comicId, int rating) {
        // Vérifier si la note est valide (par exemple, entre 1 et 5)
        if (rating < 1 || rating > 5) {
            System.out.println("La note doit être comprise entre 1 et 5.");
            return;
        }

        String query = "INSERT INTO ratings (user_id, comic_id, rating) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);  // ID de l'utilisateur
            stmt.setInt(2, comicId); // ID du comic
            stmt.setInt(3, rating);  // La note donnée
            stmt.executeUpdate();     // Exécution de la requête
            System.out.println("Note ajoutée avec succès pour le comic " + comicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
