package View;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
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

/**
 * MainView class
 * 
 * Cette classe représente la vue principale de l'application ZapComics.
 * Elle contient les composants de l'en-tête, du pied de page et de la zone
 * centrale.
 */
public final class MainView extends JFrame {
    // Composants de l'en-tête (Header)
    private JPanel headerPanel;
    private Button1 homeButton;
    private Button1 collectionButton;
    private JTextField searchField;
    private Button1 searchButton;
    private JLabel logoLabel;
    private Button1 newButton;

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
    private JPanel loginPage;

    // Boutons et autres composants
    private JComboBox<String> searchTypeComboBox;
    private JPanel issueDetailsPage;
    private JButton readNowButton;

    /**
     * Constructeur de la classe MainView
     * 
     * Ce constructeur initialise la fenêtre principale de l'application et les
     * composants de l'en-tête, du pied de page et de la zone centrale.
     */
    public MainView() {
        // Initialisation de la fenêtre principale
        setTitle("ZapComics");
        setSize(1200, 800); // Taille augmentée pour mieux afficher le contenu
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Initialisation du layout principal
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        loginPage = new LoginView();

        // Initialiser les pages
        setupHeader();
        setupPages();
        setupFooter();

        // Ajouter les zones à la fenêtre principale
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(cardPanel, BorderLayout.CENTER);
        getContentPane().add(footerPanel, BorderLayout.SOUTH);

        // Afficher la page de connexion par défaut
        showPage("LoginPage");

        // Afficher la fenêtre
        setVisible(true);
    }

    /////----- Création de composants graphiques -----/////   

    private JButton createCTAButton(String text) {
        JButton Button = new JButton(text);
        Button.setFont(new Font("Arial", Font.BOLD, 14));
        Button.setForeground(Color.WHITE);
        Button.setBackground(new Color(229, 9, 20));
        Button.setBorderPainted(false);
        Button.setFocusPainted(true);
        Button.setAlignmentX(Component.LEFT_ALIGNMENT);
        Button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        return Button;
    }

