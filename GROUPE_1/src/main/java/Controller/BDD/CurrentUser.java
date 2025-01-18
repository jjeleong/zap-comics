package Controller.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CurrentUser {

    private static CurrentUser instance;
    private int userId;
    private List<Integer> collectionIds;

    private CurrentUser() {
        collectionIds = new ArrayList<>();
    }

    public static CurrentUser getInstance() {
        if (instance == null) {
            instance = new CurrentUser();
        }
        return instance;
    }

    public void setUserId(int userId) {
        this.userId = userId;
        // Charger les collections de l'utilisateur
        this.collectionIds = getCollectionIdsForUser(userId);
    }

    public int getUserId() {
        return userId;
    }

    public List<Integer> getCollectionIds() {
        return new ArrayList<>(collectionIds);
    }

    // Méthode pour rafraîchir la liste des collections
    public void refreshCollections() {
        this.collectionIds = getCollectionIdsForUser(userId);
    }

    public void logout() {
        this.userId = -1;
        this.collectionIds.clear();
    }

    public void addCollectionId(int collectionId) {
        collectionIds.add(collectionId);
    }

    public static List<Integer> getCollectionIdsForUser(int userId) {
        List<Integer> collectionIds = new ArrayList<>();
        String query = "SELECT id FROM collection WHERE user_id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                collectionIds.add(rs.getInt("id"));
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des collections : " + e.getMessage());
            e.printStackTrace();
        }

        return collectionIds;
    }

    public static List<Integer> getCollectionIdsForUser(Connection conn, int userId) {
        List<Integer> collectionIds = new ArrayList<>();
        String query = "SELECT id FROM collection WHERE user_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    collectionIds.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des collections : " + e.getMessage());
            e.printStackTrace();
        }

        return collectionIds;
    }

}
