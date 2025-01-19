package Controller.BDD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import Controller.UserController;

public class RatingDAO {

    // Rate the comic 
    public void addRating(int userId, int comicId, int rating) {
        Connection conn = UserController.getInstance().getConnection();
        // Check if the rating is valid 
        if (rating < 1 || rating > 5) {
            System.out.println("La note doit être comprise entre 1 et 5.");
            return;
        }

        String query = "INSERT INTO ratings (user_id, comic_id, rating) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);  // ID of the user 
            stmt.setInt(2, comicId); // ID of the comic
            stmt.setInt(3, rating);  // The given rate 
            stmt.executeUpdate();     // Execution of the request
            System.out.println("Note ajoutée avec succès pour le comic " + comicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public double getAverageRating(int comicId) {
        String query = "SELECT AVG(rating) as average FROM ratings WHERE comic_id = ?";
        Connection conn = UserController.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, comicId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("average");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public boolean hasUserRated(int userId, int comicId) {
        String query = "SELECT rating FROM ratings WHERE user_id = ? AND comic_id = ?";
        Connection conn = UserController.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, comicId);
            ResultSet rs = stmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update an existent rating 
    public void updateRating(int userId, int comicId, int rating) {
        if (rating < 1 || rating > 5) {
            System.out.println("La note doit être comprise entre 1 et 5.");
            return;
        }

        String query = "UPDATE ratings SET rating = ? WHERE user_id = ? AND comic_id = ?";
        Connection conn = UserController.getInstance().getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, rating);
            stmt.setInt(2, userId);
            stmt.setInt(3, comicId);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Note mise à jour avec succès pour le comic " + comicId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
