package View.Sections;

import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import Model.Issue;
import View.Buttons.Button1;

public class CollectionPage extends JPanel {
    private JPanel headerPanel;
    private JPanel collectionListPanel;
    private Button1 modifyButton;
    private Button1 addButton;
    private List<String> collections;
    private List<JPanel> comicPanels;
    private boolean isEditMode = false;

    public CollectionPage() {
        setBackground(new Color(18, 18, 18));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        collections = new ArrayList<>();
        comicPanels = new ArrayList<>();

        // Create and add components
        headerPanel = createHeaderPanel();
        add(headerPanel);
        add(Box.createVerticalStrut(20));
        
        collectionListPanel = new JPanel();
        collectionListPanel.setLayout(new BoxLayout(collectionListPanel, BoxLayout.Y_AXIS));
        collectionListPanel.setBackground(new Color(18, 18, 18));
        collectionListPanel.setAlignmentX(LEFT_ALIGNMENT);
        add(collectionListPanel);

        // Add default collection
        addCollection("Ma collection");

        JPanel comicsGrid = createComicsGrid();
        JScrollPane scrollPane = new JScrollPane(comicsGrid);
        scrollPane.setBackground(new Color(18, 18, 18));
        scrollPane.getViewport().setBackground(new Color(18, 18, 18));
        scrollPane.setBorder(null);
        add(scrollPane);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 18, 18));

        // Title
        JLabel titleLabel = new JLabel("My Collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(new Color(18, 18, 18));

        modifyButton = new Button1("Modify");
        modifyButton.addActionListener(e -> toggleEditMode());

        addButton = new Button1("New");
        addButton.addActionListener(e -> promptForCollection());
        
        buttonsPanel.add(addButton);
        buttonsPanel.add(modifyButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(buttonsPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createComicsGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10));
        grid.setBackground(new Color(18, 18, 18));

        List<Issue> collectionComics = getCollectionComics();
        for (Issue comic : collectionComics) {
            JPanel coverPanel = createCoverPanel(comic.getImageUrl());
            comicPanels.add(coverPanel);
            grid.add(coverPanel);
        }

        return grid;
    }

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 18, 18));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Checkbox in top-right corner
        JCheckBox selectBox = new JCheckBox();
        selectBox.setBackground(new Color(18, 18, 18));
        selectBox.setVisible(false);
        JPanel checkBoxPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        checkBoxPanel.setBackground(new Color(18, 18, 18));
        checkBoxPanel.add(selectBox);

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(checkBoxPanel, BorderLayout.NORTH);
        panel.add(coverLabel, BorderLayout.CENTER);
        return panel;
    }

    private void promptForCollection() {
        String collectionName = JOptionPane.showInputDialog(
            this,
            "Enter collection name:",
            "Add Collection",
            JOptionPane.PLAIN_MESSAGE
        );

        if (collectionName != null && !collectionName.trim().isEmpty()) {
            addCollection(collectionName.trim());
        }
    }

    private void addCollection(String collectionName) {
        if (!collections.contains(collectionName)) {
            collections.add(collectionName);

            JPanel collectionEntry = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            collectionEntry.setBackground(new Color(18, 18, 18));

            JLabel collectionLabel = new JLabel(collectionName);
            collectionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            collectionLabel.setForeground(Color.WHITE);
            collectionLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

            collectionListPanel.add(collectionLabel);
            collectionListPanel.add(collectionEntry);
            collectionListPanel.revalidate();
            collectionListPanel.repaint();
        }
    }

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        modifyButton.setText(isEditMode ? "Delete Selected" : "Modify");

        // Show/hide checkboxes
        for (JPanel panel : comicPanels) {
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JPanel) {
                    JPanel checkBoxPanel = (JPanel) comp;
                    for (Component checkBoxComp : checkBoxPanel.getComponents()) {
                        if (checkBoxComp instanceof JCheckBox) {
                            checkBoxComp.setVisible(isEditMode);
                            if (!isEditMode) {
                                ((JCheckBox) checkBoxComp).setSelected(false);
                            }
                        }
                    }
                }
            }
        }

        if (!isEditMode) {
            deleteSelectedComics();
        }
    }

    private void deleteSelectedComics() {
        List<JPanel> panelsToRemove = new ArrayList<>();
        
        for (JPanel panel : comicPanels) {
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JPanel) {
                    JPanel checkBoxPanel = (JPanel) comp;
                    for (Component checkBoxComp : checkBoxPanel.getComponents()) {
                        if (checkBoxComp instanceof JCheckBox) {
                            JCheckBox checkBox = (JCheckBox) checkBoxComp;
                            if (checkBox.isSelected()) {
                                panelsToRemove.add(panel);
                            }
                        }
                    }
                }
            }
        }

        // Remove selected panels
        for (JPanel panel : panelsToRemove) {
            panel.getParent().remove(panel);
            comicPanels.remove(panel);
        }
        
        // Refresh the display
        revalidate();
        repaint();
    }

    private List<Issue> getCollectionComics() {
        return Collections.emptyList(); // To be implemented with actual data
    }

    public Button1 getAddButton() {
        return addButton;
    }

    public Button1 getModifyButton() {
        return modifyButton;
    }
}
