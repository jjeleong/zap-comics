package Controller;

import java.sql.*;

public class User {
    private int id;
    private String username;

    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    // Constructeur
    public User(String username) {
        this.username = username;
    }

    // Méthode pour ajouter un utilisateur dans la base de données
    public void addUser() {
        String query = "INSERT INTO users (username) VALUES (?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
            }
            System.out.println("Utilisateur ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Getter pour l'ID de l'utilisateur
    public int getId() {
        return id;
    }
}