    private JComboBox<String> createComboBox(String[] searchOptions) {
        searchTypeComboBox = new JComboBox<>(searchOptions);

        // Set basic properties
        searchTypeComboBox.setBackground(new Color(229, 9, 20));
        searchTypeComboBox.setForeground(Color.BLACK);
        searchTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        ;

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

    /////----- Configuration de l'en-tête (Header) -----/////
    private void setupHeader() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 18, 18));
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
        tabPanel.setBackground(new Color(18, 18, 18)); // Noir profond

        // Création des boutons de navigation
        homeButton = new Button1("Home");
        newButton = new Button1("News");
        collectionButton = new Button1("My Collection");

        tabPanel.add(homeButton);
        tabPanel.add(newButton);
        tabPanel.add(collectionButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(18, 18, 18)); // Noir profond
        String[] searchOptions = { "Character", "Title" };
        searchTypeComboBox = createComboBox(searchOptions);
        searchField = new JTextField(20);
        searchButton = new Button1("Search");
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(tabPanel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.EAST);
    }

    /////----- Configuration des pages -----///// 
    private void setupPages() {
        ///--- Page d'accueil (HomePage) ---///
        JPanel homePageContent = new JPanel();
        homePageContent.setLayout(new BoxLayout(homePageContent, BoxLayout.Y_AXIS));
        homePageContent.setBackground(new Color(18, 18, 18));

        // Création des sections
        JPanel marvelBanner = createMarvelBannerSection();
        JPanel collectionSection = createCollectionSection();
        JPanel recommendedSection = createRecommendedSection();
        JPanel lastComicsSection = createLastComicsSection();

        // Ajout des sections avec espacement
        homePageContent.add(marvelBanner);
        homePageContent.add(Box.createVerticalStrut(40));
        homePageContent.add(collectionSection);
        homePageContent.add(Box.createVerticalStrut(40));
        homePageContent.add(recommendedSection);
        homePageContent.add(Box.createVerticalStrut(40));
        homePageContent.add(lastComicsSection);

        // Encapsulation dans un JScrollPane
        JScrollPane homePageScrollPane = new JScrollPane(homePageContent);
        homePageScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        homePageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        homePageScrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        homePageScrollPane.setBorder(BorderFactory.createEmptyBorder());
        homePageScrollPane.getVerticalScrollBar().setUI(new CustomScrollBar());
        homePageScrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());

        // Ajout de la page d'accueil avec le JScrollPane
        cardPanel.add(homePageScrollPane, "HomePage");

        ///--- Page de collection ---///
        collectionPage = new JPanel();
        collectionPage.setBackground(new Color(18, 18, 18));
        collectionPage.add(new JLabel("Welcome to My Collection Page!"), BorderLayout.CENTER);

        ///--- Page des résultats de recherche (SearchResultsPage) ---///
        searchResultsPage = new JPanel(new BorderLayout());
        searchResultsPage.add(new JLabel("Search Results"), BorderLayout.NORTH);

        // Ajouter les autres pages au panel avec CardLayout
        cardPanel.add(collectionPage, "MyCollectionPage");
        cardPanel.add(searchResultsPage, "SearchResultsPage");
        cardPanel.add(loginPage, "LoginPage");
    }


    ///--- Configuration des sections de la page d'accueil ---///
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
        String[] covers = { "ben-reilly.jpg", "ewoks.jpg", "conquest.jpg", "deadpool.jpg", "wolverine.jpg",
                "spider-man.jpg" };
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
  ///--- Création de la section des derniers comics ---///
    private JPanel createLastComicsSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setName("LastComicsSection"); 

        JLabel titleLabel = new JLabel("Last 10 Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("LastComicsGrid"); 

        section.add(grid);
        return section;
    }

    public void updateLastComicsSection(List<Issue> lastComics) {       
        Component component = cardPanel.getComponent(0);

        JPanel homePage;
        if (component instanceof JScrollPane) {            
            JScrollPane scrollPane = (JScrollPane) component;
            Component view = scrollPane.getViewport().getView();
            if (view instanceof JPanel) {
                homePage = (JPanel) view;
            } else {
                throw new IllegalStateException("Le contenu du JScrollPane n'est pas un JPanel.");
            }
        } else {
            throw new IllegalStateException("Le premier composant de cardPanel n'est pas un JScrollPane.");
        }
       
        JPanel lastComicsSection = null;
        for (Component comp : homePage.getComponents()) {
            if (comp instanceof JPanel && "LastComicsSection".equals(((JPanel) comp).getName())) {
                lastComicsSection = (JPanel) comp;
                break;
            }
        }

        if (lastComicsSection != null) {        
            JPanel grid = null;
            for (Component comp : lastComicsSection.getComponents()) {
                if (comp instanceof JPanel && "LastComicsGrid".equals(((JPanel) comp).getName())) {
                    grid = (JPanel) comp;
                    break;
                }
            }

            if (grid != null) {                
                grid.removeAll();
                for (Issue comic : lastComics) {
                    JPanel coverPanel = createCoverPanel(comic.getImageUrl());
                    grid.add(coverPanel);
                }              
                grid.revalidate();
                grid.repaint();
            }
        }
    }



    /////----- Configuration du pied de page (Footer) -----/////
    private void setupFooter() {
        footerPanel = new JPanel();
        footerPanel.setBackground(new Color(18, 18, 18));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        footerLabel = new JLabel("@zapcomics");
        footerLabel.setForeground(Color.WHITE);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        footerPanel.add(footerLabel);
    }

    public void updateSearchResults(String results, List<Issue> issueList, MainController controller) {
        // Supprimer les anciens résultats
        searchResultsPage.removeAll();      
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new GridLayout(0, 3, 20, 20)); // 3 colonnes 
        resultsPanel.setBackground(new Color(18, 18, 18));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); 

       
        for (Issue issue : issueList) {
            JPanel resultPanel = new JPanel();
            resultPanel.setBackground(new Color(45, 45, 45));
            resultPanel.setLayout(new BorderLayout());
            resultPanel.setPreferredSize(new Dimension(200, 150)); 
            resultPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2)); 

          
            JLabel titleLabel = new JLabel(issue.getTitle(), SwingConstants.CENTER);
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
            resultPanel.add(titleLabel, BorderLayout.CENTER);

            
            resultPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    controller.handleIssueDetails(issue.getId());
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    resultPanel.setBackground(new Color(60, 60, 60)); 
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    resultPanel.setBackground(new Color(45, 45, 45)); 
                }
            });

            resultsPanel.add(resultPanel); 
        }

       
        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        
        scrollPane.getVerticalScrollBar().setUI(new CustomScrollBar());
        scrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());

        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        
        searchResultsPage.setLayout(new BorderLayout());
        searchResultsPage.add(scrollPane, BorderLayout.CENTER);
        
        searchResultsPage.revalidate();
        searchResultsPage.repaint();
    }


    ///--- Méthode gérant l'affichage des informations détaillées d'un comics ---///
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

    ///--- Méthode pour afficher une page spécifique dans le CardLayout ---///
    public void showPage(String pageName) {
        if ("LoginPage".equals(pageName)) {
            getContentPane().remove(headerPanel);
        } else {
            getContentPane().add(headerPanel, BorderLayout.NORTH);
        }
        cardLayout.show(cardPanel, pageName);
        revalidate();
        repaint();
    }

    ///--- Getter ---///
    public Button1 getHomeButton() {
        return homeButton;
    }

    public Button1 getCollectionButton() {
        return collectionButton;
    }

    public Button1 getSearchButton() {
        return searchButton;
    }

    public String getSearchText() {
        return searchField.getText();
    }

    public JButton getReadNowButton() {
        return readNowButton;
    }

    public LoginView getLoginView() {
        return (LoginView) loginPage;
    }

    public JComboBox<String> getSearchTypeComboBox() {
        return searchTypeComboBox;
    }
}
