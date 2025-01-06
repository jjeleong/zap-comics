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
        String createComicsTable = "CREATE TABLE IF NOT EXISTS comics (" +
                                   "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                   "title VARCHAR(255) NOT NULL, " +
                                   "date_of_release DATE)";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // Création de la table 'comics'
            stmt.executeUpdate(createComicsTable);
            System.out.println("Table 'comics' créée avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Méthode pour ajouter un comic
    public static void addComic(String title, String date_of_release) {
        String query = "INSERT INTO comics (title, date_of_release) VALUES (?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.setString(2, date_of_release);
            stmt.executeUpdate();
            System.out.println("Comic '" + title + "' ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Créer les tables si elles n'existent pas déjà
        createTables();

        // Ajouter un comic
       // addComic("Spider-Man", "1962-08-01");
    }
}
