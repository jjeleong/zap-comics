package Controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.h2.tools.Server;

public class MainBDD {
    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    // Méthode principale
    public static void main(String[] args) {
    	/*
    	try {
            // Démarrer le serveur H2
            Server h2Server = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082");
            h2Server.start();
            
            System.out.println("H2 Web Console démarrée à l'adresse http://localhost:8082");
            
            // Si vous souhaitez démarrer le serveur H2 en mode TCP (optionnel)
            // Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
*/
    	
    	
        // Test de connexion à la base de données H2
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connexion à la base de données H2 réussie !");

            // Création des tables si elles n'existent pas
            createTables(conn);

          /*   Exemple d'ajouts
            
            Genre genre = new Genre("Action");
            genre.addGenre();  // Ajouter un genre à la base de données

            Comic comic = new Comic("Spider-Man", "Stan Lee", Date.valueOf("1962-08-01"), Arrays.asList(1, 2));
            comic.addComic();  // Ajouter un comic à la base de données

            User user = new User("JohnDoe");
            user.addUser();  // Ajouter un utilisateur à la base de données

            UserComic userComic = new UserComic(user.getId(), comic.getId());
            userComic.addComicToUser();  // Ajouter un comic à un utilisateur
            
          	Créer une collection pour cet utilisateur avec plusieurs comics
            Collection collection = new Collection("Collection Spider-Man", user.getId(), Arrays.asList(1, 2)); // IDs des comics
            collection.addCollection();  // Ajouter la collection avec les comics associés
            */
        //    User user = new User("Jean");
        //    user.addUser();
           /* 
            // Créer deux genres
            Genre action = new Genre("Action");
            action.addGenre();  // Ajouter le genre "Action"
            System.out.println("ID du genre Action : " + action.getId());

            Genre aventure = new Genre("Aventure");
            aventure.addGenre();  // Ajouter le genre "Aventure"
            
            List<Integer> genres = List.of(action.getId(), aventure.getId()); // Associe les genres Action et Aventure
            System.out.println("ID des genres du film : " + genres);
            Comic spiderman = new Comic("Spider-Man", "Sam Raimi", Date.valueOf("2002-05-03"), genres);
            spiderman.addComic(conn); // Connexion existante passée en paramètre
*/
 

            // 1. Créer un utilisateur
            User jean = new User("Jean");
            jean.addUser();  // Ajouter l'utilisateur
            int jeanId = jean.getId();  // Récupérer l'ID de l'utilisateur

            // 2. Créer un genre
            Genre action = new Genre("Action");
            action.addGenre();  // Ajouter le genre

            // 3. Créer un film (comic)
            Comic spiderman1 = new Comic("Spider-Man 1", "Sam Raimi", Date.valueOf("2002-05-03"), List.of(action.getId()));
            spiderman1.addComic(conn);  // Ajouter le film

            // 4. Créer une collection pour l'utilisateur
            // Mettre le film (Spider-Man 1) dans la collection
            Collection jeanCollection = new Collection("Jean's Collection of Action Comics", jeanId, List.of(spiderman1.getId()));
            jeanCollection.addCollection();  // Ajouter la collection

            

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Méthode pour créer les tables dans la base de données
    private static void createTables(Connection conn) {
        String createGenreTable = "CREATE TABLE IF NOT EXISTS genre ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL UNIQUE)";
        
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "title VARCHAR(255) NOT NULL, "
                + "author VARCHAR(255) NOT NULL, "
                + "date_of_release DATE)";
        
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(255) NOT NULL)";
        
        String createUserComicsTable = "CREATE TABLE IF NOT EXISTS user_comics ("
                + "user_id INT, "
                + "comic_id INT, "
                + "PRIMARY KEY (user_id, comic_id), "
                + "FOREIGN KEY (user_id) REFERENCES users(id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id))";

        // Table collection
        String createCollectionTable = "CREATE TABLE IF NOT EXISTS collection ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "  // Correction de la syntaxe pour AUTO_INCREMENT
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
        String createComicsGenresTable = "CREATE TABLE IF NOT EXISTS comics_genres ("
                + "comic_id INT, "
                + "genre_id INT, "
                + "PRIMARY KEY (comic_id, genre_id), "
                + "FOREIGN KEY (comic_id) REFERENCES comics(id), "
                + "FOREIGN KEY (genre_id) REFERENCES genre(id))";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createGenreTable);
            stmt.executeUpdate(createComicsTable);
            stmt.executeUpdate(createUsersTable);
            stmt.executeUpdate(createComicsGenresTable);
            stmt.executeUpdate(createUserComicsTable);
            stmt.executeUpdate(createCollectionTable);  // Création de la table collection
            stmt.executeUpdate(createCollectionComicsTable);  // Création de la table collection_comics

            System.out.println("Tables créées avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    // Getters pour l'URL, l'utilisateur et le mot de passe (si nécessaire ailleurs)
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