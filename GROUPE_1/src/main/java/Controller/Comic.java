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
    private List<Integer> genreIds;  // Liste des genres associés à ce comic

    public Comic(String title, String author, Date dateOfRelease, List<Integer> genreIds) {
        this.title = title;
        this.author = author;
        this.dateOfRelease = dateOfRelease;
        this.genreIds = genreIds != null ? genreIds : new ArrayList<>();
    }

    // Méthode pour ajouter un film à la base de données
    public void addComic(Connection conn) {
        String query = "INSERT INTO comics (title, author, date_of_release) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setDate(3, dateOfRelease);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
            }

            // Associer ce comic aux genres
            addGenresToComic(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Ajouter des genres au comic
    public void addGenresToComic(Connection conn) {
        if (genreIds != null && !genreIds.isEmpty()) {
            String query = "INSERT INTO comics_genres (comic_id, genre_id) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                for (int genreId : genreIds) {
                    stmt.setInt(1, this.id);
                    stmt.setInt(2, genreId);
                    stmt.addBatch();  // Ajouter à un batch pour une insertion plus rapide
                }
                stmt.executeBatch();  // Exécuter le batch d'insertion des genres
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public int getId() {
        return id;
    }

    public void setGenreIds(List<Integer> genreIds) {
        this.genreIds = genreIds != null ? genreIds : new ArrayList<>();
    }
}
