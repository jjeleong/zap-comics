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
                + "password VARCHAR(255) NOT NULL),"
                + "email VARCHAR(255) NOT NULL";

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

    private void addDefaultTagsForUser(Connection conn, int userId, List<String> defaultTags) {
        try {
            createDefaultComic(conn);
            String insertTagQuery = "INSERT INTO user_comic_tags (user_id, comic_id, tag) VALUES (?, ?, ?)";

            // Insert default tags for the user (set comic_id to 0 or another value for the default case)
            for (String tag : defaultTags) {
                try (PreparedStatement stmt = conn.prepareStatement(insertTagQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, -1);  // Assuming comic_id = 0 or another default comic ID (you can adjust this as needed)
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
            // Vérifier si le comic par défaut avec ID = -1 existe déjà
            String checkComicExistsQuery = "SELECT COUNT(*) FROM comics WHERE id = -1";
            try (PreparedStatement stmt = conn.prepareStatement(checkComicExistsQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    // Si le comic avec ID = -1 n'existe pas, le créer
                    String insertComicQuery = "INSERT INTO comics (id, title, release_date, image_url, description, issue_number, deck) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertComicQuery)) {
                        insertStmt.setInt(1, -1);
                        insertStmt.setString(2, "Default Comic");
                        insertStmt.setDate(3, Date.valueOf("2025-01-01")); // Date de sortie générique
                        insertStmt.setString(4, ""); // Pas d'URL d'image pour ce comic par défaut
                        insertStmt.setString(5, ""); // Pas de description
                        insertStmt.setInt(6, 1);  // Numéro d'édition générique
                        insertStmt.setString(7, ""); // Pas de texte supplémentaire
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
