package Model;

import javax.swing.*;

import Controller.MainController;
import View.Utilities.RoundedPanel;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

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
    private List<String> teamCredits;
    private List<String> characterCredits;
    private List<String> storyArcCredits;
    private String site_url;
    
    //Constructeurs

    public Issue(String id, String title, String imageUrl, String description, LocalDate date, int issueNumber, String deck,String site_url) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.description = description;
        this.date = date;
        this.issueNumber = issueNumber;
        this.deck = deck;
        this.site_url=site_url;
    }

    public Issue(String id, String title, String imageUrl, String description, LocalDate date, int issueNumber, String deck) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.description = description;
        this.date = date;
        this.issueNumber = issueNumber;
        this.deck = deck;
     
    }
    

    public Issue(String id, String title, String imageUrl, String description, LocalDate date, int issueNumber, String deck, 
                 List<String> teamCredits, List<String> characterCredits, List<String> storyArcCredits) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.description = description;
        this.date = date;
        this.issueNumber = issueNumber;
        this.deck = deck;
        this.teamCredits = teamCredits;
        this.characterCredits = characterCredits;
        this.storyArcCredits = storyArcCredits;
        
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
    public String getURL() {
    	return site_url;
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
    public List<String> getTeamCredits() {
        return teamCredits;
    }

    public List<String> getCharacterCredits() {
        return characterCredits;
    }

    public List<String> getStoryArcCredits() {
        return storyArcCredits;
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
    public JPanel createThumbnail(MainController controller) {
        // Création du panneau de vignettes avec bord arrondi
        RoundedPanel thumbnail = new RoundedPanel(40, Color.DARK_GRAY);
        thumbnail.setLayout(new BorderLayout());
        thumbnail.setPreferredSize(new Dimension(150, 250));
        thumbnail.setBackground(new Color(45, 45, 45));
        
        // Titre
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

       
        thumbnail.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                
                thumbnail.setBackground(new Color(60, 60, 60));
            }

            @Override
            public void mouseExited(MouseEvent e) {
            
                thumbnail.setBackground(new Color(45, 45, 45));
            }
           

            @Override
            public void mouseClicked(MouseEvent e) {                
                controller.handleIssueDetails(id);
            }
        });

        return thumbnail;
    }

 
    
}



