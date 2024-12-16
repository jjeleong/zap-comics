package View;

import javax.swing.*;
import java.awt.*;

/*Classe permettant d'afficher les différents éléments de la page d'accueil 
 * ainsi que la page de collection 
 */

public class MainView extends JFrame {

    private JPanel headerPanel;
    private JButton homeButton;
    private JButton collectionButton;
    private JTextField searchField;
    private JButton searchButton;
    private JLabel logoLabel;  
    private JPanel footerPanel;
    private JLabel footerLabel;   
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JPanel homePage;
    private JPanel collectionPage;    
    private JComboBox<String> searchTypeComboBox;


    public MainView() {
        // Initialisation de la fenêtre principale
        setTitle("Application MVC");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        setupHeader();
        setupPages();
        setupFooter();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(cardPanel, BorderLayout.CENTER);
        getContentPane().add(footerPanel, BorderLayout.SOUTH);
        setVisible(true);
    }
    
    
    private void setupHeader() {
        headerPanel = new JPanel(new BorderLayout());  
        ImageIcon logoIcon = new ImageIcon("src/resources/LOGO.png");
        Image img = logoIcon.getImage();
        int originalWidth = logoIcon.getIconWidth();
        int originalHeight = logoIcon.getIconHeight();
        int targetHeight = 50; 
        int targetWidth = (int) ((double) targetHeight / originalHeight * originalWidth); 
        Image resizedImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        logoLabel = new JLabel(new ImageIcon(resizedImage));
        logoLabel.setPreferredSize(new Dimension(targetWidth, targetHeight)); 


        JPanel tabPanel = new JPanel();
        homeButton = new JButton("Home");
        collectionButton = new JButton("My Collection");
        tabPanel.add(homeButton);
        tabPanel.add(collectionButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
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

    
 
    
    public JComboBox<String> getSearchTypeComboBox() {
        return searchTypeComboBox;
    }


    
    
  

    


    private void setupPages() {
    
        homePage = new JPanel();
        homePage.setLayout(new BoxLayout(homePage, BoxLayout.Y_AXIS)); 

        // Sections 
        JPanel section1 = createSection("Section 1");
        JPanel section2 = createSection("Section 2");
        JPanel section3 = createSection("Section 3");


        homePage.add(section1);
        homePage.add(Box.createVerticalStrut(20)); 
        homePage.add(section2);
        homePage.add(Box.createVerticalStrut(20)); 
        homePage.add(section3);


        collectionPage = new JPanel(new BorderLayout());
        collectionPage.add(new JLabel("Welcome to My Collection Page!"), BorderLayout.CENTER);
        cardPanel.add(homePage, "HomePage");
        cardPanel.add(collectionPage, "MyCollectionPage");

             cardLayout.show(cardPanel, "HomePage");
    }

    private JPanel createSection(String text) {
        JPanel section = new JPanel();
        section.setBackground(Color.LIGHT_GRAY);  
        section.add(new JLabel(text));  
        return section;
    }

    // Pied de page 
    private void setupFooter() {
        footerPanel = new JPanel();
        footerLabel = new JLabel("@zapcomics");
        footerPanel.add(footerLabel);
    }

 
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

    // Changer de page 
    public void showPage(String pageName) {
        cardLayout.show(cardPanel, pageName);
    }
}
