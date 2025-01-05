package Controller;

import java.sql.*;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Comic {
    private int id;
    private String title;
    private String author;
    private Date dateOfRelease;
    private List<Integer> genreIds = new ArrayList<>();
 

    public Comic(String title, String author, Date dateOfRelease, List<Integer> genreIds) {
        this.title = title;
        this.author = author;
        this.dateOfRelease = dateOfRelease;
        this.genreIds = (genreIds != null) ? genreIds : new ArrayList<>();
    }

    // Méthode pour ajouter un film à la base de données
    public void addComic(Connection conn) {
        if (title == null || author == null || dateOfRelease == null) {
            System.out.println("Les informations du comic sont incomplètes.");
            return;
        }

        String query = "INSERT INTO comics (title, author, date_of_release) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setDate(3, dateOfRelease);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
                System.out.println("Comic ajouté avec succès : " + title + " (ID : " + this.id + ")");
            }

            // Vérifiez si des genres sont associés avant d'appeler addGenresToComic
            if (genreIds != null && !genreIds.isEmpty()) {
                addGenresToComic(conn);
            } else {
                System.out.println("Aucun genre associé à ce comic : " + title);
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + title);
            e.printStackTrace();
        }
    }


    // Ajouter des genres au comic
 // Méthode dans la classe Comic
    public void addGenresToComic(Connection conn) {
        if (genreIds != null && !genreIds.isEmpty()) {
            String query = "INSERT INTO comics_genres (comic_id, genre_id) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                for (int genreId : genreIds) {
                    stmt.setInt(1, this.id); // ID du comic
                    stmt.setInt(2, genreId); // ID du genre
                    stmt.addBatch(); // Ajout au batch pour exécution groupée
                }
                stmt.executeBatch(); // Exécute tous les inserts
                System.out.println("Genres associés au comic avec succès.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Aucun genre à associer au comic.");
        }
    }


    // Méthode pour vérifier si un genre existe dans la table genre
    private boolean isGenreExist(Connection conn, int genreId) {
        String query = "SELECT COUNT(*) FROM genre WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, genreId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;  // Si une erreur se produit ou si le genre n'existe pas, retourner false
    }

    public int getId() {
        return id;
    }

    public void setGenreIds(List<Integer> genreIds) {
        this.genreIds = genreIds != null ? genreIds : new ArrayList<>();
    }
}
