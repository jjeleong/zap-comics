package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Genre {
    private int id;
    private String name;

    // Informations de connexion pour H2
    private static final String URL = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet";  // URL H2 (en mode fichier)
    private static final String USER = "sa";  // Utilisateur par défaut pour H2
    private static final String PASSWORD = "";  // Mot de passe vide pour H2 (par défaut)

    // Constructeurs
    public Genre() {}

    public Genre(String name) {
        this.name = name;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Méthode pour ajouter un genre dans la base de données
    public void addGenre() {
        // Vérification si le genre existe déjà
        String checkQuery = "SELECT COUNT(*) FROM genre WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            checkStmt.setString(1, this.name);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Le genre '" + this.name + "' existe déjà.");
                return;  // Si le genre existe déjà, ne pas insérer
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Si le genre n'existe pas, on peut l'ajouter
        String query = "INSERT INTO genre (name) VALUES (?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, this.name);
            stmt.executeUpdate();
            System.out.println("Genre '" + this.name + "' ajouté avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    @Override
    public String toString() {
        return "Genre{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}