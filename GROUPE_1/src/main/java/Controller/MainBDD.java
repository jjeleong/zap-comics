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

        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Test de connexion à la base de données H2
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connexion à la base de données H2 réussie !");
            // Code de test de la BDD -> création de 2 utilisateurs, 5 comics et 2 collections liées aux users

            // Création des tables si elles n'existent pas
            createTables(conn);

            User admin = new User("admin", "test");
            admin.addUser();
            int adminId = admin.getId();

            User testUser = new User("test", "test");
            testUser.addUser();
            int testId = testUser.getId();
            /*
            // Création des comics
            Comic spiderman1 = new Comic("Spider-Man 1", Date.valueOf("2002-05-03"));
            spiderman1.addComic(conn);

            Comic batman1 = new Comic("Batman 1", Date.valueOf("2005-06-15"));
            batman1.addComic(conn);

            Comic ironman1 = new Comic("Iron-Man 1", Date.valueOf("2008-05-02"));
            ironman1.addComic(conn);

            Comic hulk1 = new Comic("Hulk 1", Date.valueOf("2003-06-20"));
            hulk1.addComic(conn);

            Comic thor1 = new Comic("Thor 1", Date.valueOf("2011-05-06"));
            thor1.addComic(conn);

            // Récupérer les IDs des comics
            int spidermanId = spiderman1.getId();
            int batmanId = batman1.getId();
            int ironmanId = ironman1.getId();
            int hulkId = hulk1.getId();
            int thorId = thor1.getId();

            // Création des collections pour Jean
            Collection jeanCollection1 = new Collection("Jean's First Collection", jeanId, List.of(spidermanId, batmanId));
            jeanCollection1.addCollection(); // Ajouter la première collection de Jean
            
            //  System.out.println("Collection initiale de Jean : " + jeanCollection1.getId());
            //  jeanCollection1.removeComicFromCollection(spiderman1.getId());
            
            Collection jeanCollection2 = new Collection("Jean's Second Collection", jeanId, List.of(ironmanId, hulkId));
            jeanCollection2.addCollection(); // Ajouter la deuxième collection de Jean

            // Création des collections pour Anne
            Collection anneCollection1 = new Collection("Anne's First Collection", anneId, List.of(thorId, spidermanId));
            anneCollection1.addCollection(); // Ajouter la première collection d'Anne
            
            Collection anneCollection2 = new Collection("Anne's Second Collection", anneId, List.of(batmanId, ironmanId));
            anneCollection2.addCollection(); // Ajouter la deuxième collection d'Anne
            
            Rating rating = new Rating();
            rating.addRating(admin.getId(), ironman1.getId(), 4);  // Jean donne une note de 4
            rating.addRating(testUser.getId(), ironman1.getId(), 2);  // Jean donne une note de 4

            // Afficher la note moyenne du comic
            double averageRating = ironman1.getAverageRating();
            System.out.println("La note moyenne de Spider-Man est : " + averageRating);
             */
            System.out.println("Données de test générées avec succès !");
        } catch (Exception e) {
            System.err.println("Erreur lors de la génération des données de test : " + e.getMessage());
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
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics ("
                + "id INT PRIMARY KEY, "
                + "title VARCHAR(255) NOT NULL UNIQUE, "
                + "date_of_release DATE, "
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

    public void initializeDatabase() {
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
