package Controller.BDD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Controller.UserController;
import Model.Issue;
//Class to handle saving and retrieving comics in the database.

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

    public static void deleteComic(Connection conn, String comicId, String collectionName) throws SQLException {
        // Check if comic exists
        if (!comicExists(conn, comicId)) {
            System.out.println("Comic avec l'ID " + comicId + " n'existe pas dans la base de données.");
            return;
        }

        int collectionId;
        String query = "SELECT id FROM collection WHERE name = ? AND user_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, collectionName);
            stmt.setInt(2, UserController.getInstance().getUserId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                collectionId = rs.getInt("id");
            } else {
                throw new SQLException("Collection not found");
            }
        }
        
        // Get collection ID and delete from collection_comics
        String deleteQuery = "DELETE FROM collection_comics WHERE comic_id = ? AND collection_id = ?";
        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
            deleteStmt.setInt(1, Integer.parseInt(comicId));
            deleteStmt.setInt(2, collectionId);
            int rowsDeleted = deleteStmt.executeUpdate();
            if (rowsDeleted == 0) {
                throw new SQLException("Comic not found in collection");
            }
        }
    }

    // Save a comic from an Issue object
    public static void saveComicFromIssue(Connection conn, Issue issue) throws SQLException {
        String query = "INSERT INTO comics (id, title, image_url, description, release_date, issue_number, deck) VALUES (?, ?, ?, ?, ?, ?, ?)";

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
    }

    // Get comics by collection ID
    public static List<Issue> getComicsByCollection(Connection conn, int collectionId) throws SQLException {
        List<Issue> comics = new ArrayList<>();
        String query = "SELECT c.id, c.title, c.image_url, c.description, c.release_date, c.issue_number, c.deck "
                + "FROM comics c "
                + "JOIN collection_comics cc ON c.id = cc.comic_id "
                + "WHERE cc.collection_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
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
        }
        return comics;
    }
    
    public static Issue getIssueById(Connection conn, String issueId) throws SQLException {
        String query = "SELECT id, title, image_url, description, release_date, issue_number, deck "
                     + "FROM comics WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, issueId); // Paramétrer la requête avec l'ID du comic
            ResultSet rs = stmt.executeQuery();

            // Si un comic correspondant est trouvé
            if (rs.next()) {
                String title = rs.getString("title");
                LocalDate releaseDate = rs.getDate("release_date").toLocalDate();
                String imageUrl = rs.getString("image_url");
                String description = rs.getString("description");
                int issueNumber = rs.getInt("issue_number");
                String deck = rs.getString("deck");

                // Créez et renvoyez un nouvel objet Issue
                return new Issue(
                    issueId,
                    title,
                    imageUrl,
                    description,
                    releaseDate,
                    deck,
                    issueNumber,
                    new ArrayList<>(),  // teamCredits
                    new ArrayList<>(),  // characterCredits
                    new ArrayList<>(),  // storyArcCredits
                    "", // siteDetailUrl
                    null // volume
                );
            }
        }
        return null; // Retourne null si aucun issue n'est trouvé
    }
    public static List<Issue> getIssuesByTagAndUser(Connection conn, String tag, int userId) throws SQLException {
        List<Issue> issues = new ArrayList<>();
        
        // Requête SQL pour récupérer les comics par tag et utilisateur
        String query = "SELECT c.id, c.title, c.image_url, c.description, c.release_date, c.issue_number, c.deck "
                     + "FROM comics c "
                     + "JOIN USER_COMIC_TAGS ct ON c.id = ct.comic_id "
                     + "WHERE ct.tag = ? AND ct.user_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tag);  // Paramétrer la requête avec le tag
            stmt.setInt(2, userId);  // Paramétrer la requête avec l'ID utilisateur
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                // Créer un objet Issue à partir des résultats de la requête
                Issue issue = new Issue(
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
                issues.add(issue);
            }
        }
        return issues;
    }



    
}
