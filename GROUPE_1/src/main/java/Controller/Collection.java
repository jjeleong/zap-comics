package Controller;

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
        String query = "INSERT INTO collection (name, user_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet", "sa", "");
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
            }

            // Ajouter les comics associés à cette collection dans la table de jointure
            addComicsToCollection(conn, comicIds);

            System.out.println("Collection ajoutée avec succès.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Méthode pour ajouter les comics associés à la collection dans la table de jointure
    public void addComicsToCollection(Connection conn, List<Integer> comicIds) {
        if (comicIds != null && !comicIds.isEmpty()) {
            String query = "INSERT INTO collection_comics (collection_id, comic_id) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                for (int comicId : comicIds) {
                    stmt.setInt(1, this.id);  // ID de la collection
                    stmt.setInt(2, comicId);  // ID du comic
                    stmt.addBatch();  // Ajouter à un batch
                }
                stmt.executeBatch();  // Exécuter le batch
                System.out.println("Comics ajoutés à la collection.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Getter pour l'ID de la collection
    public int getId() {
        return id;
    }
}
