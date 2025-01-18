package View.Sections;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;

import Controller.BDD.Collection;
import Controller.BDD.ComicDAO;
import Controller.BDD.CurrentUser;
import Model.Issue;
import View.Buttons.Button1;

public class CollectionPage extends JPanel {

    private JPanel headerPanel;
    private JPanel contentPanel;
    private JPanel collectionListPanel;
    private JPanel selectedCollectionPanel;
    private Button1 modifyButton;
    private Button1 newButton;
    private List<String> collections;
    private List<JPanel> comicPanels;
    private String selectedCollection;
    private boolean isEditMode = false;
    private java.util.Map<String, List<Issue>> collectionComics;

    public CollectionPage() {
        setBackground(new Color(18, 18, 18));
        setLayout(new BorderLayout());

        collections = new ArrayList<>();
        comicPanels = new ArrayList<>();
        collectionComics = new HashMap<>();

        createContentPanel();

        // Récupérer les collections de l'utilisateur
        int userId = CurrentUser.getInstance().getUserId();
        Connection conn = CurrentUser.getInstance().getConnection();

        List<Integer> userCollectionIds = CurrentUser.getCollectionIdsForUser(conn, userId);

        if (userCollectionIds.isEmpty()) {
            addCollection("My Collection");
        } else {
            for (Integer collectionId : userCollectionIds) {
                String collectionName = Collection.getCollectionNameById(conn, collectionId);
                if (collectionName != null) {
                    addCollection(collectionName);
                }
            }
        }
    }

    private JPanel createContentPanel() {
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(18, 18, 18));

        // En-tête avec titre et boutons
        headerPanel = createHeaderPanel();

        // Panel pour la liste des collections (à gauche)
        collectionListPanel = new JPanel();
        collectionListPanel.setLayout(new BoxLayout(collectionListPanel, BoxLayout.Y_AXIS));
        collectionListPanel.setBackground(new Color(18, 18, 18));
        collectionListPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel pour la collection sélectionnée (à droite)
        selectedCollectionPanel = new JPanel(new BorderLayout());
        selectedCollectionPanel.setBackground(new Color(18, 18, 18));

