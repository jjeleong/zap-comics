package Controller.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class Collection {

    private int id;
    private String name;
    private int userId; // ID de l'utilisateur auquel la collection appartient
    private List<Integer> comicIds; // Liste des comics dans cette collection

    // Constructeur
    public Collection(String name, int userId, List<Integer> comicIds) {
        this.name = name;
        this.userId = userId;
        this.comicIds = comicIds;
    }

    // Méthode pour ajouter une collection à la base de données
    public void addCollection() {
        String checkCollectionQuery = "SELECT id FROM collection WHERE name = ? AND user_id = ?";
        String insertCollectionQuery = "INSERT INTO collection (name, user_id) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement checkStmt = conn.prepareStatement(checkCollectionQuery); PreparedStatement insertStmt = conn.prepareStatement(insertCollectionQuery, Statement.RETURN_GENERATED_KEYS)) {

            // Vérifier si la collection existe déjà
            checkStmt.setString(1, name);
            checkStmt.setInt(2, userId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("La collection existe déjà.");
                    return;
                }
            }

            // Insérer la collection
            insertStmt.setString(1, name);
            insertStmt.setInt(2, userId);
            insertStmt.executeUpdate();

            // Récupérer l'ID généré pour la collection
            try (ResultSet rs = insertStmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }

            System.out.println("Collection ajoutée avec succès.");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la collection : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void addComicToCollection(int userId, int collectionId, int comicId) {
        String checkComicQuery = "SELECT COUNT(*) FROM comics WHERE id = ?";
        String checkCollectionQuery = "SELECT COUNT(*) FROM collection_comics WHERE collection_id = ? AND comic_id = ?";
        String insertJointureQuery = "INSERT INTO collection_comics (collection_id, comic_id) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
            // Check if comic exists in comics table
            try (PreparedStatement checkStmt = conn.prepareStatement(checkComicQuery)) {
                checkStmt.setInt(1, comicId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    System.err.println("Comic avec l'ID " + comicId + " n'existe pas. Ignoré.");
                    return;
                }
            }

            // Check if comic is already in collection
            try (PreparedStatement checkCollectionStmt = conn.prepareStatement(checkCollectionQuery)) {
                checkCollectionStmt.setInt(1, collectionId);
                checkCollectionStmt.setInt(2, comicId);
                ResultSet rs = checkCollectionStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Comic avec l'ID " + comicId + " est déjà dans la collection.");
                    return;
                }
            }

            // Add comic to collection if not already present
            try (PreparedStatement insertStmt = conn.prepareStatement(insertJointureQuery)) {
                insertStmt.setInt(1, collectionId);
                insertStmt.setInt(2, comicId);
                insertStmt.executeUpdate();
                System.out.println("Comic avec l'ID " + comicId + " ajouté à la collection.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic avec l'ID " + comicId + " : " + e.getMessage());
        }
    }

// Méthode pour supprimer un comic d'une collection
    public static void removeComicFromCollection(int userId, int collectionId, int comicId) {
        String query = "DELETE FROM collection_comics WHERE collection_id = ? AND comic_id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            // Assurez-vous que la collection_id est déjà définie dans la classe
            stmt.setInt(1, collectionId);  // L'ID de la collection
            stmt.setInt(2, comicId);  // L'ID du comic à supprimer

            // Exécuter la suppression
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Le comic a été supprimé de la collection.");
            } else {
                System.out.println("Aucun comic trouvé avec cet ID dans la collection.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

// Getter pour l'ID de la collection
    public int getId() {
        return id;
    }

    public void removeComicFromCollection(int comicId) {
        String query = "DELETE FROM collection_comics WHERE collection_id = ? AND comic_id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            // Assurez-vous que la collection_id est déjà définie dans la classe
            stmt.setInt(1, this.id);  // L'ID de la collection
            stmt.setInt(2, comicId);  // L'ID du comic à supprimer

            // Exécuter la suppression
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Le comic a été supprimé de la collection.");
            } else {
                System.out.println("Aucun comic trouvé avec cet ID dans la collection.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int getCollectionId(String collectionName, int userId) {
        String query = "SELECT id FROM collection WHERE name = ? AND user_id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, collectionName);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de l'ID de la collection : " + e.getMessage());
            e.printStackTrace();
        }
        return -1; // Retourne -1 si la collection n'est pas trouvée
    }

    public static String getCollectionNameById(int collectionId) {
        String query = "SELECT name FROM collection WHERE id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, collectionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du nom de la collection : " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public static String getCollectionNameById(Connection conn, int collectionId) {
        String query = "SELECT name FROM collection WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, collectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du nom de la collection : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

}
