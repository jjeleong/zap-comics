package Controller.BDD;

import java.sql.*;
import java.util.List;

public class Collection {
    private int id;
    private String name;
    private int userId; // ID de l'utilisateur auquel la collection appartient
    private List<Integer> comicIds; // Liste des comics dans cette collection

    // Constructeur
    public Collection(String name, int userId, List<Integer> comicIds) {
        this.name = name;
        this.userId = userId;
        this.comicIds = comicIds;
    }

    // Méthode pour ajouter une collection à la base de données
    public void addCollection() {
        String insertCollectionQuery = "INSERT INTO collection (name, user_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(insertCollectionQuery, Statement.RETURN_GENERATED_KEYS)) {
             
            // Insérer la collection
            stmt.setString(1, name);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            
            // Récupérer l'ID généré pour la collection
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                }
            }

            // Ajouter les comics associés à cette collection
            addComicsToCollection(conn, comicIds);

            System.out.println("Collection ajoutée avec succès.");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la collection : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode pour ajouter les comics associés à la collection dans la table de jointure
    private void addComicsToCollection(Connection conn, List<Integer> comicIds) throws SQLException {
        String checkComicQuery = "SELECT COUNT(*) FROM comics WHERE id = ?";
        String insertJointureQuery = "INSERT INTO collection_comics (collection_id, comic_id) VALUES (?, ?)";
        
        for (int comicId : comicIds) {
            // Vérifier si le comic existe dans la table `comics`
            try (PreparedStatement checkStmt = conn.prepareStatement(checkComicQuery)) {
                checkStmt.setInt(1, comicId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        System.err.println("Comic avec l'ID " + comicId + " n'existe pas. Ignoré.");
                        continue; // Passer au prochain comic
                    }
                }
            }

            // Ajouter le comic dans la table de jointure
            try (PreparedStatement insertStmt = conn.prepareStatement(insertJointureQuery)) {
                insertStmt.setInt(1, this.id); // ID de la collection
                insertStmt.setInt(2, comicId); // ID du comic
                insertStmt.executeUpdate();
                System.out.println("Comic avec l'ID " + comicId + " ajouté à la collection.");
            } catch (SQLException e) {
                System.err.println("Erreur lors de l'ajout du comic avec l'ID " + comicId + " : " + e.getMessage());
            }
        }
    }

    // Getter pour l'ID de la collection
    public int getId() {
        return id;
    }
    
    public void removeComicFromCollection(int comicId) {
        String query = "DELETE FROM collection_comics WHERE collection_id = ? AND comic_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            // Assurez-vous que la collection_id est déjà définie dans la classe
            stmt.setInt(1, this.id);  // L'ID de la collection
            stmt.setInt(2, comicId);  // L'ID du comic à supprimer
            
            // Exécuter la suppression
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Le comic a été supprimé de la collection.");
            } else {
                System.out.println("Aucun comic trouvé avec cet ID dans la collection.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getName() {
        return name;
    }
    
    public List<Integer> getComicIds() {
        return comicIds;
    }
}
