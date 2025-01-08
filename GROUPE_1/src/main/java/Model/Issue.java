package Model;

import javax.swing.*;

import View.Utilities.RoundedPanel;

import java.awt.*;
import java.net.URL;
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

    /**
     * Create a JPanel with the title and image.
     */
    public JPanel createThumbnail() {
        RoundedPanel thumbnail = new RoundedPanel(40,Color.DARK_GRAY);
        thumbnail.setLayout(new BorderLayout());
        thumbnail.setPreferredSize(new Dimension(150, 250));
        thumbnail.setBackground(new Color(45, 45, 45));
        
        // Title 
        JLabel titleLabel = new JLabel(this.title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        thumbnail.add(titleLabel, BorderLayout.NORTH);

        // Image 
        try {
            if (this.imageUrl != null && !this.imageUrl.isEmpty()) {
                ImageIcon imageIcon = new ImageIcon(new URL(this.imageUrl));
                Image scaledImage = imageIcon.getImage().getScaledInstance(120, 180, Image.SCALE_SMOOTH);
                JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                imageLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
                thumbnail.add(imageLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            JLabel errorLabel = new JLabel("No Image", SwingConstants.CENTER);
            errorLabel.setForeground(Color.RED);
            thumbnail.add(errorLabel, BorderLayout.CENTER);
        }

        return thumbnail;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Issue Thumbnails Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new FlowLayout());
            frame.getContentPane().setBackground(new Color(18, 18, 18));

            // Example issues
            Issue issue1 = new Issue(
                "1",
                "Amazing Spider-Man #1",
                "https://comicvine.gamespot.com/a/uploads/original/0/4/623-796-667-1-batman.jpg",
                "The first issue of Amazing Spider-Man",
                LocalDate.of(1963, 3, 1),
                1,
                "The start of Spider-Man's adventures."
            );

            Issue issue2 = new Issue(
                "2",
                "Batman #1",
                "",
                "The first issue of Batman",
                LocalDate.of(1940, 4, 1),
                1,
                "The first appearance of Batman."
            );

            frame.add(issue1.createThumbnail());
            frame.add(issue2.createThumbnail());

            frame.pack();
            frame.setSize(400, 300);
            frame.setVisible(true);
        });
    }
}
