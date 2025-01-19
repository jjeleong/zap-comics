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

        // Initialisation des tags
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

        // Titre
        JLabel titleLabel = new JLabel("Tags List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // ComboBox des tags
        tagComboBox = new JComboBox<>(tags.toArray(new String[0]));
        tagComboBox.setFont(new Font("Arial", Font.PLAIN, 16));
        tagComboBox.setBackground(new Color(30, 30, 30));
        tagComboBox.setForeground(Color.WHITE);
        tagComboBox.setPreferredSize(new Dimension(200, 30));
        tagComboBox.addActionListener(e -> filterComicsByTag((String) tagComboBox.getSelectedItem()));

        // Panel contenant la ComboBox
        JPanel comboBoxPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        comboBoxPanel.setBackground(new Color(18, 18, 18));
        comboBoxPanel.add(tagComboBox);

        // Panel des comics
        comicsPanel = new JPanel(new BorderLayout());
        comicsPanel.setBackground(new Color(18, 18, 18));
        JLabel comicsLabel = new JLabel("No comics found with this tag");
        comicsLabel.setForeground(Color.WHITE);
        comicsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        comicsPanel.add(comicsLabel, BorderLayout.CENTER);

        // Ajout des composants avec GridBagLayout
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

        // Ajout du panneau principal
        add(contentPanel, BorderLayout.CENTER);
    }

    private void filterComicsByTag(String tag) {
        UserController userController = UserController.getInstance();
        int userId = userController.getUserId(); // Récupérer l'ID utilisateur
        Connection connection = userController.getConnection();

        try {
            // Récupération des issues associées au tag
            List<Issue> issues = ComicDAO.getIssuesByTagAndUser(connection, tag, userId);

            // Affichage des comics
            displayComics(issues);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la récupération des comics : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Affiche les comics dans le panneau comicsPanel en utilisant createThumbnail pour chaque issue.
     */
    private void displayComics(List<Issue> issues) {
        comicsPanel.removeAll(); // Vider le panneau avant d'afficher de nouveaux résultats
        if (issues.isEmpty()) {
            JLabel noComicsLabel = new JLabel("Aucun comic trouvé pour ce tag.");
            noComicsLabel.setForeground(Color.WHITE);
            noComicsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            comicsPanel.add(noComicsLabel, BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10)); // Affichage en grille
            grid.setBackground(new Color(18, 18, 18));

            for (Issue issue : issues) {
                JPanel issuePanel = issue.createThumbnail(null);  // Crée le thumbnail pour chaque issue
                grid.add(issuePanel);
            }
            comicsPanel.add(grid, BorderLayout.CENTER);
        }
        comicsPanel.revalidate();
        comicsPanel.repaint();
    }
    private JPanel createComicPanel(Issue comic) {
    	int userId = UserController.getInstance().getUserId();
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JLabel titleLabel = new JLabel(comic.getTitle());
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel imageLabel;
        if (comic.getImageUrl() != null && !comic.getImageUrl().isEmpty()) {
            ImageIcon icon = new ImageIcon(comic.getImageUrl());
            Image scaledImage = icon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
            imageLabel = new JLabel(new ImageIcon(scaledImage));
        } else {
            imageLabel = new JLabel("No Image");
            imageLabel.setForeground(Color.WHITE);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }

        panel.add(imageLabel, BorderLayout.CENTER);
        panel.add(titleLabel, BorderLayout.SOUTH);
        

        // Ajout de l'événement de clic sur la vignette pour afficher les détails
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Appel à la méthode pour afficher les détails dans une fenêtre modale (JDialog)
                IssueDialog issueDialog = new IssueDialog(null, userId);
                issueDialog.showIssueDetailsInDialog(comic);  // Afficher les détails du comic dans le dialog
            }
        });

        return panel;
    }

}
