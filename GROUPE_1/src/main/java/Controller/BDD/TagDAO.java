package Controller.BDD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TagDAO {
    public static List<String> getAllTags(Connection conn) throws SQLException {
        List<String> tags = new ArrayList<>();
        String query = "SELECT name FROM tags";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tags.add(rs.getString("name"));
            }
        }
        return tags;
    }
    
    public static void addTag(Connection conn, String tagName) throws SQLException {
        String query = "INSERT INTO tags (name) VALUES (?) ON DUPLICATE KEY UPDATE name=name";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tagName);
            stmt.executeUpdate();
        }
    }
}
