package Model.BDD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Controller.UserController;
// Classe modeling a comic 
public class Comic {

    private int id;
    private String title;
    private LocalDate dateOfRelease;
    private String imageUrl;
    private String description;
    private int issueNumber;
    private String deck;
    private List<String> teamCredits;
    private List<String> characterCredits;
    private List<String> storyArcCredits;

    // Constructors
    public Comic(String title, LocalDate dateOfRelease, String imageUrl, String description, int issueNumber, String deck) {
        this.title = title != null ? title : "Unknown Title";
        this.dateOfRelease = dateOfRelease != null ? dateOfRelease : LocalDate.now();
        this.imageUrl = imageUrl != null ? imageUrl : "No Image";
        this.description = description != null ? description : "No Description";
        this.issueNumber = issueNumber;
        this.deck = deck != null ? deck : "No Deck";
        this.teamCredits = new ArrayList<>();
        this.characterCredits = new ArrayList<>();
        this.storyArcCredits = new ArrayList<>();
    }

    public Comic(String title, LocalDate dateOfRelease) {
        this(title, dateOfRelease, null, null, 0, null);
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDateOfRelease() {
        return dateOfRelease;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    public String getDeck() {
        return deck;
    }

    public void setDeck(String deck) {
        this.deck = deck;
    }

    public List<String> getTeamCredits() {
        return teamCredits;
    }

    public void setTeamCredits(List<String> teamCredits) {
        this.teamCredits = teamCredits;
    }

    public List<String> getCharacterCredits() {
        return characterCredits;
    }

    public void setCharacterCredits(List<String> characterCredits) {
        this.characterCredits = characterCredits;
    }

    public List<String> getStoryArcCredits() {
        return storyArcCredits;
    }

    public void setStoryArcCredits(List<String> storyArcCredits) {
        this.storyArcCredits = storyArcCredits;
    }

    // Method to add a comic to the database using the UserController's connection
    public void addComic() {
        String query = "INSERT INTO comics (title, release_date, image_url, description, issue_number, deck) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = UserController.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, title);
            stmt.setDate(2, Date.valueOf(dateOfRelease));
            stmt.setString(3, imageUrl);
            stmt.setString(4, description);
            stmt.setInt(5, issueNumber);
            stmt.setString(6, deck);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                this.id = rs.getInt(1);
                System.out.println("Comic successfully added : " + title + " (ID : " + this.id + ")");
            }
        } catch (SQLException e) {
            System.err.println("Error while loading comic : " + title);
            e.printStackTrace();
        }
    }

    // Check if the comic exists in the database using the UserController's connection
    public boolean isComicExists() {
        String query = "SELECT COUNT(*) FROM comics WHERE title = ? AND release_date = ?";
        try (Connection conn = UserController.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, this.title);
            stmt.setDate(2, Date.valueOf(this.dateOfRelease));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Returns true if a duplicate exists
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Method to retrieve the average ratings of a comic using the UserController's connection
    public double getAverageRating() {
        String query = "SELECT AVG(rating) AS average_rating FROM ratings WHERE comic_id = ?";
        
        try (Connection conn = UserController.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, this.id); // ID of the comic 
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("average_rating");
            } else {
                return 0.0; // No rating found
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return "Comic [id=" + id + ", title=" + title + ", release_date=" + dateOfRelease
                + ", imageUrl=" + imageUrl + ", description=" + description
                + ", issueNumber=" + issueNumber + ", deck=" + deck + "]";
    }

    // Method to retrieve a comic by its ID using the UserController's connection
    public static Comic getComicById(int comicId) {
        String query = "SELECT * FROM comics WHERE id = ?";
        try (Connection conn = UserController.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, comicId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String title = rs.getString("title");
                LocalDate dateOfRelease = rs.getDate("release_date").toLocalDate();
                String imageUrl = rs.getString("image_url");
                String description = rs.getString("description");
                int issueNumber = rs.getInt("issue_number");
                String deck = rs.getString("deck");

                return new Comic(title, dateOfRelease, imageUrl, description, issueNumber, deck);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
