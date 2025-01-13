package Controller.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import Model.Issue;

public class ComicDAO {

    // Méthode pour enregistrer un comic à partir d'un objet Issue
    public static void saveComicFromIssue(Issue issue) {
        String query = "INSERT INTO comics (id, title, image_url, description, release_date, issue_number, deck) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            // Remplissage des paramètres de la requête
            stmt.setInt(1, Integer.parseInt(issue.getId()));
            stmt.setString(2, issue.getTitle() != null ? issue.getTitle() : "Unknown Title");
            stmt.setString(3, issue.getImageUrl() != null ? issue.getImageUrl() : "No Image");
            stmt.setString(4, issue.getDescription() != null ? issue.getDescription() : "No Description");
            stmt.setDate(5, issue.getDate() != null ? java.sql.Date.valueOf(issue.getDate()) : java.sql.Date.valueOf(LocalDate.now()));
            stmt.setInt(6, issue.getIssueNumber());
            stmt.setString(7, issue.getDeck() != null ? issue.getDeck() : "No Deck");

            // Exécution de la requête
            stmt.executeUpdate();
            System.out.println("Comic ajouté avec succès dans la base de données !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + e.getMessage());
        }
    }
}
/*
     public void saveIssueAsComic(Issue issue) {
    ComicDAO.saveComicFromIssue(issue);
}

 */
