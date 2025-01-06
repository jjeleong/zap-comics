package Controller;

import java.sql.*;
import java.util.List;

import org.h2.tools.Server;

public class MainBDD {
    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    // Méthode principale
    public static void main(String[] args) {
        try {
            // Démarrer le serveur H2 en mode TCP
        	Server h2ServerTcp = Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
        	Server h2ServerWeb = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
        	System.out.println("Serveur H2 démarré aux adresses suivantes :");
        	System.out.println("TCP: jdbc:h2:tcp://localhost:9092/~/bdd_projet");
        	System.out.println("Web: http://localhost:8082");


        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Test de connexion à la base de données H2
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connexion à la base de données H2 réussie !");

            // Création des tables si elles n'existent pas
            createTables(conn);

            // Exemples
        
            User jean = new User("Jean");
            jean.addUser();  // Ajouter l'utilisateur
            int jeanId = jean.getId();  // Récupérer l'ID de l'utilisateur

      
            Comic spiderman1 = new Comic("Spider-Man 1", Date.valueOf("2002-05-03"));
            spiderman1.addComic(conn);  // Ajouter le comic

        
            Collection jeanCollection = new Collection("Jean's Collection of Comics", jeanId, List.of(spiderman1.getId()));
            jeanCollection.addCollection();  // Ajouter la collection

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // création des tables :
    private static void createTables(Connection conn) {
    	String createComicsTable = "CREATE TABLE IF NOT EXISTS comics ("
    	        + "id INT AUTO_INCREMENT PRIMARY KEY, "
    	        + "title VARCHAR(255) NOT NULL UNIQUE, "
    	        + "date_of_release DATE)";


        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(255) NOT NULL)";

        // Table collection
        String createCollectionTable = "CREATE TABLE IF NOT EXISTS collection ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL, "
                + "user_id INT, "
                + "FOREIGN KEY (user_id) REFERENCES users(id))";

        // Table collection_comics
        String createCollectionComicsTable = "CREATE TABLE IF NOT EXISTS collection_comics ("
                + "collection_id INT, "
                + "comic_id INT, "
                + "PRIMARY KEY (collection_id, comic_id), "
                + "FOREIGN KEY (collection_id) REFERENCES collection(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createComicsTable);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createCollectionTable);  
            stmt.executeUpdate(createCollectionComicsTable);  
            System.out.println("Tables créées avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
