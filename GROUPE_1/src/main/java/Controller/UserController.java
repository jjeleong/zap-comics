package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Controller.BDD.ComicDAO;
import Model.BDD.Collection;
import View.CollectionView;
import View.MainView;

/*This class manages the current user's session, including their ID,
 *  collections, database connection, and interactions with the view.
 */
public class UserController {

    private static UserController instance;
    private int userId;
    private List<Integer> collectionIds;
    private Connection connection;
    private MainView view;

    private UserController() {
        collectionIds = new ArrayList<>();
    }

    public static UserController getInstance() {
        if (instance == null) {
            instance = new UserController();
        }
        return instance;
    }

    public static UserController getInstance(MainView view) {
        if (instance == null) {
            instance = new UserController();
        }
        instance.view = view;
        return instance;
    }

    public void setUserId(int userId) {
        this.userId = userId;
        // Charger les collections de l'utilisateur
        this.collectionIds = UserController.getCollectionIdsForUser(this.getConnection(), userId);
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
            System.err.println("Erreur lors de la connexion à la base de données : " + e.getMessage());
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
            }
        }
    }

    public void logout() {
        this.userId = -1;
        this.collectionIds.clear();
        closeConnection();
        view.getCollectionPage().clearCollections();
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

    public void refreshCollectionComics(boolean isDeleteRefresh) {
        CollectionView collectionPage = (CollectionView) view.getCollectionPage();
        if (collectionPage != null) {
            try {
                collectionPage.selectCollection(collectionPage.getSelectedCollection(), isDeleteRefresh);
            } catch (SQLException e) {
                System.err.println("Erreur lors de la récupération des comics de la collection : " + e.getMessage());
            }
        }
    }

    public void refreshCollectionPage() {
        CollectionView collectionPage = (CollectionView) view.getCollectionPage();
        if (collectionPage == null) return;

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
            System.err.println("Erreur lors de la suppression du comic : " + e.getMessage());
        }
        refreshCollectionComics(true);
    }

}
