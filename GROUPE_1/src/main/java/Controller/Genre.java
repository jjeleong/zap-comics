package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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
        String checkQuery = "SELECT id FROM genre WHERE name = ?";
        String insertQuery = "INSERT INTO genre (name) VALUES (?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // Vérification si le genre existe déjà
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, this.name);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    this.id = rs.getInt("id"); // Récupérer l'ID du genre existant
                    System.out.println("Le genre '" + this.name + "' existe déjà avec ID : " + this.id);
                    return; // Ne pas insérer si le genre existe déjà
                }
            }

            // Si le genre n'existe pas, on peut l'ajouter
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, this.name);
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    this.id = rs.getInt(1); // Récupérer l'ID généré
                    System.out.println("Genre '" + this.name + "' ajouté avec succès avec ID : " + this.id);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout ou de la vérification du genre : " + this.name);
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