package Controller;

import java.sql.*;
import org.h2.tools.Server;

import Controller.BDD.User;

public class MainBDD {
    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;"; // URL H2 (mode fichier)
    private static final String USER = "sa"; // Utilisateur par défaut pour H2
    private static final String PASSWORD = ""; // Mot de passe vide pour H2
    private Server h2ServerTcp;
    private Server h2ServerWeb;

    // Constructeur par défaut
    public MainBDD() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            // Démarrer le serveur H2 en mode TCP
            h2ServerTcp = Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
            h2ServerWeb = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
            System.out.println("Serveur H2 démarré aux adresses suivantes :");
            System.out.println("TCP: jdbc:h2:tcp://localhost:9092/~/bdd_projet");
            System.out.println("Web: http://localhost:8082");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                System.out.println("Connexion à la base de données H2 réussie !");
                // Créer les tables si elles n'existent pas
                createTables(conn);

                // Vérifier et créer les utilisateurs tests si nécessaire
                if (!doesUserExist(conn, "admin")) {
                    User admin = new User("admin", "test");
                    admin.addUser();
                    System.out.println("Utilisateur 'admin' créé.");
                }

                if (!doesUserExist(conn, "test")) {
                    User testUser = new User("test", "test");
                    testUser.addUser();
                    System.out.println("Utilisateur 'test' créé.");
                }

            } catch (SQLException e) {
                System.err.println("Erreur lors de la connexion ou initialisation des données : " + e.getMessage());
                e.printStackTrace();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors du démarrage du serveur H2 : " + e.getMessage());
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

    private void createTables(Connection conn) {
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics (" +
                "id INT PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL UNIQUE, " +
                "date_of_release DATE, " +
                "image_url VARCHAR(255), " +
                "description TEXT, " +
                "issue_number INT, " +
                "deck TEXT" +
                ");";

        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(255) NOT NULL," +
                "password VARCHAR(255) NOT NULL)";

        String createCollectionTable = "CREATE TABLE IF NOT EXISTS collection (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "user_id INT, " +
                "FOREIGN KEY (user_id) REFERENCES users(id))";

        String createCollectionComicsTable = "CREATE TABLE IF NOT EXISTS collection_comics (" +
                "collection_id INT, " +
                "comic_id INT, " +
                "PRIMARY KEY (collection_id, comic_id), " +
                "FOREIGN KEY (collection_id) REFERENCES collection(id), " +
                "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        String createRatingsTable = "CREATE TABLE IF NOT EXISTS ratings (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "user_id INT, " +
                "comic_id INT, " +
                "rating INT, " +
                "FOREIGN KEY (user_id) REFERENCES users(id), " +
                "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createComicsTable);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createCollectionTable);
            stmt.executeUpdate(createCollectionComicsTable);
            stmt.executeUpdate(createRatingsTable);
            System.out.println("Tables créées avec succès.");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des tables : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void stopDatabase() {
        if (h2ServerTcp != null) {
            h2ServerTcp.stop();
        }
        if (h2ServerWeb != null) {
            h2ServerWeb.stop();
        }
        System.out.println("Serveur H2 arrêté.");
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
