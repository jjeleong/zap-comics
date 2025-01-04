package Model;

import java.time.LocalDate;

/**
 * Issue class
 * 
 * Classe pour représenter un numéro de comics
 */
public class Issue {
    private String id;
    private String title;
    private String imageUrl; 
    private String description;
    private LocalDate date; 
    private int issueNumber; 
    private String deck; 

    public Issue(String id, String title, String imageUrl, String description, LocalDate date, int issueNumber, String deck) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.description = description;
        this.date = date;
        this.issueNumber = issueNumber;
        this.deck = deck;
    }
    
    ///--- Getters ---///
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public String getDeck() {
        return deck;
    }

    ///--- Setters ---///
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    public void setDeck(String deck) {
        this.deck = deck;
    }

    @Override
    public String toString() {
        return "ID: " + id +
               ", Title: " + title +
               ", Image: " + imageUrl +
               ", Description: " + description +
               ", Date: " + date +
               ", Issue Number: " + issueNumber +
               ", Deck: " + deck;
    }
}
