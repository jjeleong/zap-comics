package Controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.h2.tools.Server;

import Model.BDD.Collection;
import Model.BDD.User;

public class MainBDD {

    //Login information for H2
    private static final String URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;"; // H2 URL (file mode)
    private static final String USER = "sa"; // Default user for H2
    private static final String PASSWORD = ""; // Empty password for H2

    // Default Constructor
    public MainBDD() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            // Start H2 server in TCP mode
            Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
            Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
            System.out.println("Serveur H2 démarré aux adresses suivantes :");
            System.out.println("TCP: jdbc:h2:tcp://localhost:9092/~/bdd_projet");
            System.out.println("Web: http://localhost:8082");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        // H2 Database Connection Test
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connection to H2 database successful !");

            // Create tables if they do not exist
            createTables(conn);
            List<String> defaultTags = Arrays.asList(
                    "Action",
                    "Adventure",
                    "Fantasy",
                    "Sci-Fi",
                    "Superhero",
                    "Mystery",
                    "Comedy",
                    "Horror",
                    "Drama",
                    "Romance",
                    "Déjà lu",
                    "Nouveauté",
                    "À lire",
                    "Favoris",
                    "Recommandé",
                    "Série",
                    "Collector",
                    "Indépendant",
                    "Marvel",
                    "DC",
                    "Avengers",
                    "Justice League",
                    "X-Men",
                    "Spider-Man",
                    "Batman",
                    "Superman",
                    "Iron Man",
                    "Wonder Woman",
                    "En cours de lecture",
                    "Terminé",
                    "Possédé"
            );

            // Try to create admin user
            if (!doesUserExist(conn, "admin")) {
                User admin = new User("admin", "test");
                admin.addUser();
                Collection newCollection = new Collection("My Collection", admin.getId(), new ArrayList<>());
                newCollection.addCollection();
                addDefaultTagsForUser(conn, admin.getId(), defaultTags);
                System.out.println("Admin user created successfully");
            } else {
                System.out.println("Admin user already exists");
            }
           
            // Try to create Bob
            if (!doesUserExist(conn, "bob")) {
                User bob = new User("bob", "bob");
                bob.addUser();
                Collection myCollection = new Collection("My Collection", bob.getId(), new ArrayList<>());
                Collection listeachat = new Collection("Liste d'achat", bob.getId(), new ArrayList<>());
                Collection marvel = new Collection("Marvel", bob.getId(), new ArrayList<>());
                myCollection.addCollection();
                listeachat.addCollection();
                marvel.addCollection();
                addDefaultTagsForUser(conn, bob.getId(), defaultTags);
                System.out.println("bob user created successfully");
            } else {
                System.out.println("bob user already exists");
            }
            
            //Try to create Alice 
            if (!doesUserExist(conn, "alice")) {
                User alice = new User("alice", "alice");
                alice.addUser();
                Collection myCollection = new Collection("My Collection", alice.getId(), new ArrayList<>());
                Collection listeachat = new Collection("Liste d'achat", alice.getId(), new ArrayList<>());
                myCollection.addCollection();
                listeachat.addCollection();
                addDefaultTagsForUser(conn, alice.getId(), defaultTags);
                System.out.println("alice user created successfully");
            } else {
                System.out.println("alice user already exists");
            }

            // Try to create test user
            if (!doesUserExist(conn, "test")) {
                User testUser = new User("test", "test");
                testUser.addUser();
                Collection newCollection = new Collection("My Collection", testUser.getId(), new ArrayList<>());
                newCollection.addCollection();
                addDefaultTagsForUser(conn, testUser.getId(), defaultTags);
                System.out.println("Test user created successfully");
            } else {
                System.out.println("Test user already exists");
            }

            System.out.println("Test data generated successfully !");
        } catch (Exception e) {
            System.err.println("Error generating test data : " + e.getMessage());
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
                + "username VARCHAR(255) NOT NULL, "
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

        String createtagTable = "CREATE TABLE IF NOT EXISTS user_comic_tags ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "user_id INT, "
                + "comic_id INT, "
                + "tag VARCHAR(255), "
                + "FOREIGN KEY (user_id) REFERENCES users(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createComicsTable);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createCollectionTable);
            stmt.executeUpdate(createCollectionComicsTable);
            stmt.executeUpdate(createRatingsTable);
            stmt.executeUpdate(createtagTable);
            System.out.println("Successfully created ables.");
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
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
            System.err.println("Error checking user existence: " + e.getMessage());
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

    private void addDefaultTagsForUser(Connection conn, int userId, List<String> defaultTags) {
        try {
            createDefaultComic(conn);
            String insertTagQuery = "INSERT INTO user_comic_tags (user_id, comic_id, tag) VALUES (?, ?, ?)";

            // Insert default tags for the user 
            for (String tag : defaultTags) {
                try (PreparedStatement stmt = conn.prepareStatement(insertTagQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, -1);  
                    stmt.setString(3, tag);
                    stmt.executeUpdate();
                }
            }

            System.out.println("Default tags added for user " + userId);
        } catch (SQLException e) {
            System.err.println("Error adding default tags for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createDefaultComic(Connection conn) {
        try {
            // Check if default comic with ID = -1 already exists
            String checkComicExistsQuery = "SELECT COUNT(*) FROM comics WHERE id = -1";
            try (PreparedStatement stmt = conn.prepareStatement(checkComicExistsQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    // If comic with ID = -1 does not exist, create it
                    String insertComicQuery = "INSERT INTO comics (id, title, release_date, image_url, description, issue_number, deck) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertComicQuery)) {
                        insertStmt.setInt(1, -1);
                        insertStmt.setString(2, "Default Comic");
                        insertStmt.setDate(3, Date.valueOf("2025-01-01")); //Generic release date
                        insertStmt.setString(4, ""); // No image url for this comic by default
                        insertStmt.setString(5, ""); // No descriptio
                        insertStmt.setInt(6, 1);  // Generic edition number
                        insertStmt.setString(7, ""); // No additional text
                        insertStmt.executeUpdate();
                        System.out.println("Default comic created with ID -1");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating default comic: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
