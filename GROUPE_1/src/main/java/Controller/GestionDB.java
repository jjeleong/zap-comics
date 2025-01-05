package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class GestionDB {

    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    // Connexion à la base de données
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Méthode pour créer les tables
    public static void createTables() {
        String createGenreTable = "CREATE TABLE IF NOT EXISTS genre (" +
                                  "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                  "name VARCHAR(255) NOT NULL)";
        
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics (" +
                                   "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                   "title VARCHAR(255) NOT NULL, " +
                                   "author VARCHAR(255) NOT NULL, " +
                                   "date_of_release DATE, " +
                                   "genre_id INT, " +
                                   "FOREIGN KEY (genre_id) REFERENCES genre(id))";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // Création de la table 'genre'
            stmt.executeUpdate(createGenreTable);
            System.out.println("Table 'genre' créée avec succès.");
            
            // Création de la table 'comics'
            stmt.executeUpdate(createComicsTable);
            System.out.println("Table 'comics' créée avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Méthode pour insérer un genre
    public static void addGenre(String name) {
        String query = "INSERT INTO genre (name) VALUES (?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.executeUpdate();
            System.out.println("Genre '" + name + "' ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Méthode pour ajouter un comic
    public static void addComic(String title, String author, String date_of_release, int genreId) {
        String query = "INSERT INTO comics (title, author, date_of_release, genre_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, date_of_release);
            stmt.setInt(4, genreId);
            stmt.executeUpdate();
            System.out.println("Comic '" + title + "' ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Créer les tables si elles n'existent pas déjà
        createTables();
        
        // Ajouter un genre
        addGenre("Action");
        
        // Ajouter un comic
        addComic("Spider-Man", "Stan Lee", "1962-08-01", 1);  // Le genre "Action" a l'id 1
    }
}