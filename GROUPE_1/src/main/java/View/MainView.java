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
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.AbstractBorder;

import Controller.MainController;
import Model.ComicCharacter;
import Model.Issue;
import View.Buttons.Button1;
import View.Sections.CollectionPage;
import View.Sections.CollectionSection;
import View.Sections.LastComicsSection;
import View.Sections.MarvelBannerSection;
import View.Sections.RecommendedSection;
import View.Utilities.CustomScrollBar;
import View.Utilities.RoundedPanel;
import View.Utilities.SearchComboBox;

public final class MainView extends JFrame {
    private JPanel headerPanel, footerPanel, cardPanel, mainPanel, collectionPage, searchResultsPage, loginPage;
    private Button1 homeButton, collectionButton, newButton, searchButton, logoutButton;
    private JTextField searchField;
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

        // Bouton de déconnexion
        logoutButton = new Button1("Logout");
      
        
        searchField = new JTextField(20);
        searchButton = new Button1("Search");
        searchPanel.add(searchTypeComboBox);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(logoutButton);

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
        mainPanel.add(recommendedSection.createRecommendedSection(), gbc);      

        gbc.gridy++;
        mainPanel.add(Box.createVerticalStrut(40), gbc);     

      
        gbc.gridy++;
        mainPanel.add(lastComicsSection.createLastComicsSection(), gbc);
        gbc.gridy++;
        mainPanel.add(Box.createVerticalStrut(40), gbc);

        
        gbc.gridy++;
        mainPanel.add(collectionSection.createCollectionSection(), gbc);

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
        collectionPage = new CollectionPage(); // Nouvelle instance de CollectionPage
        cardPanel.add(collectionPage, "CollectionPage");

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
    
    // Page de pré-chargement des comics     
    
    public void showLoadingPage() {
        searchResultsPage.removeAll();
        searchResultsPage.setLayout(new BorderLayout());
        searchResultsPage.setBackground(Color.BLACK);       
        String loadingGifPath = "src/resources/Roue.gif";
        ImageIcon loadingIcon = new ImageIcon(loadingGifPath);     
        JLabel loadingLabel = new JLabel("Comics Loading...", SwingConstants.CENTER);
        loadingLabel.setForeground(Color.WHITE);
        loadingLabel.setFont(new Font("Arial", Font.BOLD, 24));
        loadingLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        loadingLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel gifLabel = new JLabel(loadingIcon);
        gifLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel loadingPanel = new JPanel();
        loadingPanel.setLayout(new BorderLayout());
        loadingPanel.setBackground(Color.BLACK);
        loadingPanel.add(loadingLabel, BorderLayout.NORTH);
        loadingPanel.add(gifLabel, BorderLayout.CENTER);
        searchResultsPage.add(loadingPanel, BorderLayout.CENTER);
        searchResultsPage.revalidate();
        searchResultsPage.repaint();
    }




    public void updateSearchResults(String results, List<Issue> issueList, ComicCharacter character, MainController controller) {
        searchResultsPage.removeAll();


        JPanel resultsPanel = new JPanel();
        resultsPanel.setLayout(new GridLayout(0, 4, 20, 20));
        resultsPanel.setBackground(new Color(18, 18, 18));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        scrollPane.getVerticalScrollBar().setUI(new CustomScrollBar());
        scrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        if (character != null) {
            JPanel characterPanel = new JPanel();
            characterPanel.setLayout(new BorderLayout());
            characterPanel.setBackground(new Color(30, 30, 30));
            characterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel characterInfoPanel = new JPanel();
            characterInfoPanel.setLayout(new BoxLayout(characterInfoPanel, BoxLayout.Y_AXIS));
            characterInfoPanel.setOpaque(false);

            JLabel nameLabel = new JLabel("Nom : " + character.getName());
            nameLabel.setForeground(Color.WHITE);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
            characterInfoPanel.add(nameLabel);
         

            JLabel firstAppearanceLabel = new JLabel("First appearance in issue number : " + character.getFirstAppearance());
            firstAppearanceLabel.setForeground(Color.WHITE);
            firstAppearanceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            characterInfoPanel.add(firstAppearanceLabel);


            String description = character.getDescription();
            String[] paragraphs = description.split("\\n");
            StringBuilder htmlDescription = new StringBuilder("<html><div style='width:350px;'>");
            for (String paragraph : paragraphs) {
                htmlDescription.append("<p>").append(paragraph).append("</p>");
            }
            htmlDescription.append("</div></html>");

            JLabel descriptionLabel = new JLabel(htmlDescription.toString());
            descriptionLabel.setForeground(Color.WHITE);
            descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            characterInfoPanel.add(descriptionLabel);

            if (character.getImageUrl() != null && !character.getImageUrl().isEmpty()) {
                try {
                    URL url = new URL(character.getImageUrl());
                    ImageIcon imageIcon = new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(imageIcon);
                    imageLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));
                    characterPanel.add(imageLabel, BorderLayout.WEST);
                } catch (IOException e) {
                    System.err.println("Erreur lors du chargement de l'image : " + e.getMessage());
                }
            }

            characterPanel.add(characterInfoPanel, BorderLayout.CENTER);
            mainPanel.add(characterPanel, BorderLayout.NORTH);
        }

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        searchResultsPage.setLayout(new BorderLayout());
        searchResultsPage.add(mainPanel, BorderLayout.CENTER);

        searchResultsPage.revalidate();
        searchResultsPage.repaint();

        // Charger les résultats des issues dans un SwingWorker
        new SwingWorker<Void, JPanel>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (Issue issue : issueList) {
                    JPanel resultPanel = issue.createThumbnail(controller);
                    publish(resultPanel);
                }
                return null;
            }

            @Override
            protected void process(List<JPanel> chunks) {
                for (JPanel resultPanel : chunks) {
                    resultsPanel.add(resultPanel);
                    resultsPanel.revalidate();
                    resultsPanel.repaint();
                }
            }

            @Override
            protected void done() {
                System.out.println("Tous les résultats de recherche ont été chargés !");
            }
        }.execute();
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

    public JButton getLogoutButton() {
        return logoutButton;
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
    
}
