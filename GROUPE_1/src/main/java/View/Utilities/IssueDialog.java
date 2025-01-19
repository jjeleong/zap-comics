package View.Utilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

import Controller.BDD.Collection;
import Controller.BDD.ComicDAO;
import Controller.BDD.CurrentUser;
import Controller.BDD.Rating;
import Controller.MainController;
import Model.Issue;
import View.Utilities.TagsPanel;

// Class to display the detailed information about a comic in a window  
public class IssueDialog {

    private Point initialClick;
    private final Rating ratingManager;
    private int userId;
    private MainController controller;
    // Collection selection
    private String selectedCollection = "My Collection";
    private List<String> currentTags;
    private List<String> existingTags;

    public IssueDialog(MainController controller, int userId) {
        this.ratingManager = new Rating();
        this.controller = controller;
        this.userId = userId;
        currentTags = new ArrayList<>();
        existingTags = new ArrayList<>();
    }

    // Method to display the detailed information about a comic in a window
    public void showIssueDetailsInDialog(Issue issue) {
        JDialog issueDialog = new JDialog((JFrame) null, null, true);
        issueDialog.setUndecorated(true);
        issueDialog.setBackground(new Color(0, 0, 0, 0));

        JPanel titleBar = new JPanel();
        titleBar.setBackground(Color.DARK_GRAY);
        titleBar.setLayout(new BorderLayout());
        titleBar.setPreferredSize(new Dimension(500, 40));

        JLabel title = new JLabel("Issue Details", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        titleBar.add(title, BorderLayout.CENTER);

        JButton closeButton = new JButton("X");
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(Color.RED);
        closeButton.setFocusPainted(false);
        closeButton.setBorder(BorderFactory.createEmptyBorder());
        closeButton.setPreferredSize(new Dimension(40, 40));
        closeButton.addActionListener(e -> issueDialog.dispose());
        titleBar.add(closeButton, BorderLayout.EAST);
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
            }
        });

        titleBar.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int thisX = issueDialog.getLocation().x;
                int thisY = issueDialog.getLocation().y;

                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;

                issueDialog.setLocation(thisX + xMoved, thisY + yMoved);
            }
        });

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // Title panel
        JLabel titleLabel = new JLabel("<html><h2 style='text-align:center;'>Title: " + issue.getTitle() + "</h2></html>");

        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy++;
        mainPanel.add(titleLabel, gbc);

        // Image panel
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            if (issue.getImageUrl() != null && !issue.getImageUrl().isEmpty()) {
                URL imageUrl = new URL(issue.getImageUrl());
                ImageIcon icon = new ImageIcon(imageUrl);
                Image scaledImage = icon.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setText("Image not available");
                imageLabel.setForeground(Color.WHITE);
            }
        } catch (Exception e) {
            imageLabel.setText("Failed to load image");
            imageLabel.setForeground(Color.WHITE);
            System.err.println("Failed to load image: " + e.getMessage());
        }
        gbc.gridy++;
        mainPanel.add(imageLabel, gbc);

        // Issue number panel
        JLabel issueNumberLabel = new JLabel("Issue Number: " + issue.getNumberInVol());
        issueNumberLabel.setHorizontalAlignment(SwingConstants.CENTER);
        issueNumberLabel.setForeground(Color.WHITE);
        gbc.gridy++;
        mainPanel.add(issueNumberLabel, gbc);

        // Date panel
        JLabel dateLabel = new JLabel("Date: " + (issue.getDate() != null ? issue.getDate() : "Unknown"));
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateLabel.setForeground(Color.WHITE);
        gbc.gridy++;
        mainPanel.add(dateLabel, gbc);

        // Tags panel
        TagsPanel tagsPanel = new TagsPanel(currentTags, existingTags);
        gbc.gridy++;
        mainPanel.add(tagsPanel, gbc);

        // Summary and Description label
        JLabel deckLabel = new JLabel("<html><h3>Summary:</h3> " + (issue.getDeck() != null ? issue.getDeck() : "No summary available") + "</html>");
        deckLabel.setForeground(Color.WHITE);
        gbc.gridy++;
        mainPanel.add(deckLabel, gbc);

        JTextArea descriptionArea = new JTextArea(issue.getDescription());
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setLineWrap(true);
        descriptionArea.setEditable(false);
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setBackground(Color.DARK_GRAY);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(new Dimension(500, 150));
        descriptionScroll.getViewport().setBackground(Color.BLACK);
        descriptionScroll.setBorder(BorderFactory.createEmptyBorder());

        descriptionScroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        gbc.gridy++;
        mainPanel.add(descriptionScroll, gbc);

        // Rating panel 
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ratingPanel.setBackground(Color.BLACK);
        JLabel ratingLabel = new JLabel("Rate this comic: ");
        ratingLabel.setForeground(Color.WHITE);

        StarRatingPanel starRating = new StarRatingPanel(rating -> {
            int currentUserId = 1; //this.userId;
            int comicId = Integer.parseInt(issue.getId());

            Connection conn = CurrentUser.getInstance().getConnection();
            try {
                ComicDAO.saveComicFromIssue(conn, issue);
            } catch (SQLException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }

            Rating ratingManager = new Rating();
            if (ratingManager.hasUserRated(currentUserId, comicId)) {
                ratingManager.updateRating(currentUserId, comicId, rating);
            } else {
                ratingManager.addRating(currentUserId, comicId, rating);
            }

            double avgRating = ratingManager.getAverageRating(comicId);

        });

        ratingPanel.add(ratingLabel);
        ratingPanel.add(starRating);
        gbc.gridy++;
        mainPanel.add(ratingPanel, gbc);

        // Collection selection panel
        int userId = CurrentUser.getInstance().getUserId();
        Connection conn = CurrentUser.getInstance().getConnection();

        //Take the collection names of the user
        List<String> collectionNames = new ArrayList<>();

        List<Integer> userCollectionIds = CurrentUser.getCollectionIdsForUser(conn, userId);

        if (userCollectionIds.isEmpty()) {
            // Add the default collection name
            collectionNames.add("My Collection");
        } else {
            // Get the collection names
            for (Integer collectionId : userCollectionIds) {
                String collectionName = Collection.getCollectionNameById(conn, collectionId);
                if (collectionName != null) {
                    collectionNames.add(collectionName);
                }
            }
        }

        // Convert the list to an array
        String[] collections = collectionNames.toArray(new String[0]);

        // Create a JComboBox to display the collections
        JComboBox<String> collectionComboBox = new JComboBox<>(collections);

        // Add an action listener to the JComboBox
        collectionComboBox.addActionListener(e -> {
            // Get the selected collection
            selectedCollection = (String) collectionComboBox.getSelectedItem();
            System.out.println("Collection sélectionnée : " + selectedCollection);
        });

        // Label for the collection selection
        JLabel selectCollectionLabel = new JLabel("Select a Collection:");
        selectCollectionLabel.setForeground(Color.WHITE);
        selectCollectionLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel collectionPanel = new JPanel();
        collectionPanel.setBackground(Color.BLACK);
        collectionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        collectionPanel.add(selectCollectionLabel);
        collectionPanel.add(collectionComboBox);

        gbc.gridy++;
        mainPanel.add(collectionPanel, gbc);

        // "Add to my collection" button
        JButton addToCollectionButton = new JButton("Add to My Collection");
        addToCollectionButton.setBackground(new Color(70, 130, 180));
        addToCollectionButton.setForeground(Color.WHITE);
        addToCollectionButton.setFocusPainted(false);

        addToCollectionButton.addActionListener(e -> {
            try {
                int currentUserId = CurrentUser.getInstance().getUserId();

                // Check if a collection is selected
                if (selectedCollection.isEmpty()) {
                    JOptionPane.showMessageDialog(null,
                            "Please choose a collection.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                ComicDAO.saveComicFromIssue(conn, issue);

                int comicId = Integer.parseInt(issue.getId());

                // Get the collection id
                int collectionId = Collection.getCollectionId(selectedCollection, currentUserId);

                Collection.addComicToCollection(currentUserId, collectionId, comicId);

                JOptionPane.showMessageDialog(null,
                        "Comic ajouté à la collection " + selectedCollection + " avec succès.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Erreur lors de l'ajout du comic à la collection : " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });


        gbc.gridy++;
        mainPanel.add(addToCollectionButton, gbc);

        // Button to display the next issues 
        JButton nextIssueButton = new JButton("Next Issue");
        nextIssueButton.setBackground(Color.RED);
        nextIssueButton.setForeground(Color.WHITE);
        nextIssueButton.setFocusPainted(false);
        nextIssueButton.addActionListener(e -> {

            controller.handleNextIssue(issue.getId());
        });
        gbc.gridy++;
        mainPanel.add(nextIssueButton, gbc);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.getViewport().setBackground(Color.BLACK);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());

        issueDialog.add(titleBar, BorderLayout.NORTH);
        issueDialog.add(scrollPane, BorderLayout.CENTER);
        issueDialog.pack();

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        issueDialog.setSize(Math.min(scrollPane.getPreferredSize().width + 40, screenSize.width - 100), 600);
        issueDialog.setShape(new RoundRectangle2D.Double(0, 0, issueDialog.getWidth(), issueDialog.getHeight(), 30, 30));
        issueDialog.setLocationRelativeTo(null);
        issueDialog.setVisible(true);
    }

    private static class DarkScrollBarUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = Color.GRAY;
            this.trackColor = Color.DARK_GRAY;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createCustomButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createCustomButton();
        }

        private JButton createCustomButton() {
            JButton button = new JButton();
            button.setBackground(Color.DARK_GRAY);
            button.setBorder(BorderFactory.createEmptyBorder());
            return button;
        }
    }
}
