package Controller.BDD;

import Model.Issue;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ComicDAO {

    // Méthode pour enregistrer un comic à partir d'un objet Issue
    public static void saveComicFromIssue(Issue issue) {
        String query = "INSERT INTO comics (id, title, image_url, description, release_date, issue_number, deck) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {

            // Remplissage des paramètres de la requête
            stmt.setString(1, issue.getId());
            stmt.setString(2, issue.getTitle());
            stmt.setString(3, issue.getImageUrl());
            stmt.setString(4, issue.getDescription());
            stmt.setDate(5, java.sql.Date.valueOf(issue.getDate()));
            stmt.setInt(6, issue.getIssueNumber());
            stmt.setString(7, issue.getDeck());

            // Exécution de la requête
            stmt.executeUpdate();
            System.out.println("Comic ajouté avec succès dans la base de données !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + e.getMessage());
        }
    }
    /*
     public void saveIssueAsComic(Issue issue) {
    ComicDAO.saveComicFromIssue(issue);
}

     */
}