        // Création du split pane pour séparer la liste des collections et le contenu
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                collectionListPanel,
                selectedCollectionPanel
        );
        splitPane.setDividerLocation(200); // Largeur de la liste des collections
        splitPane.setDividerSize(1); // Ligne de séparation fine
        splitPane.setBackground(new Color(18, 18, 18));

        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(splitPane, BorderLayout.CENTER);

        add(contentPanel);
        return contentPanel;
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 18, 18));

        JLabel titleLabel = new JLabel("My Collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 0));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(18, 18, 18));

        newButton = new Button1("New");
        //modifyButton = new Button1("Modify");

        newButton.addActionListener(e -> promptForCollection());
        // modifyButton.addActionListener(e -> toggleEditMode());

        buttonsPanel.add(newButton);
        //buttonsPanel.add(modifyButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(buttonsPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createComicsGrid() {
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 20, 20));
        grid.setBackground(new Color(18, 18, 18));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        List<Issue> collectionComics = getCollectionComics();
        for (Issue comic : collectionComics) {
            JPanel coverPanel = createCoverPanel(comic);
            comicPanels.add(coverPanel);
            grid.add(coverPanel);
        }

        return grid;
    }

    /* 
    // Méthode pour rafraîchir l'affichage de la collection
    private void updateComicPanels() {
        comicPanels.clear();
        if (selectedCollection != null) {
            selectedCollectionPanel.removeAll();

            JLabel collectionTitle = new JLabel(selectedCollection);
            collectionTitle.setFont(new Font("Arial", Font.BOLD, 20));
            collectionTitle.setForeground(Color.WHITE);
            collectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));

            List<Issue> currentComics = collectionComics.getOrDefault(selectedCollection, new ArrayList<>());

            if (currentComics.isEmpty()) {

                JPanel emptyPanel = new JPanel(new GridBagLayout());
                emptyPanel.setBackground(new Color(18, 18, 18));

                JLabel emptyLabel = new JLabel("The collection is empty");
                emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
                emptyLabel.setForeground(Color.WHITE);

                emptyPanel.add(emptyLabel);
                selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
                selectedCollectionPanel.add(emptyPanel, BorderLayout.CENTER);
            } else {
                JPanel comicsGrid = createComicsGrid();
                JScrollPane scrollPane = new JScrollPane(comicsGrid);
                scrollPane.setBorder(null);
                scrollPane.getViewport().setBackground(new Color(18, 18, 18));

                selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
                selectedCollectionPanel.add(scrollPane, BorderLayout.CENTER);
            }

            selectedCollectionPanel.revalidate();
            selectedCollectionPanel.repaint();
        }
    }
     */
    public void displayComics(int collectionId) throws SQLException {
        Connection conn = CurrentUser.getInstance().getConnection();
        List<Issue> comics = ComicDAO.getComicsByCollection(conn, collectionId);
        contentPanel.removeAll();
        comics.stream().map(comic -> createCoverPanel(comic)).forEachOrdered(comicPanel -> {
            contentPanel.add(comicPanel);
        });
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createCoverPanel(Issue comic) {
        // Panel principal avec un BoxLayout vertical
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(24, 24, 24));
        panel.setBorder(BorderFactory.createLineBorder(new Color(38, 38, 38), 1));

        // Dimensions fixes pour la couverture
        int coverWidth = 120;
        int coverHeight = 150;

        // Panel pour la couverture
        JPanel coverImagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Dessiner un placeholder avec dégradé
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(38, 38, 38),
                        0, getHeight(), new Color(28, 28, 28)
                );
                Graphics2D g2d = (Graphics2D) g;
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        coverImagePanel.setPreferredSize(new Dimension(coverWidth, coverHeight));
        coverImagePanel.setMaximumSize(new Dimension(coverWidth, coverHeight));
        coverImagePanel.setMinimumSize(new Dimension(coverWidth, coverHeight));

        // Panel pour le titre
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(24, 24, 24));

        JLabel titleLabel = new JLabel(comic.getTitle());
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajouter les composants au panel du titre
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.setMaximumSize(new Dimension(coverWidth, 50));

        // Bouton "Delete"
        JButton deleteButton = new JButton("Delete");
        deleteButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteButton.setBackground(new Color(200, 50, 50));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Ajouter un ActionListener pour supprimer l'issue
        deleteButton.addActionListener(e -> {
            // Supprimer l'issue et mettre à jour l'interface
            deleteIssue(comic);
        });

        // Ajouter tous les composants au panel principal
        panel.add(coverImagePanel);
        panel.add(titlePanel);
        panel.add(Box.createVerticalStrut(10)); // Espacement
        panel.add(deleteButton);

        // Définir la taille fixe du panel
        panel.setPreferredSize(new Dimension(coverWidth, coverHeight + 90));
        panel.setMaximumSize(new Dimension(coverWidth, coverHeight + 90));

        return panel;
    }

    // Méthode pour supprimer une issue
    private void deleteIssue(Issue comic) {
        // Supprimer l'issue de la collection
        List<Issue> collectionComics = getCollectionComics();
        collectionComics.remove(comic);

        // Réactualiser la grille principale
        JPanel grid = createComicsGrid();
        grid.revalidate();
        grid.repaint();
    }

    private void promptForCollection() {
        String collectionName = JOptionPane.showInputDialog(
                this,
                "Enter collection name:",
                "New Collection",
                JOptionPane.PLAIN_MESSAGE
        );

        if (collectionName != null && !collectionName.trim().isEmpty()) {
            int currentUserId = CurrentUser.getInstance().getUserId();
            Collection newCollection = new Collection(collectionName.trim(), currentUserId, new ArrayList<>());
            newCollection.addCollection();
            CurrentUser.getInstance().refreshCollections();
            addCollection(collectionName.trim());
        }
    }

    public void addCollection(String collectionName) {
        if (!collections.contains(collectionName)) {
            collections.add(collectionName);

            // Panel contenant la collection et le bouton "Supprimer"
            JPanel collectionPanel = new JPanel(new BorderLayout());
            collectionPanel.setBackground(new Color(18, 18, 18));
            collectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            // Créer le bouton de collection
            JButton collectionButton = new JButton(collectionName);
            collectionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            collectionButton.setBackground(new Color(18, 18, 18));
            collectionButton.setFont(new Font("Arial", Font.BOLD, 16));
            collectionButton.setForeground(Color.WHITE);
            collectionButton.setBorderPainted(false);
            collectionButton.setFocusPainted(false);

            // Action lors du clic sur une collection
            collectionButton.addActionListener(e -> {
                try {
                    selectCollection(collectionName);
                } catch (SQLException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
            });

            // Bouton "Delete"
            if (!collectionName.equals("Ma collection")) {
                JButton deleteButton = new JButton("X");
                deleteButton.setBackground(new Color(255, 69, 58)); // Rouge
                deleteButton.setForeground(Color.WHITE);
                deleteButton.setFocusPainted(false);
                deleteButton.setBorderPainted(false);
                deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
                deleteButton.setPreferredSize(new Dimension(25, 25));
                deleteButton.setMargin(new Insets(0, 0, 0, 0));
                // Action pour supprimer la collection
                deleteButton.addActionListener(e -> deleteCollection(collectionName, collectionPanel));
                collectionPanel.add(deleteButton, BorderLayout.EAST);
            }

            // Ajout des boutons au panel
            collectionPanel.add(collectionButton, BorderLayout.CENTER);

            // Ajouter un espacement entre les collections
            collectionListPanel.add(Box.createVerticalStrut(10));
            collectionListPanel.add(collectionPanel);

            // Sélectionner la nouvelle collection
            //selectCollection(collectionName);
            revalidate();
            repaint();
        }
    }

    private void deleteCollection(String collectionName, JPanel collectionPanel) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the collection \"" + collectionName + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            // Récupérer l'ID de l'utilisateur actuel
            int userId = CurrentUser.getInstance().getUserId();

            // Récupérer l'ID de la collection
            int collectionId = Collection.getCollectionId(collectionName, userId);

            if (collectionId == -1) {
                JOptionPane.showMessageDialog(this, "Collection not found in the database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
                // Supprimer les comics liés à la collection
                String deleteCollectionComicsQuery = "DELETE FROM collection_comics WHERE collection_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteCollectionComicsQuery)) {
                    stmt.setInt(1, collectionId);
                    stmt.executeUpdate();
                }

                // Supprimer la collection elle-même
                String deleteCollectionQuery = "DELETE FROM collection WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteCollectionQuery)) {
                    stmt.setInt(1, collectionId);
                    stmt.executeUpdate();
                }

                // Supprimer la collection de l'interface utilisateur
                collections.remove(collectionName);
                collectionListPanel.remove(collectionPanel);

                // Si la collection supprimée est la collection sélectionnée
                if (collectionName.equals(selectedCollection)) {
                    selectedCollection = null;
                    selectedCollectionPanel.removeAll();
                    JLabel defaultLabel = new JLabel("No collection selected");
                    defaultLabel.setForeground(Color.WHITE);
                    defaultLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    selectedCollectionPanel.add(defaultLabel, BorderLayout.CENTER);
                }

                // Rafraîchir la liste des collections de l'utilisateur
                CurrentUser.getInstance().refreshCollections();

                revalidate();
                repaint();

                JOptionPane.showMessageDialog(this, "Collection deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "An error occurred while deleting the collection: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    /* 
    private void toggleEditMode() {
        isEditMode = !isEditMode;
        modifyButton.setText(isEditMode ? "Done" : "Modify");

        // Show/hide checkboxes
        for (JPanel panel : comicPanels) {
            Component[] components = panel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel checkBoxPanel = (JPanel) comp;
                    for (Component checkBoxComp : checkBoxPanel.getComponents()) {
                        if (checkBoxComp instanceof JCheckBox) {
                            checkBoxComp.setVisible(isEditMode);
                        }
                    }
                }
            }
        }

        if (!isEditMode) {
            deleteSelectedComics();
        }
    }*/
    public void selectCollection(String collectionName) throws SQLException {
        selectedCollection = collectionName;

        // Mise à jour du panneau de la collection sélectionnée
        selectedCollectionPanel.removeAll();

        // Titre de la collection
        JLabel collectionTitle = new JLabel(collectionName);
        collectionTitle.setFont(new Font("Arial", Font.BOLD, 20));
        collectionTitle.setForeground(Color.WHITE);
        collectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));

        // Récupération de l'ID de la collection
        int userId = CurrentUser.getInstance().getUserId();
        int collectionId = Collection.getCollectionId(collectionName, userId);

        // Connexion obtenue depuis CurrentUser
        Connection conn = CurrentUser.getInstance().getConnection();

        // Récupérer les comics pour cette collection
        List<Issue> collectionComics = ComicDAO.getComicsByCollection(conn, collectionId);

        if (collectionComics.isEmpty()) {
            // Créer un panel pour le message "Collection vide"
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(18, 18, 18));

            JLabel emptyLabel = new JLabel("La collection est vide");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.WHITE);

            emptyPanel.add(emptyLabel);

            selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
            selectedCollectionPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            // Grille de comics si la collection n'est pas vide
            JPanel comicsGrid = new JPanel(new GridLayout(0, 3, 10, 10)); // 3 columns grid
            comicsGrid.setBackground(new Color(18, 18, 18));

            for (Issue comic : collectionComics) {
                JPanel comicPanel = comic.createThumbnailCollection(null);
                comicsGrid.add(comicPanel);
            }

            JScrollPane scrollPane = new JScrollPane(comicsGrid);
            scrollPane.setBorder(null);
            scrollPane.getViewport().setBackground(new Color(18, 18, 18));

            selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
            selectedCollectionPanel.add(scrollPane, BorderLayout.CENTER);
        }

        selectedCollectionPanel.revalidate();
        selectedCollectionPanel.repaint();
    }

    /* 
    private void deleteSelectedComics() {
        if (selectedCollection == null) {
            return;
        }

        List<Issue> currentComics = collectionComics.get(selectedCollection);
        List<Issue> comicsToRemove = new ArrayList<>();
        int index = 0;

        for (JPanel panel : comicPanels) {
            Component[] components = panel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel checkBoxPanel = (JPanel) comp;
                    for (Component checkBoxComp : checkBoxPanel.getComponents()) {
                        if (checkBoxComp instanceof JCheckBox) {
                            JCheckBox checkBox = (JCheckBox) checkBoxComp;
                            if (checkBox.isSelected() && index < currentComics.size()) {
                                comicsToRemove.add(currentComics.get(index));
                            }
                        }
                    }
                }
            }
            index++;
        }

        // Remove selected comics from the current collection
        currentComics.removeAll(comicsToRemove);
        collectionComics.put(selectedCollection, currentComics);

        // Update the UI to reflect the changes
        updateComicPanels();
        repaint();
    }
     */
    public class WrapLayout extends FlowLayout {

        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + hgap * 2;
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth > 0) {
                            rowWidth += hgap;
                        }
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);
                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }

    private List<Issue> getCollectionComics() {
        if (selectedCollection == null) {
            return Collections.emptyList();
        }
        return collectionComics.getOrDefault(selectedCollection, new ArrayList<>());
    }

    public Button1 getAddButton() {
        return newButton;
    }

    public Button1 getModifyButton() {
        return modifyButton;
    }

}
