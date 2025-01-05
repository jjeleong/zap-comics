package Controller;

import java.sql.*;

public class UserComic {
    private int userId;
    private int comicId;

    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    public UserComic(int userId, int comicId) {
        this.userId = userId;
        this.comicId = comicId;
    }

    // Méthode pour ajouter un comic à l'utilisateur
    public void addComicToUser() {
        String query = "INSERT INTO user_comics (user_id, comic_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            stmt.executeUpdate();
            System.out.println("Comic ajouté à la playlist de l'utilisateur.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}