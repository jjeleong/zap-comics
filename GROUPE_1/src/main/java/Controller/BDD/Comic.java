package Controller.BDD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
// Class to handle a comic in the database 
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

    // Method to add a comic to the database
    public void addComic(Connection conn) {
        String query = "INSERT INTO comics (title, date_of_release, image_url, description, issue_number, deck) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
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
                System.out.println("Comic ajouté avec succès : " + title + " (ID : " + this.id + ")");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du comic : " + title);
            e.printStackTrace();
        }
    }

    public boolean isComicExists(Connection conn) {
        String query = "SELECT COUNT(*) FROM comics WHERE title = ? AND date_of_release = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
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

    //Method to retrieve the average ratings of a comic
    public double getAverageRating() {
        String query = "SELECT AVG(rating) AS average_rating FROM ratings WHERE comic_id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", ""); PreparedStatement stmt = conn.prepareStatement(query)) {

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
        return "Comic [id=" + id + ", title=" + title + ", dateOfRelease=" + dateOfRelease
                + ", imageUrl=" + imageUrl + ", description=" + description
                + ", issueNumber=" + issueNumber + ", deck=" + deck + "]";
    }
}
