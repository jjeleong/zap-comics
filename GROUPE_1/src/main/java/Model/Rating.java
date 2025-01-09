package Model;

public class Rating {
    private int id;
    private int issueId;  // Changé de comicId à issueId pour correspondre à la classe Issue
    private int userId;
    private int stars;
    private java.sql.Timestamp ratedAt;

    public Rating(int issueId, int userId, int stars) {
        this.issueId = issueId;
        this.userId = userId;
        this.stars = Math.min(Math.max(stars, 1), 5); // Assure que la note est entre 1 et 5
        this.ratedAt = new java.sql.Timestamp(System.currentTimeMillis());
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIssueId() { return issueId; }
    public int getUserId() { return userId; }
    public int getStars() { return stars; }
    public java.sql.Timestamp getRatedAt() { return ratedAt; }
}