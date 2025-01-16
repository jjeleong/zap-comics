package Controller.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Model.Issue;

public class ComicDAO {

    // Check if comic exists by ID
    private static boolean comicExists(Connection conn, String comicId) throws SQLException {
        String query = "SELECT COUNT(*) FROM comics WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(comicId));
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // Méthode pour enregistrer un comic à partir d'un objet Issue
    public static void saveComicFromIssue(Issue issue) {
        String query = "INSERT INTO comics (id, title, image_url, description, release_date, issue_number, deck) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
            // Check if comic already exists
            if (comicExists(conn, issue.getId())) {
                System.out.println("Comic with ID " + issue.getId() + " already exists in database");
                return;
            }

            // Generate a unique title if null
            String title = issue.getTitle();
            if (title == null || title.isEmpty()) {
                title = "Unknown Comic #" + issue.getId();
            }

            // Insert new comic
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, Integer.parseInt(issue.getId()));
                stmt.setString(2, title);
                stmt.setString(3, issue.getImageUrl() != null ? issue.getImageUrl() : "No Image");
                stmt.setString(4, issue.getDescription() != null ? issue.getDescription() : "No Description");
                stmt.setDate(5, issue.getDate() != null ? java.sql.Date.valueOf(issue.getDate()) : java.sql.Date.valueOf(LocalDate.now()));
                stmt.setInt(6, issue.getNumberInVol());
                stmt.setString(7, issue.getDeck() != null ? issue.getDeck() : "No Deck");

                stmt.executeUpdate();
                System.out.println("Comic ajouté avec succès dans la base de données !");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + e.getMessage());
        }
    }

    public static List<Issue> getComicsByCollection(int collectionId) {
        List<Issue> comics = new ArrayList<>();
        String query = "SELECT c.id, c.title, c.image_url, c.description, c.release_date, c.issue_number, c.deck "
                + "FROM comics c "
                + "JOIN collection_comics cc ON c.id = cc.comic_id "
                + "WHERE cc.collection_id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, collectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Issue comic = new Issue(
                        rs.getString("id"),
                        rs.getString("title"),
                        rs.getString("image_url"),
                        rs.getString("description"),
                        rs.getDate("release_date").toLocalDate(),
                        rs.getString("deck"),
                        rs.getInt("issue_number"),
                        new ArrayList<>(), // teamCredits
                        new ArrayList<>(), // characterCredits
                        new ArrayList<>(), // storyArcCredits
                        "", // siteDetailUrl
                        null // volume
                );
                comics.add(comic);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comics;
    }
}
