package Controller.BDD;

import java.sql.*;

public class H2DatabaseCheck {
    public static void main(String[] args) {
        // Informations de connexion
        String url = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;";
        String user = "sa";             // Utilisateur par défaut pour H2
        String password = "";           // Mot de passe vide par défaut pour H2

        // Test de connexion
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connexion réussie à la base de données H2.");

            // Vérification des tables existantes
            String query = "SHOW TABLES";  // Requête SQL pour lister les tables
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                System.out.println("Tables présentes dans la base de données H2 :");
                while (rs.next()) {
                    System.out.println("- " + rs.getString(1));  // Affiche le nom de chaque table
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Erreur lors de la connexion à la base de données H2 : " + e.getMessage());
        }
    }
}