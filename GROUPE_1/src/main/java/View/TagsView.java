package View;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

import Controller.UserController;
import Controller.BDD.ComicDAO;
import Model.Issue;
import View.Utilities.IssueDialog;

public class TagsView extends JPanel {
    private JComboBox<String> tagComboBox;
    private List<String> tags;
    private JPanel comicsPanel; 

    public TagsView() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        // Initializing tags
        tags = List.of(
            "Action", "Adventure", "Fantasy", "Sci-Fi", "Superhero", "Mystery",
            "Comedy", "Horror", "Drama", "Romance", "Déjà lu", "Nouveauté",
            "À lire", "Favoris", "Recommandé", "Série", "Collector", "Indépendant",
            "Marvel", "DC", "Avengers", "Justice League", "X-Men", "Spider-Man",
            "Batman", "Superman", "Iron Man", "Wonder Woman", "En cours de lecture",
            "Terminé", "Possédé"
        );

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();

        // Title
        JLabel titleLabel = new JLabel("Tags List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // ComboBox for the tags 
        tagComboBox = new JComboBox<>(tags.toArray(new String[0]));
        tagComboBox.setFont(new Font("Arial", Font.PLAIN, 16));
        tagComboBox.setBackground(new Color(30, 30, 30));
        tagComboBox.setForeground(Color.WHITE);
        tagComboBox.setPreferredSize(new Dimension(200, 30));
        tagComboBox.addActionListener(e -> filterComicsByTag((String) tagComboBox.getSelectedItem()));

        // Panel with the combo box 
        JPanel comboBoxPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        comboBoxPanel.setBackground(new Color(18, 18, 18));
        comboBoxPanel.add(tagComboBox);

        // Comics panel
        comicsPanel = new JPanel(new BorderLayout());
        comicsPanel.setBackground(new Color(18, 18, 18));
        JLabel comicsLabel = new JLabel("No comics found with this tag");
        comicsLabel.setForeground(Color.WHITE);
        comicsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        comicsPanel.add(comicsLabel, BorderLayout.CENTER);

        // Components added to the grid 
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.insets = new Insets(2, 5, 2, 5);
        contentPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        contentPanel.add(comboBoxPanel, gbc);

        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.9;
        contentPanel.add(comicsPanel, gbc);

        // Added to the main panel 
        add(contentPanel, BorderLayout.CENTER);
    }

    private void filterComicsByTag(String tag) {
        UserController userController = UserController.getInstance();
        int userId = userController.getUserId(); // Retrieve User's ID 
        Connection connection = userController.getConnection();

        try {
            // Retrieving issues associated with the tag
            List<Issue> issues = ComicDAO.getIssuesByTagAndUser(connection, tag, userId);

            // Displaying comics
            displayComics(issues);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error while retrieving comics : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Displays comics in comicsPanel
     */
    private void displayComics(List<Issue> issues) {
    	int userId = UserController.getInstance().getUserId();
        comicsPanel.removeAll(); 
        if (issues.isEmpty()) {
            JLabel noComicsLabel = new JLabel("No comics found for this tag.");
            noComicsLabel.setForeground(Color.WHITE);
            noComicsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            comicsPanel.add(noComicsLabel, BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10)); 
            grid.setBackground(new Color(18, 18, 18));

            for (Issue issue : issues) {
                JPanel issuePanel = issue.createThumbnail(null);  
                issuePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {                     
                        IssueDialog issueDialog = new IssueDialog(null, userId);
                        issueDialog.showIssueDetailsInDialog(issue);  
                    }
                });
                grid.add(issuePanel);
            }
            comicsPanel.add(grid, BorderLayout.CENTER);
        }
        comicsPanel.revalidate();
        comicsPanel.repaint();
    }
   

}
