package Controller.BDD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Controller.UserController;

public class UserComicTagsDAO {

    private Connection connection;

    public UserComicTagsDAO(Connection connection) {
        this.connection = UserController.getInstance().getConnection();
    }

    // Créer la table des tags
    public void createTagsTable() throws SQLException {
        String createTableQuery = "CREATE TABLE IF NOT EXISTS user_comic_tags ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "user_id INT, "
                + "comic_id INT, "
                + "tag VARCHAR(255), "
                + "FOREIGN KEY (user_id) REFERENCES users(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableQuery);
        }
    }

    // Ajouter un tag pour un comic et un utilisateur
    public void addTag(int userId, int comicId, String tag) throws SQLException {
        String insertTagQuery = "INSERT INTO user_comic_tags (user_id, comic_id, tag) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(insertTagQuery)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            stmt.setString(3, tag);
            stmt.executeUpdate();
        }
    }

    // Supprimer un tag pour un comic et un utilisateur
    public void removeTag(int userId, int comicId, String tag) throws SQLException {
        String deleteTagQuery = "DELETE FROM user_comic_tags WHERE user_id = ? AND comic_id = ? AND tag = ?";

        try (PreparedStatement stmt = connection.prepareStatement(deleteTagQuery)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            stmt.setString(3, tag);
            stmt.executeUpdate();
        }
    }
    
    public void removeTagFromComic(int userId, int comicId, String tag) throws SQLException {
        String query = "DELETE FROM USER_COMIC_TAGS WHERE USER_ID = ? AND COMIC_ID = ? AND TAG = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            stmt.setString(3, tag);
            stmt.executeUpdate();
        }
    }


    // Récupérer les tags d'un comic pour un utilisateur donné
    public List<String> getTagsForComic(int userId, int comicId) throws SQLException {
        String selectTagsQuery = "SELECT tag FROM user_comic_tags WHERE user_id = ? AND comic_id = ?";
        List<String> tags = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(selectTagsQuery)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tags.add(rs.getString("tag"));
            }
        }
        return tags;
    }

    // Récupérer les comics associés à un tag pour un utilisateur donné
    public List<Integer> getComicsForTag(int userId, String tag) throws SQLException {
        String selectComicsQuery = "SELECT comic_id FROM user_comic_tags WHERE user_id = ? AND tag = ?";
        List<Integer> comicIds = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(selectComicsQuery)) {
            stmt.setInt(1, userId);
            stmt.setString(2, tag);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                comicIds.add(rs.getInt("comic_id"));
            }
        }
        return comicIds;
    }
    // Méthode pour récupérer les tags d'un utilisateur pour un comic donné

    public List<String> getTagsFromDatabase(int userId, int comicId) throws SQLException {
        String query = "SELECT tag FROM user_comic_tags WHERE user_id = ? AND comic_id = ?";
        List<String> tags = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tags.add(rs.getString("tag"));
            }
        }

        return tags;
    }

    public List<String> getAllTagsForUser(int userId) throws SQLException {
        List<String> tags = new ArrayList<>();
        String query = "SELECT DISTINCT tag FROM user_comic_tags WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(rs.getString("tag"));
                }
            }
        }
        return tags;
    }

    public void addDefaultTagsForComic(int userId, int comicId, List<String> defaultTags) throws SQLException {
        String checkTagQuery = "SELECT COUNT(*) FROM user_comic_tags WHERE user_id = ? AND tag = ?";
        String insertTagQuery = "INSERT INTO user_comic_tags (user_id, tag) VALUES (?, ?)";
        String checkComicTagQuery = "SELECT COUNT(*) FROM user_comic_tags WHERE user_id = ? AND comic_id = ? AND tag = ?";
        String insertComicTagQuery = "INSERT INTO user_comic_tags (user_id, comic_id, tag) VALUES (?, ?, ?)";

        try (PreparedStatement checkTagStmt = connection.prepareStatement(checkTagQuery); PreparedStatement insertTagStmt = connection.prepareStatement(insertTagQuery); PreparedStatement checkComicTagStmt = connection.prepareStatement(checkComicTagQuery); PreparedStatement insertComicTagStmt = connection.prepareStatement(insertComicTagQuery)) {

            for (String tag : defaultTags) {
                // Vérifier si le tag existe déjà pour cet utilisateur
                checkTagStmt.setInt(1, userId);
                checkTagStmt.setString(2, tag);
                ResultSet tagResult = checkTagStmt.executeQuery();
                tagResult.next();
                if (tagResult.getInt(1) == 0) {
                    // Insérer le tag s'il n'existe pas
                    insertTagStmt.setInt(1, userId);
                    insertTagStmt.setString(2, tag);
                    insertTagStmt.executeUpdate();
                }

                // Vérifier si le tag est déjà associé à ce comic
                checkComicTagStmt.setInt(1, userId);
                checkComicTagStmt.setInt(2, comicId);
                checkComicTagStmt.setString(3, tag);
                ResultSet comicTagResult = checkComicTagStmt.executeQuery();
                comicTagResult.next();
                if (comicTagResult.getInt(1) == 0) {
                    // Lier le tag au comic s'il n'est pas encore lié
                    insertComicTagStmt.setInt(1, userId);
                    insertComicTagStmt.setInt(2, comicId);
                    insertComicTagStmt.setString(3, tag);
                    insertComicTagStmt.executeUpdate();
                }
            }
        }
    }

}
