package Model.BDD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.mindrot.jbcrypt.BCrypt;

public class User {
    private int id;
    private final String username;
    private final String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean addUser() {
        // Vérifier si l'utilisateur existe déjà
        String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            
            checkStmt.setString(1, username);  // Définir le nom d'utilisateur à vérifier
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                // L'utilisateur existe déjà, afficher un message d'information
                System.out.println("L'utilisateur avec ce nom existe déjà.");
                return false;  // Ne pas continuer, arrêter l'exécution de la méthode
            }
            
            // Si l'utilisateur n'existe pas, procéder à l'ajout
            // Hash du mot de passe
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            
            // Requête d'insertion
            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            
            try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, username);  // Définir le nom d'utilisateur
                stmt.setString(2, hashedPassword);  // Définir le mot de passe hashé
                
                stmt.executeUpdate();  // Exécuter la requête
                
                // Récupérer l'ID généré automatiquement par la base de données
                ResultSet resultSet = stmt.getGeneratedKeys();
                if (resultSet.next()) {
                    this.id = resultSet.getInt(1);  // Assigner l'ID généré à l'objet User
                    System.out.println("Utilisateur ajouté avec succès : " + username + " (ID: " + this.id + ")");
                    return true;
                }
            }
            
        } catch (SQLException e) {
            // Si une erreur SQL se produit (autre que la duplication de l'utilisateur), afficher un message générique
            System.err.println("Erreur SQL : " + e.getMessage());
        }
		return false;
        
    }



    public int getId() {
        return id;
    }

    //Method to verify password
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
                    return rs.getInt("id"); // Returns the ID if authentication is successful
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error: " + e.getMessage());
        }
        return -1; // Returns -1 if authentication fails
    }

    public static boolean createUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
            // Vérifier si l'utilisateur existe déjà
            String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false; // L'utilisateur existe déjà
                }
            }

            // Créer le nouvel utilisateur
            String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, BCrypt.hashpw(password, BCrypt.gensalt())); // Hachage du mot de passe
                insertStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de l'utilisateur : " + e.getMessage());
            return false;
        }
    }
}

