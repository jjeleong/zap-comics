package Controller.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import View.MainView;
import View.Sections.CollectionPage;

/*This class manages the current user's session, including their ID,
 *  collections, database connection, and interactions with the view.
 */
public class CurrentUser {

    private static CurrentUser instance;
    private int userId;
    private List<Integer> collectionIds;
    private Connection connection;
    private MainView view;

    private CurrentUser() {
        collectionIds = new ArrayList<>();
    }

    public static CurrentUser getInstance() {
        if (instance == null) {
            instance = new CurrentUser();
        }
        return instance;
    }

    public static CurrentUser getInstance(MainView view) {
        if (instance == null) {
            instance = new CurrentUser();
        }
        instance.view = view;
        return instance;
    }

    public void setUserId(int userId) {
        this.userId = userId;
        // Charger les collections de l'utilisateur
        this.collectionIds = CurrentUser.getCollectionIdsForUser(this.getConnection(), userId);
    }

    public int getUserId() {
        return userId;
    }

    public List<Integer> getCollectionIds() {
        return new ArrayList<>(collectionIds);
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture de la connexion : " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void logout() {
        this.userId = -1;
        this.collectionIds.clear();
        closeConnection();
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
        }

        return collectionIds;
    }

    public void refreshCollections() {
        if (connection == null) {
            connection = getConnection();
        }
        this.collectionIds = getCollectionIdsForUser(connection, userId);
    }

    public void refreshCollectionComics() {
        CollectionPage collectionPage = (CollectionPage) view.getCollectionPage();
        if (collectionPage != null) {
            try {
                collectionPage.selectCollection(collectionPage.getSelectedCollection());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void refreshCollectionPage() {
        CollectionPage collectionPage = (CollectionPage) view.getCollectionPage();

        if (collectionPage == null) {
            return;
        }

        for (Integer collectionId : collectionIds) {
            String collectionName = Collection.getCollectionNameById(connection, collectionId);
            if (collectionName != null) {
                collectionPage.addCollection(collectionName);
            }
        }
        collectionPage.revalidate();
        collectionPage.repaint();
    }

    public void deleteComic(String comicId, String collectionName) {
        try {
            ComicDAO.deleteComic(this.getConnection(), comicId, collectionName);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        refreshCollectionComics();
    }

}
