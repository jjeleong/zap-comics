package View;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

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
    
    
    private JComboBox<String> searchTypeComboBox; // Déclaration du JComboBox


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
        homeButton = createNavButton("Accueil");
        JButton newButton = createNavButton("Nouveautés");
        collectionButton = createNavButton("Ma collection");
        
        tabPanel.add(homeButton);
        tabPanel.add(newButton);
        tabPanel.add(collectionButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(18, 18, 18));  // Noir profond
        String[] searchOptions = {"Character", "Title"};
        searchTypeComboBox = new JComboBox<>(searchOptions);
        searchField = new JTextField(20);
        searchButton = new JButton("Search");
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

        // Panel pour l'image et le contenu superposé
        JPanel overlayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Charger et dessiner l'image de fond
                ImageIcon banner = new ImageIcon("src/resources/marvel-banner.jpg");
                g.drawImage(banner.getImage(), 0, 0, getWidth(), getHeight(), this);
                
                // Ajouter un overlay gradient
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, getHeight() - 200, new Color(0, 0, 0, 0),
                    0, getHeight(), new Color(18, 18, 18)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, getHeight() - 200, getWidth(), 200);
            }
        };
        overlayPanel.setLayout(new BoxLayout(overlayPanel, BoxLayout.Y_AXIS));

        // Badge "IMMORTAL THOR"
        JLabel badge = new JLabel("IMMORTAL THOR");
        badge.setFont(new Font("Arial", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        badge.setOpaque(true);
        badge.setBackground(new Color(50, 50, 50, 180));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Titre principal
        JLabel title = new JLabel("THE ROXXON AGE OF MARVEL COMICS BEGINS");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Bouton "READ NOW"
        JButton readNowButton = new JButton("READ NOW");
        readNowButton.setFont(new Font("Arial", Font.BOLD, 14));
        readNowButton.setForeground(Color.WHITE);
        readNowButton.setBackground(new Color(229, 9, 20));
        readNowButton.setBorderPainted(false);
        readNowButton.setFocusPainted(false);
        readNowButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        readNowButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Panel pour organiser le contenu avec des marges
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(300, 50, 50, 50));
        
        contentPanel.add(badge);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(title);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(readNowButton);

        overlayPanel.add(contentPanel);
        bannerSection.add(overlayPanel, BorderLayout.CENTER);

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

    public void updateSearchResults(String results) {
        // Supprimer les anciens résultats
        searchResultsPage.removeAll(); 

        // Divise la recherche en lignes distinctes
        String[] resultLines = results.split("\n");

        // Create a panel to hold the results
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        // Add each result line with a button
        for (String line : resultLines) {
            JPanel resultLinePanel = new JPanel(new BorderLayout());
            JLabel resultLabel = new JLabel(line);
            JButton actionButton = new JButton("Action");

            // Add action listener to the button
            actionButton.addActionListener(e -> {
                // Show a message dialog with the line text
                JOptionPane.showMessageDialog(this, "Button clicked for: " + line);
            });

            resultLinePanel.add(resultLabel, BorderLayout.CENTER);
            resultLinePanel.add(actionButton, BorderLayout.EAST);
            resultsPanel.add(resultLinePanel);
        }

        // Ajouter une barre de défilement
        searchResultsPage.add(new JScrollPane(resultsPanel), BorderLayout.CENTER);

        // Rafraîchir l'affichage
        searchResultsPage.revalidate();
        searchResultsPage.repaint();
    }


    // Méthode pour changer de page (vue)
    public void showPage(String pageName) {
        cardLayout.show(cardPanel, pageName);
    }
}
