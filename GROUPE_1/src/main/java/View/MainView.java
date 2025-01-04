package View;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URL;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;

import Controller.MainController;
import Model.Issue;

/*Classe permettant d'afficher les différents éléments de la page d'accueil 
 * ainsi que la page de collection 
 */

public class MainView extends JFrame {
    // Composants de l'en-tête (Header)
    private JPanel headerPanel;
    private JButton homeButton;
    private JButton collectionButton;
    private JTextField searchField;
    private JButton searchButton;
    private JLabel logoLabel;  

    // Composants du pied de page (Footer)
    private JPanel footerPanel;
    private JLabel footerLabel;

    // Zone centrale et gestion des pages
    private JPanel cardPanel;
    private CardLayout cardLayout;

    // Pages
    private JPanel homePage;
    private JPanel collectionPage;
    private JPanel searchResultsPage;
    private JComboBox<String> searchTypeComboBox; 
    private JPanel issueDetailsPage;
    
    
    private JButton readNowButton;



    public MainView() {
        // Initialisation de la fenêtre principale
        setTitle("ZapComics");
        setSize(1200, 800);  // Taille augmentée pour mieux afficher le contenu
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Initialisation du layout principal
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Initialiser les pages
        setupHeader();
        setupPages();
        setupFooter();

        // Ajouter les zones à la fenêtre principale
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(cardPanel, BorderLayout.CENTER);
        getContentPane().add(footerPanel, BorderLayout.SOUTH);

        // Afficher la fenêtre
        setVisible(true);
    }
    
    
    private void setupHeader() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 18, 18));  // Noir profond
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Charger et redimensionner l'image tout en conservant ses proportions
        ImageIcon logoIcon = new ImageIcon("src/resources/LOGO.png");
        Image img = logoIcon.getImage();
        
        // Récupérer les dimensions originales
        int originalWidth = logoIcon.getIconWidth();
        int originalHeight = logoIcon.getIconHeight();

        // Dimensions images
        int targetHeight = 50; // Hauteur cible
        int targetWidth = (int) ((double) targetHeight / originalHeight * originalWidth); 

        // Redimensionner l'image
        Image resizedImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);

        logoLabel = new JLabel(new ImageIcon(resizedImage));
        logoLabel.setPreferredSize(new Dimension(targetWidth, targetHeight)); 

        // Onglets et panneau de recherche
        JPanel tabPanel = new JPanel();
        tabPanel.setBackground(new Color(18, 18, 18));  // Noir profond

        // Création des boutons de navigation
        homeButton = createNavButton("Home");
        JButton newButton = createNavButton("News");
        collectionButton = createNavButton("My Collection");
        
        tabPanel.add(homeButton);
        tabPanel.add(newButton);
        tabPanel.add(collectionButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(18, 18, 18));  // Noir profond
        String[] searchOptions = {"Character", "Title"};
        searchTypeComboBox = createComboBox(searchOptions);
        searchField = new JTextField(20);
        searchButton = createNavButton("Search");
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(tabPanel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.EAST);
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(18, 18, 18));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        return button;
    }

    private JButton createCTAButton(String text) {
        JButton Button = new JButton(text);
        Button.setFont(new Font("Arial", Font.BOLD, 14));
        Button.setForeground(Color.WHITE);
        Button.setBackground(new Color(229, 9, 20));
        Button.setBorderPainted(false);
        Button.setFocusPainted(false);
        Button.setAlignmentX(Component.LEFT_ALIGNMENT);
        Button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        return Button;
    }

    private JComboBox createComboBox(String[] searchOptions) {
        searchTypeComboBox = new JComboBox<>(searchOptions);

        // Set basic properties
        searchTypeComboBox.setBackground(new Color(229, 9, 20));
        searchTypeComboBox.setForeground(Color.BLACK);
        searchTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 14));;

        // Custom renderer for items
        searchTypeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                setBackground(isSelected ? new Color(229, 9, 20) : new Color(18, 18, 18));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                return this;
            }
        });

        // Remove default button border
        searchTypeComboBox.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton();
                button.setBackground(new Color(18, 18, 18));
                button.setBorder(BorderFactory.createEmptyBorder());
                return button;
            }
        });

        return searchTypeComboBox;
    }
    
    public JComboBox<String> getSearchTypeComboBox() {
        return searchTypeComboBox;
    }

    // Configuration des pages
    private void setupPages() {
        ///--- Page d'accueil (HomePage) ---///
        JPanel homePage = new JPanel();
        homePage.setLayout(new BoxLayout(homePage, BoxLayout.Y_AXIS));
        homePage.setBackground(new Color(18, 18, 18));

        // Création des sections
        JPanel marvelBanner = createMarvelBannerSection();
        JPanel collectionSection = createCollectionSection();
        JPanel recommendedSection = createRecommendedSection();

        // Ajout des sections avec espacement
        homePage.add(marvelBanner);
        homePage.add(Box.createVerticalStrut(40));
        homePage.add(collectionSection);
        homePage.add(Box.createVerticalStrut(40));
        homePage.add(recommendedSection);

        // Page de collection
        collectionPage = new JPanel();
        collectionPage.setBackground(new Color(18, 18, 18));
        collectionPage.add(new JLabel("Welcome to My Collection Page!"), BorderLayout.CENTER);
        
        ///--- Page des résultats de recherche (SearchResultsPage) ---///
        searchResultsPage = new JPanel(new BorderLayout());
        searchResultsPage.add(new JLabel("Search Results"), BorderLayout.NORTH);

        // Ajouter les pages au panel avec CardLayout
        cardPanel.add(homePage, "HomePage");
        cardPanel.add(collectionPage, "MyCollectionPage");
        cardPanel.add(searchResultsPage, "SearchResultsPage");

        // Afficher la HomePage par défaut
        cardLayout.show(cardPanel, "HomePage");
    }

    private JPanel createMarvelBannerSection() {
        JPanel bannerSection = new JPanel(new BorderLayout());
        bannerSection.setBackground(new Color(18, 18, 18));
        bannerSection.setPreferredSize(new Dimension(1200, 500));
        bannerSection.setMaximumSize(new Dimension(1200, 500));

        // Load the background image
        ImageIcon bannerIcon = new ImageIcon("src/resources/marvel-banner.jpg");
        Image img = bannerIcon.getImage();

        // Get original dimensions
        int originalWidth = img.getWidth(null);
        int originalHeight = img.getHeight(null);

        double percentage = 0.8;
        int newWidth = (int) (originalWidth * percentage);
        int newHeight = (int) (originalHeight * percentage);

        // Resize the image
        Image resizedImage = img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

        // Set the resized image as the background
        JLabel backgroundLabel = new JLabel(new ImageIcon(resizedImage));
        backgroundLabel.setSize(newWidth, newHeight);
        backgroundLabel.setLayout(new BorderLayout());

        // Badge "IMMORTAL THOR"
        JLabel badge = new JLabel("IMMORTAL THOR");
        badge.setFont(new Font("Arial", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        badge.setOpaque(true);
        badge.setBackground(new Color(50, 50, 50, 180));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Title
        JLabel title = new JLabel("THE ROXXON AGE OF MARVEL COMICS BEGINS");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Assign the button to the field
        readNowButton = createCTAButton("READ NOW");

        // Panel for organizing content with margins
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(300, 50, 50, 50));

        contentPanel.add(badge);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(title);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(readNowButton);

        backgroundLabel.add(contentPanel, BorderLayout.CENTER);
        bannerSection.add(backgroundLabel, BorderLayout.CENTER);

        return bannerSection;
    }

    private JPanel createCollectionSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setMaximumSize(new Dimension(1200, 400));

        // Titre de la section
        JLabel titleLabel = new JLabel("My collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // Grid pour les couvertures de comics
        JPanel grid = new JPanel(new GridLayout(1, 6, 10, 0));
        grid.setBackground(new Color(18, 18, 18));

        // Ajout des couvertures de comics
        String[] covers = {"ben-reilly.jpg", "ewoks.jpg", "conquest.jpg", "deadpool.jpg", "wolverine.jpg", "spider-man.jpg"};
        for (String cover : covers) {
            JPanel coverPanel = createCoverPanel("src/resources/" + cover);
            grid.add(coverPanel);
        }

        section.add(grid);
        return section;
    }

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));
        
        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));
        
        panel.add(coverLabel);
        return panel;
    }

    private JPanel createRecommendedSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("Recommended for you");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        section.add(titleLabel);
        
        return section;
    }


    // Configuration du pied de page (Footer)
    private void setupFooter() {
        footerPanel = new JPanel();
        footerPanel.setBackground(new Color(18, 18, 18));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        footerLabel = new JLabel("@zapcomics");
        footerLabel.setForeground(Color.WHITE);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        footerPanel.add(footerLabel);
    }


    // Getter pour les boutons et autres composants
    public JButton getHomeButton() {
        return homeButton;
    }

    public JButton getCollectionButton() {
        return collectionButton;
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public String getSearchText() {
        return searchField.getText();
    }
    
    public JButton getReadNowButton() {
    	return readNowButton;
    }
   

    public void updateSearchResults(String results, List<Issue> issueList, MainController controller) {
        // Supprimer les anciens résultats
        searchResultsPage.removeAll(); 

        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(new Color(18, 18, 18));

        // Ajouter chaque résultat avec un bouton Action
        for (int i = 0; i < issueList.size(); i++) {
            Issue issue = issueList.get(i);

            JPanel resultLinePanel = new JPanel(new BorderLayout());
            resultLinePanel.setBackground(new Color(18, 18, 18));
            JLabel resultLabel = new JLabel(issue.getTitle());
            resultLabel.setForeground(Color.WHITE);
            JButton actionButton = createCTAButton("Action");

            // Ajouter ActionListener pour chaque bouton
            actionButton.addActionListener(e -> controller.handleIssueDetails(issue.getId()));

            resultLinePanel.add(resultLabel, BorderLayout.CENTER);
            resultLinePanel.add(actionButton, BorderLayout.EAST);
            resultsPanel.add(resultLinePanel);
        }

        // Ajouter la barre de défilement et rafraîchir l'affichage
        searchResultsPage.add(new JScrollPane(resultsPanel), BorderLayout.CENTER);
        searchResultsPage.revalidate();
        searchResultsPage.repaint();
    }
    
    
    // Méthode gérant l'affichage des informations détaillées d'un comics     

    public void showIssueDetails(Issue issue) {
        if (issueDetailsPage == null) {
            issueDetailsPage = new JPanel(new BorderLayout());
            cardPanel.add(issueDetailsPage, "IssueDetailsPage");
        }

        issueDetailsPage.removeAll();

        // Title
        JLabel titleLabel = new JLabel("<html><h2>Title: " + issue.getTitle() + "</h2></html>");

        // Description
        JTextArea descriptionArea = new JTextArea(issue.getDescription());
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setLineWrap(true);
        descriptionArea.setEditable(false);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Image Panel
        JLabel imageLabel = new JLabel();
        try {
            if (issue.getImageUrl() != null && !issue.getImageUrl().isEmpty()) {
                // Load and resize the image
                ImageIcon icon = new ImageIcon(new String(issue.getImageUrl()));
                Image scaledImage = icon.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setText("Image not available");
            }
        } catch (Exception e) {
            imageLabel.setText("Failed to load image");
        }

        // Layout Configuration
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(10, 10));
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
        contentPanel.add(imageLabel, BorderLayout.EAST);

        issueDetailsPage.add(contentPanel, BorderLayout.CENTER);
        issueDetailsPage.revalidate();
        issueDetailsPage.repaint();

        showPage("IssueDetailsPage");
    } 

    public void showIssueDetailsInDialog(Issue issue) {        
        JDialog issueDialog = new JDialog((JFrame) null, "Issue Details", true);
        issueDialog.setLocationRelativeTo(null);
      
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); 

        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

     
        JLabel titleLabel = new JLabel("<html><h2 style='text-align:center;'>Title: " + issue.getTitle() + "</h2></html>");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE); 
        gbc.gridy++;
        mainPanel.add(titleLabel, gbc);

        // Image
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
            e.printStackTrace();
        }
        gbc.gridy++;
        mainPanel.add(imageLabel, gbc);

        // Numéro de l'issue
        JLabel issueNumberLabel = new JLabel("Issue Number: " + issue.getIssueNumber());
        issueNumberLabel.setHorizontalAlignment(SwingConstants.CENTER);
        issueNumberLabel.setForeground(Color.WHITE);
        gbc.gridy++;
        mainPanel.add(issueNumberLabel, gbc);

        // Date
        JLabel dateLabel = new JLabel("Date: " + (issue.getDate() != null ? issue.getDate() : "Unknown"));
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dateLabel.setForeground(Color.WHITE); 
        gbc.gridy++;
        mainPanel.add(dateLabel, gbc);

        // Deck (Résumé)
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
        gbc.gridy++;
        mainPanel.add(descriptionScroll, gbc);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

      
        issueDialog.add(scrollPane);

        issueDialog.pack();
        Dimension preferredSize = issueDialog.getSize();
        issueDialog.setSize(preferredSize.width, Math.min(preferredSize.height, 500));
        
        issueDialog.setLocationRelativeTo(null);
        issueDialog.setVisible(true);
    }



    // Méthode pour changer de page (vue)
    public void showPage(String pageName) {
        cardLayout.show(cardPanel, pageName);
    }
    
    
}
