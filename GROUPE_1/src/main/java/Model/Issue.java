package Model;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import Controller.MainController;
import Controller.UserController;
import View.Utilities.RoundedPanel;

//Class modeling a comic issue
public class Issue {

    private String id;
    private String title;
    private String imageUrl;
    private String description;
    private LocalDate date;
    private String deck;
    private int numberInVol;
    private List<String> teamCredits;
    private List<String> characterCredits;
    private List<String> storyArcCredits;
    private String site_url;
    private String volume;
    private List<String> tags;

    public Issue(String id, String title, String imageUrl, String description, LocalDate date,
            String deck, Integer numberInVol,
            List<String> teamCredits, List<String> characterCredits,
            List<String> storyArcCredits, String site_url, String volume) {
        this.id = id != null ? id : "Unknown ID";
        this.title = title != null ? title : "Untitled";
        this.imageUrl = imageUrl;
        this.description = description;
        this.date = date;
        this.deck = deck != null ? deck : "";
        this.numberInVol = numberInVol != null ? numberInVol : 0;
        this.teamCredits = teamCredits != null ? teamCredits : new ArrayList<>();
        this.characterCredits = characterCredits != null ? characterCredits : new ArrayList<>();
        this.storyArcCredits = storyArcCredits != null ? storyArcCredits : new ArrayList<>();
        this.site_url = site_url;
        this.volume = volume != null ? volume : "";
    }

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

    public String getDeck() {
        return deck;
    }

    public int getNumberInVol() {
        return numberInVol;
    }

    public String getURL() {
        return site_url;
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

    public String getVolume() {
        return volume;
    }

    public void setTeamCredits(List<String> teamCredits) {
        this.teamCredits = teamCredits;
    }

    public void setCharacterCredits(List<String> characterCredits) {
        this.characterCredits = characterCredits;
    }

    public void setStoryArcCredits(List<String> storyArcCredits) {
        this.storyArcCredits = storyArcCredits;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setDeck(String deck) {
        this.deck = deck;
    }

    public void setNumberInVol(int numberInVol) {
        this.numberInVol = numberInVol;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + ", Title: " + title
                + ", Image: " + imageUrl
                + ", Description: " + description
                + ", Date: " + date
                + ", Deck: " + deck
                + ", Number in Volume: " + numberInVol
                + ", Volume: " + (volume != null ? volume : "Unknown Volume");
    }

    public JPanel createThumbnail() {
        return createThumbnail(null);
    }

    // Method to create the comic display thumbnail
    public JPanel createThumbnail(MainController controller) {
        RoundedPanel thumbnail = new RoundedPanel(40, Color.DARK_GRAY);
        thumbnail.setLayout(new BorderLayout());
        thumbnail.setPreferredSize(new Dimension(150, 250));
        thumbnail.setBackground(new Color(45, 45, 45));

        JLabel titleLabel = new JLabel(this.title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        thumbnail.add(titleLabel, BorderLayout.NORTH);

        try {
            if (this.imageUrl != null && !this.imageUrl.isEmpty()) {
                ImageIcon imageIcon = new ImageIcon(new URI(this.imageUrl).toURL());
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

        if (controller != null) {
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
        }

        return thumbnail;
    }

    public JPanel createThumbnailCollection(MainController controller, String collectionName) {
        RoundedPanel thumbnail = new RoundedPanel(40, Color.DARK_GRAY);
        thumbnail.setLayout(new BorderLayout());
        thumbnail.setPreferredSize(new Dimension(150, 250));
        thumbnail.setBackground(new Color(45, 45, 45));

        // Ajouter le titre
        JLabel titleLabel = new JLabel(this.title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        thumbnail.add(titleLabel, BorderLayout.NORTH);

        // Ajouter l'image
        try {
            if (this.imageUrl != null && !this.imageUrl.isEmpty()) {
                ImageIcon imageIcon = new ImageIcon(new URI(this.imageUrl).toURL());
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

        // Ajouter le bouton "Delete"
        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(200, 50, 50));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        deleteButton.addActionListener(e -> {
            try {
                UserController currentUser = UserController.getInstance();
                currentUser.deleteComic(this.id, collectionName);
            } catch (Exception e1) {
                System.err.println("Error deleting comic: " + e1.getMessage());
            }

        });

        thumbnail.add(deleteButton, BorderLayout.SOUTH);

        // Ajouter les interactions via MouseListener
        if (controller != null) {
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

                }
            });
        }

        return thumbnail;
    }

}
