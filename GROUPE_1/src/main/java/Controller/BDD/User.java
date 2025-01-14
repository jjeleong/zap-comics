package Controller.BDD;

import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User {
    private int id;
    private String username;
    private String password;

    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;";  // URL H2 (mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2

    // Constructeur
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Méthode pour ajouter un utilisateur dans la base de données
    public void addUser() {
        // Hachage du mot de passe
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        // Requête d'insertion dans la base de données
        String query = "INSERT INTO users (username, password) VALUES (?, ?)";
        
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, username);  // Set le nom d'utilisateur
            stmt.setString(2, hashedPassword);  // Set le mot de passe haché
            
            stmt.executeUpdate();  // Exécution de la requête
            
            // Récupération de l'ID généré automatiquement par la base de données
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);  // Assigner l'ID généré à l'objet User
                System.out.println("Utilisateur ajouté avec succès : " + username + " (ID: " + this.id + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Getter pour l'ID de l'utilisateur
    public int getId() {
        return id;
    }
    
    // Méthode pour hacher le mot de passe
    private String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }
    // Méthode pour vérifier le mot de passe
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur de vérification du mot de passe : " + e.getMessage());
            return false;
        }
    }

    public static int authenticateUserAndGetId(String username, String password) {
        String query = "SELECT id, password FROM users WHERE username = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String hashedPassword = rs.getString("password");
                if (checkPassword(password, hashedPassword)) {
                    return rs.getInt("id"); // Retourne l'ID si authentification réussie
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Retourne -1 si l'authentification échoue
    }


}

