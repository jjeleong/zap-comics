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
    private JButton menuButton;
    private JPopupMenu menuPopup;
    private List<String> collections;
    private boolean isEditMode = false;

    public CollectionPage() {
        setBackground(new Color(18, 18, 18));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        collections = new ArrayList<>();

        // Create and add components
        headerPanel = createHeaderPanel();
        add(headerPanel);
        add(Box.createVerticalStrut(20));
        
        collectionListPanel = new JPanel();
        collectionListPanel.setLayout(new BoxLayout(collectionListPanel, BoxLayout.Y_AXIS));
        collectionListPanel.setBackground(new Color(18, 18, 18));
        add(collectionListPanel);

        JPanel comicsGrid = createComicsGrid();
        add(comicsGrid);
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

        // Menu button (3 points)
        menuButton = new JButton("⋮");
        menuButton.setPreferredSize(new Dimension(40, 40));
        menuButton.setForeground(Color.WHITE);
        menuButton.setBackground(new Color(50, 50, 50));
        menuButton.setFocusPainted(false);

        // Popup menu
        menuPopup = new JPopupMenu();
        JMenuItem addCollectionItem = new JMenuItem("Add Collection");
        addCollectionItem.addActionListener(e -> promptForCollection());
        menuPopup.add(addCollectionItem);
        
        menuButton.addActionListener(e -> menuPopup.show(menuButton, 0, menuButton.getHeight()));

        modifyButton = new Button1("Modify");
        modifyButton.addActionListener(e -> toggleEditMode());

        addButton = new Button1("Add");
        addButton.addActionListener(e -> promptForCollection());
        
        buttonsPanel.add(menuButton);
        buttonsPanel.add(addButton);
        //buttonsPanel.add(Box.createHorizontalStrut(10));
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
            grid.add(coverPanel);
        }

        return grid;
    }

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));
        panel.setBorder(BorderFactory.createCompoundBorder(
            //new CollectionSection.RoundedBorder(Color.DARK_GRAY, 15, 2),
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        JCheckBox selectBox = new JCheckBox();
        selectBox.setBackground(new Color(18, 18, 18));
        selectBox.setVisible(false);

        panel.add(coverLabel);
        panel.add(selectBox);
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
        collections.add(collectionName);

        JLabel collectionLabel = new JLabel(collectionName);
        collectionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        collectionLabel.setForeground(Color.WHITE);
        collectionLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        collectionListPanel.add(collectionLabel);
        collectionListPanel.revalidate();
        collectionListPanel.repaint();
    }

    private void toggleEditMode() {
        isEditMode = modifyButton.getText().equals("Modify");
        modifyButton.setText(isEditMode ? "Delete" : "Modify");

        if (!isEditMode) {
            // Delete all collections
            collections.clear();
            collectionListPanel.removeAll();
            collectionListPanel.revalidate();
            collectionListPanel.repaint();
        }
        toggleCheckboxes(collectionListPanel);
    }
    
    private void toggleCheckboxes(JPanel panel) {
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JCheckBox) {
                comp.setVisible(isEditMode);
            } else if (comp instanceof JPanel) {
                toggleCheckboxes((JPanel)comp);
            }
        }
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
