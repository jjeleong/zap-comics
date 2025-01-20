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
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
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

import Controller.BDD.ComicDAO;
import static Controller.BDD.ComicDAO.saveComicFromIssue;
import Controller.BDD.RatingDAO;
import Controller.BDD.UserComicTagsDAO;
import Controller.MainController;
import Controller.UserController;
import Model.BDD.Collection;
import Model.Issue;

public class IssueDialog {

    private Point initialClick;
    private final RatingDAO ratingManager;
    private int userId;
    private final MainController controller;
    private String selectedCollection = "My Collection";  // Variable pour stocker la collection sélectionnée
    private UserComicTagsDAO userComicTagsDAO;

    public IssueDialog(MainController controller, int userId) {
        this.ratingManager = new RatingDAO();
        this.controller = controller;
        this.userId = userId;
        Connection conn = UserController.getInstance().getConnection();
        // Vérifiez que la connexion est valide
        if (conn != null) {
            // Initialisez UserComicTagsDAO avec la connexion
            this.userComicTagsDAO = new UserComicTagsDAO(conn);
        } else {
            System.out.println("Erreur: la connexion à la base de données est nulle.");
        }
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
                URL imageUrl = new URI(issue.getImageUrl()).toURL();
                ImageIcon icon = new ImageIcon(imageUrl);
                Image scaledImage = icon.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setText("Image not available");
                imageLabel.setForeground(Color.WHITE);
            }
        } catch (URISyntaxException e) {
            imageLabel.setText("Invalid image URL");
            imageLabel.setForeground(Color.WHITE);
            System.err.println("Invalid image URL: " + e.getMessage());
        } catch (IOException e) {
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

        JPanel tagsContainer = new JPanel();
        tagsContainer.setLayout(new BorderLayout());
        tagsContainer.setBackground(Color.BLACK);

        JLabel tagsHeader = new JLabel("Tags:");
        tagsHeader.setForeground(Color.WHITE);
        tagsHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tagsHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        tagsContainer.add(tagsHeader, BorderLayout.NORTH);

        JPanel tagsPanel = new JPanel();
        tagsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        tagsPanel.setBackground(Color.BLACK);

        //-----------------------------------------------------------------------------------------------------
        //Temporary tags 
        Connection conn = UserController.getInstance().getConnection();
        userComicTagsDAO = new UserComicTagsDAO(conn);
        userId = UserController.getInstance().getUserId();
        List<String> tags = new ArrayList<>();
        int comicId = Integer.parseInt(issue.getId());
        // Liste des tags par défaut
        List<String> defaultTags = Arrays.asList();
        // c'est les tags "qu'on voit"

        try {
            // Save comic first to ensure comic is in the database
            saveComicFromIssue(conn, issue);
            userComicTagsDAO.addDefaultTagsForComic(userId, comicId, defaultTags);
            tags = userComicTagsDAO.getTagsFromDatabase(userId, Integer.parseInt(issue.getId()));
            System.out.println("Tags liés au comic : " + tags);
        } catch (NumberFormatException | SQLException e1) {
            System.err.println("Error: " + e1.getMessage());
        }

        for (String tag : tags) {
            JPanel tagBox = createTagLabel(tag);
            tagsPanel.add(tagBox);
        }
        //-----------------------------------------------------------------------------------------------------
        tagsContainer.add(tagsPanel, BorderLayout.CENTER);

        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(createTagsSection(userId, Integer.parseInt(issue.getId())), gbc);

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
            int currentUserId = userId;

            try {
                ComicDAO.saveComicFromIssue(conn, issue);
            } catch (SQLException e1) {
                System.err.println("Erreur lors de la sauvegarde du comic dans la base de données : " + e1.getMessage());
            }

            if (ratingManager.hasUserRated(currentUserId, comicId)) {
                ratingManager.updateRating(currentUserId, comicId, rating);
            } else {
                ratingManager.addRating(currentUserId, comicId, rating);
            }

            // double avgRating = ratingManager.getAverageRating(comicId);

        });

        ratingPanel.add(ratingLabel);
        ratingPanel.add(starRating);
        gbc.gridy++;
        mainPanel.add(ratingPanel, gbc);

        // Ajout du JComboBox pour sélectionner une collection
        // Liste temporaire pour stocker les noms des collections
        List<String> collectionNames = new ArrayList<>();

        List<Integer> userCollectionIds = UserController.getCollectionIdsForUser(UserController.getInstance().getConnection(), userId);

        if (userCollectionIds.isEmpty()) {
            // Add the default collection name
            collectionNames.add("My Collection");
        } else {
            // Get the collection names
            for (Integer collectionId : userCollectionIds) {
                String collectionName = Collection.getCollectionNameById(UserController.getInstance().getConnection(), collectionId);
                if (collectionName != null) {
                    collectionNames.add(collectionName);
                }
            }
        }

        // Convert the list to an array
        String[] collections = collectionNames.toArray(String[]::new);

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
                int currentUserId = UserController.getInstance().getUserId();

                // Check if a collection is selected
                if (selectedCollection.isEmpty()) {
                    JOptionPane.showMessageDialog(null,
                            "Please choose a collection.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                ComicDAO.saveComicFromIssue(UserController.getInstance().getConnection(), issue);

                // Utiliser la collection sélectionnée
                int collectionId = Collection.getCollectionId(selectedCollection, currentUserId);

                Collection.addComicToCollection(currentUserId, collectionId, comicId);

                JOptionPane.showMessageDialog(null,
                        "Comic ajouté à la collection " + selectedCollection + " avec succès.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                        "Erreur lors de l'ajout du comic à la collection : " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                );
                System.err.println("Erreur lors de l'ajout du comic à la collection : " + ex.getMessage());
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
            this.controller.handleNextIssue(issue.getId());
        });
        gbc.gridy++;
        if (controller != null) {
            mainPanel.add(nextIssueButton, gbc);
        }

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

    private JPanel createTagLabel(String text) {
        JPanel tagPanel = new JPanel();
        tagPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
        tagPanel.setBackground(new Color(45, 45, 45));
        tagPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 70), 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));

        JLabel tagLabel = new JLabel(text);
        tagLabel.setForeground(Color.WHITE);
        tagLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        tagPanel.add(tagLabel);
        return tagPanel;
    }

    //Section to diaplay and add tags 
    private JPanel createTagsSection(int userId, int comicId) {
        JPanel tagsContainer = new JPanel();
        tagsContainer.setLayout(new BorderLayout());
        tagsContainer.setBackground(Color.BLACK);

        JLabel tagsHeader = new JLabel("Tags:");
        tagsHeader.setForeground(Color.WHITE);
        tagsHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tagsHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        tagsContainer.add(tagsHeader, BorderLayout.NORTH);

        JPanel tagsPanel = new JPanel();
        tagsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        tagsPanel.setBackground(Color.BLACK);

        //Temporary tags, delete when connected to BDD
        List<String> existingTags = new ArrayList<>();
        List<String> currentTags = new ArrayList<>();
        try {
            // Refresh the connection
            UserController.getInstance().getConnection();

            // Récupérer tous les tags de l'utilisateur
            existingTags = userComicTagsDAO.getAllTagsForUser(userId);

            // Récupérer les tags spécifiques au comic
            currentTags = userComicTagsDAO.getTagsFromDatabase(userId, comicId);

        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des tags depuis la base de données : " + e.getMessage());
        }

        // Bouton pour ajouter un nouveau tag
        JButton addTagButton = createAddTagButton(tagsPanel, currentTags, existingTags, comicId);

        // Mettre à jour le panneau des tags avec les tags récupérés
        updateTagsPanel(tagsPanel, currentTags, addTagButton, comicId);//*****************************************************************************************************************

        tagsContainer.add(tagsPanel, BorderLayout.CENTER);
        return tagsContainer;
    }

    // Update the tags panel 
    private void updateTagsPanel(JPanel tagsPanel, List<String> currentTags, JButton addButton, int comicId) {
        tagsPanel.removeAll();

        // Add all current tags
        for (String tag : currentTags) {
            JPanel tagBox = createTagLabel(tag,comicId, e -> { //*****************************************************************************************************************
                currentTags.remove(tag);
                updateTagsPanel(tagsPanel, currentTags, addButton, comicId);
            });
            tagsPanel.add(tagBox);
        }

        // Add the + button to add new tags
        tagsPanel.add(addButton);

        tagsPanel.revalidate();
        tagsPanel.repaint();
    }

    // Button to add the tags 
    private JButton createAddTagButton(JPanel tagsPanel, List<String> currentTags, List<String> existingTags, int comicId) {
        JButton addButton = new JButton("+");
        addButton.setPreferredSize(new Dimension(30, 30));
        addButton.setBackground(new Color(45, 45, 45));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorder(new LineBorder(new Color(70, 70, 70), 1, true));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        addButton.addActionListener(e -> showTagSelectionPopup(addButton, tagsPanel, currentTags, existingTags, addButton, comicId));

        return addButton;
    }

    // Affiche une popup pour sélectionner des tags
    private void showTagSelectionPopup(JButton addButton, JPanel tagsPanel, List<String> currentTags,
            List<String> existingTags, JButton addTagButton, int comicId) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(Color.DARK_GRAY);

        JTextField searchField = new JTextField(15);
        searchField.setBackground(Color.DARK_GRAY);
        searchField.setForeground(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 70), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBackground(Color.DARK_GRAY);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton createButton = new JButton("Create New Tag");
        createButton.setBackground(new Color(70, 130, 180));
        createButton.setForeground(Color.WHITE);
        createButton.setFocusPainted(false);
        createButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        createButton.setVisible(false);
        searchPanel.add(createButton, BorderLayout.SOUTH);

        popup.add(searchPanel);
        popup.addSeparator();

        for (String tag : existingTags) {
            JMenuItem item = new JMenuItem(tag);
            item.setBackground(Color.DARK_GRAY);
            item.setForeground(Color.WHITE);

            item.addActionListener((var e) -> {
                if (!currentTags.contains(tag)) {
                    currentTags.add(tag);
                    updateTagsPanel(tagsPanel, currentTags, addTagButton,comicId);
                    // Ajouter le tag à la base de données
                    try {
                        userComicTagsDAO.addTag(userId, comicId, tag); // Ajout à la base de données
                    } catch (SQLException ex) {
                    }

                }
                popup.setVisible(false);
            });

            popup.add(item);
        }

        searchField.addActionListener(e -> updatePopupMenu(popup, searchField, createButton,
                existingTags, currentTags, tagsPanel, addTagButton,comicId));

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            public void update() {
                updatePopupMenu(popup, searchField, createButton,
                        existingTags, currentTags, tagsPanel, addTagButton,comicId);
            }
        });

        createButton.addActionListener(e -> {
            String newTag = searchField.getText().trim();
            if (!newTag.isEmpty() && !existingTags.contains(newTag)) {
                existingTags.add(newTag);
                currentTags.add(newTag);
                updateTagsPanel(tagsPanel, currentTags, addTagButton, comicId);
                try {
                    userComicTagsDAO.addTag(userId, comicId, newTag); // Ajout à la base de données
                } catch (SQLException ex) {
                }

                popup.setVisible(false);
            }
        });

        popup.show(addButton, 0, addButton.getHeight());
        searchField.requestFocusInWindow();
    }

    //Update the pop up menu of the tags 
    private void updatePopupMenu(JPopupMenu popup, JTextField searchField, JButton createButton,
            List<String> existingTags, List<String> currentTags,
            JPanel tagsPanel, JButton addTagButton,int comicId) {
        String searchText = searchField.getText().toLowerCase().trim();

        // Remove all items except the search panel
        while (popup.getComponentCount() > 2) {
            popup.remove(popup.getComponentCount() - 1);
        }

        boolean foundMatch = false;
        for (String tag : existingTags) {
            if (tag.toLowerCase().contains(searchText)) {
                foundMatch = true;
                JMenuItem item = new JMenuItem(tag);
                item.setBackground(Color.DARK_GRAY);
                item.setForeground(Color.WHITE);

                item.addActionListener(e -> {
                    if (!currentTags.contains(tag)) {
                        currentTags.add(tag);
                        updateTagsPanel(tagsPanel, currentTags, addTagButton,comicId);
                    }
                    popup.setVisible(false);
                });

                popup.add(item);
            }
        }

        createButton.setVisible(!searchText.isEmpty() && !foundMatch);
        popup.revalidate();
        popup.repaint();
    }

    // Crée un label pour un tag
    private JPanel createTagLabel(String text,int comicId, ActionListener removeAction) {
        int userId = UserController.getInstance().getUserId();
        Connection conn = UserController.getInstance().getConnection();
        JPanel tagPanel = new JPanel();
        tagPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
        tagPanel.setBackground(new Color(45, 45, 45));
        tagPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 70), 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        tagPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel tagLabel = new JLabel(text);
        tagLabel.setForeground(Color.WHITE);
        tagLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Add remove (×) button
        JLabel removeLabel = new JLabel(" ×");
        removeLabel.setForeground(Color.WHITE);
        removeLabel.setFont(new Font("Arial", Font.BOLD, 12));

        tagPanel.add(tagLabel);
        tagPanel.add(removeLabel);

        tagPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Afficher le texte du tag dans la console pour déboguer
                System.out.println("Tag clicked: " + text);

                if (removeAction != null) {
                    removeAction.actionPerformed(new ActionEvent(tagPanel, ActionEvent.ACTION_PERFORMED, "remove"));
                    try {
                        // Appel à la méthode pour récupérer les issues associées au tag
                        ComicDAO.getIssuesByTagAndUser(conn, text, userId);
                        UserComicTagsDAO userComicTagsDAO2 = new UserComicTagsDAO(null);
						userComicTagsDAO2.removeTag(userId, comicId, text);
                    } catch (SQLException e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });

        return tagPanel;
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
