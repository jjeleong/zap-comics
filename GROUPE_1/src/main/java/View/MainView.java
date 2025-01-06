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
    private JPanel collectionPage;
    private JPanel searchResultsPage;
    private JPanel loginPage;
    
    // MainPanel
    private JPanel mainPanel;

    // Boutons et autres composants
    private JComboBox<String> searchTypeComboBox;
    private JPanel issueDetailsPage;
    private JButton readNowButton;
    
    // Sections
    private LastComicsSection lastComicsSection;
    private MarvelBannerSection marvelBannerSection;
    private CollectionSection collectionSection;
    private RecommendedSection recommendedSection;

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

        // Initialiser les sections
        lastComicsSection = new LastComicsSection();
        marvelBannerSection = new MarvelBannerSection();
        collectionSection = new CollectionSection();
        recommendedSection = new RecommendedSection();
        
        // Initialiser les pages
        setupHeader();
        setupPages();
        setupFooter();
        
        // Initialiser mainPanel avant de l'utiliser
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS)); // BoxLayout pour alignement vertical
        mainPanel.setBackground(new Color(18, 18, 18));

        // Ajouter les sections au mainPanel avec un espacement uniforme
        JPanel marvelBanner = marvelBannerSection.createMarvelBannerSection();
        JPanel collectionSectionPanel = collectionSection.createCollectionSection();
        JPanel recommendedSectionPanel = recommendedSection.createRecommendedSection();
        JPanel lastComicsSectionPanel = lastComicsSection.createLastComicsSection();

        mainPanel.add(marvelBanner);
        mainPanel.add(Box.createVerticalStrut(40)); // Espacement fixe entre les sections
        mainPanel.add(collectionSectionPanel);
        mainPanel.add(Box.createVerticalStrut(40)); // Espacement fixe entre les sections
        mainPanel.add(recommendedSectionPanel);
        mainPanel.add(Box.createVerticalStrut(40)); // Espacement fixe entre les sections
        mainPanel.add(lastComicsSectionPanel);

        // Encapsuler dans un JScrollPane
        JScrollPane homePageScrollPane = new JScrollPane(mainPanel);
        homePageScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        homePageScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        homePageScrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        homePageScrollPane.setBorder(BorderFactory.createEmptyBorder());
        homePageScrollPane.getVerticalScrollBar().setUI(new CustomScrollBar());
        homePageScrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());

        // Ajouter la page d'accueil avec le JScrollPane
        cardPanel.add(homePageScrollPane, "HomePage");

        // Ajouter les autres pages
        cardPanel.add(collectionPage, "MyCollectionPage");
        cardPanel.add(searchResultsPage, "SearchResultsPage");
        cardPanel.add(loginPage, "LoginPage");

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


    /////----- Configuration de l'en-tête (Header) -----/////
    private void setupHeader() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 18, 18));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Charger image
        ImageIcon logoIcon = new ImageIcon("src/resources/LOGO.png");
        Image img = logoIcon.getImage();

        // Récupérer les dimensions originales
        int originalWidth = logoIcon.getIconWidth();
        int originalHeight = logoIcon.getIconHeight();        
        int targetHeight = 50; 
        int targetWidth = (int) ((double) targetHeight / originalHeight * originalWidth);        
        Image resizedImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);

        logoLabel = new JLabel(new ImageIcon(resizedImage));
        logoLabel.setPreferredSize(new Dimension(targetWidth, targetHeight));

        // Onglets et panneau de recherche
        JPanel tabPanel = new JPanel();
        tabPanel.setBackground(new Color(18, 18, 18)); 

        // Création des boutons de navigation
        homeButton = new Button1("Home");
        newButton = new Button1("News");
        collectionButton = new Button1("My Collection");

        tabPanel.add(homeButton);
        tabPanel.add(newButton);
        tabPanel.add(collectionButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(18, 18, 18)); 
        String[] searchOptions = { "Character", "Title" };
        searchTypeComboBox = new SearchComboBox(searchOptions);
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
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(18, 18, 18));

        // Création des sections
        JPanel marvelBanner = marvelBannerSection.createMarvelBannerSection();
        JPanel collectionSectionPanel = collectionSection.createCollectionSection();
        JPanel recommendedSectionPanel = recommendedSection.createRecommendedSection();
        JPanel lastComicsSectionPanel = lastComicsSection.createLastComicsSection();

        // Ajout des sections avec espacement
        mainPanel.add(marvelBanner);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(collectionSectionPanel);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(recommendedSectionPanel);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(lastComicsSectionPanel);

        // Encapsulation dans un JScrollPane
        JScrollPane homePageScrollPane = new JScrollPane(mainPanel);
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
    
    // Getters pour accéder aux boutons et aux sections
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

    public LastComicsSection getLastComicsSection() {
        return lastComicsSection; 
    }

    public MarvelBannerSection getMarvelBannerSection() {
        return marvelBannerSection;
    }

    public CollectionSection getCollectionSection() {
        return collectionSection;
    }

    public RecommendedSection getRecommendedSection() {
        return recommendedSection;
    }

    public JPanel getMainPanel() {
        return this.mainPanel; 
    }    
}
