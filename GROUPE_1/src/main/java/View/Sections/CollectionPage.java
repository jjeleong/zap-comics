package View.Sections;

import java.awt.*;
import java.time.LocalDate;

import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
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
        collectionComics = new java.util.HashMap<>();

        createContentPanel();

        // Add default collection
        addCollection("Ma collection");

        // Comics pour les tests
        addTestComics();
    }

    private void addTestComics() {
    List<Issue> testComics = new ArrayList<>();
    testComics.add(new Issue("1", "Spider-Man", "path/to/spiderman.jpg", "A great comic", LocalDate.now(), 1, "Summary"));
    testComics.add(new Issue("2", "Batman", "path/to/batman.jpg", "A dark knight", LocalDate.now(), 1, "Summary"));
    testComics.add(new Issue("3", "Iron Man", "path/to/ironman.jpg", "A genius billionaire", LocalDate.now(), 1, "Summary"));

    collectionComics.put("Ma collection", testComics);

    // Sélectionner la collection pour mettre à jour l'affichage
    selectCollection("Ma collection");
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
        modifyButton = new Button1("Modify");
        
        newButton.addActionListener(e -> promptForCollection());
        modifyButton.addActionListener(e -> toggleEditMode());
        
        buttonsPanel.add(newButton);
        buttonsPanel.add(modifyButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(buttonsPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createComicsGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10));
        grid.setBackground(new Color(18, 18, 18));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        List<Issue> collectionComics = getCollectionComics();
        for (Issue comic : collectionComics) {
            JPanel coverPanel = createCoverPanel(comic.getImageUrl());
            comicPanels.add(coverPanel);
            grid.add(coverPanel);
        }

        return grid;
    }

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

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 18, 18));
        panel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));

        // Checkbox in top-right corner
        JCheckBox selectBox = new JCheckBox();
        selectBox.setBackground(new Color(18, 18, 18));
        selectBox.setVisible(false);
        JPanel checkBoxPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        checkBoxPanel.setBackground(new Color(18, 18, 18));
        checkBoxPanel.add(selectBox);

        // Placeholder pour la couverture
        JPanel coverPlaceholder = new JPanel();
        coverPlaceholder.setBackground(Color.DARK_GRAY);
        coverPlaceholder.setPreferredSize(new Dimension(150, 225));

        panel.add(checkBoxPanel, BorderLayout.NORTH);
        panel.add(coverPlaceholder, BorderLayout.CENTER);
        return panel;
        }

        private void promptForCollection() {
        String collectionName = JOptionPane.showInputDialog(
            this,
            "Enter collection name:",
            "New Collection",
            JOptionPane.PLAIN_MESSAGE
        );

        if (collectionName != null && !collectionName.trim().isEmpty()) {
            addCollection(collectionName.trim());
        }
        }

        private void addCollection(String collectionName) {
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
            collectionButton.addActionListener(e -> selectCollection(collectionName));
            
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
            selectCollection(collectionName);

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
    
            revalidate();
            repaint();
        }
    }
    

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
    }

    private void selectCollection(String collectionName) {
        selectedCollection = collectionName;
        
        // Mise à jour du panneau de la collection sélectionnée
        selectedCollectionPanel.removeAll();
        
        // Titre de la collection
        JLabel collectionTitle = new JLabel(collectionName);
        collectionTitle.setFont(new Font("Arial", Font.BOLD, 20));
        collectionTitle.setForeground(Color.WHITE);
        collectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));
        
        // Vérifier si la collection est vide
        List<Issue> collectionComics = getCollectionComics();
        
        if (collectionComics.isEmpty()) {
            // Créer un panel pour le message "Collection vide"
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(18, 18, 18));
            
            JLabel emptyLabel = new JLabel("The collection is empty");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setForeground(Color.WHITE);
            
            emptyPanel.add(emptyLabel);
            
            selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
            selectedCollectionPanel.add(emptyPanel, BorderLayout.CENTER);
        } else {
            // Grille de comics si la collection n'est pas vide
            JPanel comicsGrid = createComicsGrid();
            JScrollPane scrollPane = new JScrollPane(comicsGrid);
            scrollPane.setBorder(null);
            scrollPane.getViewport().setBackground(new Color(18, 18, 18));
            
            selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
            selectedCollectionPanel.add(scrollPane, BorderLayout.CENTER);
        }
        
        revalidate();
        repaint();
    }

    private void deleteSelectedComics() {
        if (selectedCollection == null) return;
        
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
