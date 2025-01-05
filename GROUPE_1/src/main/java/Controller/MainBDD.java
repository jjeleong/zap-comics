package Controller;

import java.sql.*;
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
            


            // Ajouter des genres
            Genre action = new Genre("Action");
            action.addGenre();
            
            Genre aventure = new Genre("Aventure");
            aventure.addGenre();
            
            Genre scienceFiction = new Genre("Science-Fiction");
            scienceFiction.addGenre();

            // Ajouter des films Spider-Man avec plusieurs genres
            List<Integer> spiderman1Genres = Arrays.asList(action.getId(), aventure.getId());
            Comic spiderman1 = new Comic("Spider-Man 1", "Sam Raimi", Date.valueOf("2002-05-03"), spiderman1Genres);
            spiderman1.addComic(conn);

            List<Integer> spiderman2Genres = Arrays.asList(action.getId(), aventure.getId());
            Comic spiderman2 = new Comic("Spider-Man 2", "Sam Raimi", Date.valueOf("2004-06-30"), spiderman2Genres);
            spiderman2.addComic(conn);

            List<Integer> spiderman3Genres = Arrays.asList(action.getId(), aventure.getId());
            Comic spiderman3 = new Comic("Spider-Man 3", "Sam Raimi", Date.valueOf("2007-05-04"), spiderman3Genres);
            spiderman3.addComic(conn);

            List<Integer> spiderman4Genres = Arrays.asList(action.getId(), scienceFiction.getId());
            Comic spiderman4 = new Comic("The Amazing Spider-Man 4", "Marc Webb", Date.valueOf("2012-07-03"), spiderman4Genres);
            spiderman4.addComic(conn);

            List<Integer> spiderman5Genres = Arrays.asList(action.getId(), scienceFiction.getId());
            Comic spiderman5 = new Comic("The Amazing Spider-Man 5", "Marc Webb", Date.valueOf("2014-05-02"), spiderman5Genres);
            spiderman5.addComic(conn);

            // Créer les utilisateurs
            User jean = new User("Jean");
            jean.addUser();
            User matheo = new User("Mathéo");
            matheo.addUser();

            // Créer les collections
            Collection jeanCollection = new Collection("Spider-Man Collection 1-3", jean.getId(), (List<Integer>) conn);
            jeanCollection.addCollection();
            jeanCollection.addComicsToCollection(conn);

            Collection matheoCollection = new Collection("Spider-Man Collection 4-5", matheo.getId(), (List<Integer>) conn);
            matheoCollection.addCollection();
            matheoCollection.addComicsToCollection(conn);

            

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
            stmt.executeUpdate(createUserComicsTable);
            stmt.executeUpdate(createComicsGenresTable);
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