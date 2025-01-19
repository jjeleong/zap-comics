package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.h2.tools.Server;

import Controller.BDD.Collection;
import Controller.BDD.User;

public class MainBDD {

    //Login information for H2
    private static final String URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;"; // H2 URL (file mode)
    private static final String USER = "sa"; // Default user for H2
    private static final String PASSWORD = ""; // Empty password for H2
    private Server h2ServerTcp;
    private Server h2ServerWeb;

    // Default Constructor
    public MainBDD() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            // Start H2 server in TCP mode
            h2ServerTcp = Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
            h2ServerWeb = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
            System.out.println("Serveur H2 démarré aux adresses suivantes :");
            System.out.println("TCP: jdbc:h2:tcp://localhost:9092/~/bdd_projet");
            System.out.println("Web: http://localhost:8082");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        // H2 Database Connection Test
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connexion à la base de données H2 réussie !");

            // Create tables if they do not exist
            createTables(conn);

            // Try to create admin user
            if (!doesUserExist(conn, "admin")) {
                User admin = new User("admin", "test");
                admin.addUser();
                Collection newCollection = new Collection("My Collection", admin.getId(), new ArrayList<>());
                newCollection.addCollection();
                System.out.println("Admin user created successfully");
            } else {
                System.out.println("Admin user already exists");
            }

            if (!doesUserExist(conn, "bob")) {
                User bob = new User("bob", "bob");
                bob.addUser();
                Collection newCollection = new Collection("My Collection", bob.getId(), new ArrayList<>());
                newCollection.addCollection();
                System.out.println("bob user created successfully");
            } else {
                System.out.println("bob user already exists");
            }

            // Try to create test user
            if (!doesUserExist(conn, "test")) {
                User testUser = new User("test", "test");
                testUser.addUser();
                Collection newCollection = new Collection("My Collection", testUser.getId(), new ArrayList<>());
                newCollection.addCollection();
                System.out.println("Test user created successfully");
            } else {
                System.out.println("Test user already exists");
            }

            System.out.println("Données de test générées avec succès !");
        } catch (Exception e) {
            System.err.println("Erreur lors de la génération des données de test : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTables(Connection conn) {
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics ("
                + "id INT PRIMARY KEY, "
                + "title VARCHAR(255), "
                + "release_date DATE, "
                + "image_url VARCHAR(255), "
                + "description TEXT, "
                + "issue_number INT, "
                + "deck TEXT"
                + ");";

        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(255) NOT NULL,"
                + "password VARCHAR(255) NOT NULL)";

        String createCollectionTable = "CREATE TABLE IF NOT EXISTS collection ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL, "
                + "user_id INT, "
                + "FOREIGN KEY (user_id) REFERENCES users(id))";

        String createCollectionComicsTable = "CREATE TABLE IF NOT EXISTS collection_comics ("
                + "collection_id INT, "
                + "comic_id INT, "
                + "PRIMARY KEY (collection_id, comic_id), "
                + "FOREIGN KEY (collection_id) REFERENCES collection(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        String createRatingsTable = "CREATE TABLE IF NOT EXISTS ratings ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "user_id INT, "
                + "comic_id INT, "
                + "rating INT, "
                + "FOREIGN KEY (user_id) REFERENCES users(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        String createTagsTable = "CREATE TABLE IF NOT EXISTS tags ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL UNIQUE"
                + ");";
            
        String createComicTagsTable = "CREATE TABLE IF NOT EXISTS comic_tags ("
                + "comic_id INT, "
                + "tag_id INT, "
                + "PRIMARY KEY (comic_id, tag_id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id), "
                + "FOREIGN KEY (tag_id) REFERENCES tags(id)"
                + ");";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createComicsTable);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createCollectionTable);
            stmt.executeUpdate(createCollectionComicsTable);
            stmt.executeUpdate(createRatingsTable);
            stmt.executeUpdate(createTagsTable);
            stmt.executeUpdate(createComicTagsTable);
            System.out.println("Tables créées avec succès.");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des tables : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean doesUserExist(Connection conn, String username) {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification de l'existence de l'utilisateur : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public static String getUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }

    public static String getPassword() {
        return PASSWORD;
    }
}
