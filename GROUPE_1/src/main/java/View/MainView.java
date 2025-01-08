package View;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;

import Controller.MainController;
import Model.Issue;
import Model.SearchModel;
import View.Buttons.Button1;
import View.Sections.CollectionSection;
import View.Sections.LastComicsSection;
import View.Sections.MarvelBannerSection;
import View.Sections.RecommendedSection;
import View.Utilities.CustomScrollBar;
import View.Utilities.RoundedPanel;
import View.Utilities.SearchComboBox;

public final class MainView extends JFrame {
    private JPanel headerPanel, footerPanel, cardPanel, mainPanel, collectionPage, searchResultsPage, loginPage;
    private Button1 homeButton, collectionButton, newButton, searchButton;
    private JTextField searchField;
    private Button1 searchButton;
    private JLabel logoLabel;
    private Button1 newButton;
    private JButton logoutButton;


    // Composants du pied de page (Footer)
    private JPanel footerPanel;
    private JLabel footerLabel;

    // Zone centrale et gestion des pages
    private JPanel cardPanel;
    private JComboBox<String> searchTypeComboBox;     
    private JLabel logoLabel, footerLabel;
    private CardLayout cardLayout;
    private LastComicsSection lastComicsSection;
    private MarvelBannerSection marvelBannerSection;
    private CollectionSection collectionSection;
    private RecommendedSection recommendedSection;


    public MainView() {
    	
    
        // Initialisation de la fenêtre principale
        setTitle("ZapComics");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Initialisation du layout principal
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // Initialisation des sections
        lastComicsSection = new LastComicsSection();
        marvelBannerSection = new MarvelBannerSection();
        collectionSection = new CollectionSection();
        recommendedSection = new RecommendedSection();

        // Initialisation des pages et composants
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        mainPanel.setBackground(new Color(18, 18, 18));

        // Configuration de l'en-tête (Header)
        loginPage = new LoginView();   
        cardPanel.add(loginPage, "LoginPage");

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

        // Logo
        ImageIcon logoIcon = new ImageIcon("src/resources/LOGO.png");
        Image img = logoIcon.getImage();
        int targetHeight = 50;
        int targetWidth = (int) ((double) targetHeight / logoIcon.getIconHeight() * logoIcon.getIconWidth());
        Image resizedImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        logoLabel = new JLabel(new ImageIcon(resizedImage));
        logoLabel.setPreferredSize(new Dimension(targetWidth, targetHeight));

        // Onglets
        JPanel tabPanel = new JPanel();
        tabPanel.setBackground(new Color(18, 18, 18));
        homeButton = new Button1("Home");
        newButton = new Button1("News");
        collectionButton = new Button1("My Collection");
        tabPanel.add(homeButton);
        tabPanel.add(newButton);
        tabPanel.add(collectionButton);

        // Recherche
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(new Color(18, 18, 18));
        searchTypeComboBox = new SearchComboBox(new String[] { "Character", "Title" });
        //searchTypeComboBox = new JComboBox<>(new String[] { "Character", "Title" });
      
        
        searchField = new JTextField(20);
        searchButton = new Button1("Search");
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        //------------------------------------
        logoutButton = createCTAButton("Logout");
        logoutButton.setPreferredSize(new Dimension(100, 40));
        searchPanel.add(logoutButton); // Ajout du bouton au panneau de recherche
        logoutButton.addActionListener(e -> handleLogout());
        //-------------------------------------------
        

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(tabPanel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.EAST);

        // Configuration du pied de page (Footer)
        footerPanel = new JPanel();
        footerPanel.setBackground(new Color(18, 18, 18));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        footerLabel = new JLabel("@zapcomics");
        footerLabel.setForeground(Color.WHITE);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        footerPanel.add(footerLabel);

        // Ajouter l'en-tête et le pied de page dans la fenêtre
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);

       
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(marvelBannerSection.createMarvelBannerSection(), gbc);

        gbc.gridy++;
        mainPanel.add(Box.createVerticalStrut(40), gbc);

        gbc.gridy++;
        mainPanel.add(collectionSection.createCollectionSection(), gbc);

        gbc.gridy++;
        mainPanel.add(Box.createVerticalStrut(40), gbc);

        gbc.gridy++;
        mainPanel.add(recommendedSection.createRecommendedSection(), gbc);

        gbc.gridy++;
        mainPanel.add(Box.createVerticalStrut(40), gbc);

        gbc.gridy++;
        mainPanel.add(lastComicsSection.createLastComicsSection(), gbc);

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

        // Pages supplémentaires
        collectionPage = new JPanel();
        collectionPage.setBackground(new Color(18, 18, 18));
        collectionPage.add(new JLabel("Welcome to My Collection Page!"), BorderLayout.CENTER);

        searchResultsPage = new JPanel(new BorderLayout());
        searchResultsPage.add(new JLabel("Search Results"), BorderLayout.NORTH);

        // Ajouter les pages
        loginPage = new LoginView();
        cardPanel.add(collectionPage, "MyCollectionPage");
        cardPanel.add(searchResultsPage, "SearchResultsPage");
        cardPanel.add(loginPage, "LoginPage");

        // Ajouter aux composants principaux
        getContentPane().add(cardPanel, BorderLayout.CENTER);
        getContentPane().add(footerPanel, BorderLayout.SOUTH);

        // Afficher la page de connexion
        showPage("LoginPage");

        // Afficher la fenêtre
        setVisible(true);
    }

    // Méthode pour afficher une page spécifique dans le CardLayout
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

 // Méthode pour afficher les résultats de recherche 
    public void updateSearchResults(String results, List<Issue> issueList, MainController controller) {
        searchResultsPage.removeAll();
        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new GridLayout(0, 4, 20, 20)); 
        resultsPanel.setBackground(new Color(18, 18, 18));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); 

        for (Issue issue : issueList) {
            RoundedPanel resultPanel = new RoundedPanel(40, new Color(45, 45, 45));
            resultPanel.setLayout(new BorderLayout());
            resultPanel.setPreferredSize(new Dimension(150, 250)); 
            resultPanel.setBorder(new RoundedBorder(Color.DARK_GRAY, 40, 2)); 

            //Titre 
            JLabel titleLabel = new JLabel(issue.getTitle(), SwingConstants.CENTER);
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0)); 
            resultPanel.add(titleLabel, BorderLayout.NORTH);

            // Image
            try {
                String imageUrl = issue.getImageUrl();
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    ImageIcon imageIcon = new ImageIcon(new java.net.URL(imageUrl));
                    Image scaledImage = imageIcon.getImage().getScaledInstance(120, 180, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage), SwingConstants.CENTER);
                    imageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                    resultPanel.add(imageLabel, BorderLayout.CENTER);
                }
            } catch (Exception e) {
                System.err.println("Error loading image for issue: " + issue.getTitle() + " - " + e.getMessage());
            }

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


    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;

        public RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, radius, radius);
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + radius / 2, thickness + radius / 2, thickness + radius / 2, thickness + radius / 2);
        }

        public boolean isBorderOpaque() {
            return false;
        }
    }

    // Getters pour accéder aux composants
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
        return new JButton("Read Now");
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
        return mainPanel;
    }
    

    public JButton getLogoutButton() {
        return logoutButton;
    }
    
    private void handleLogout() {
        ((LoginView) loginPage).resetFields(); // Réinitialise les champs
        showPage("LoginPage"); // Affiche la page de connexion
    }


}
