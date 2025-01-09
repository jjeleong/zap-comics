package View.Sections;

import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.Collections;
import Model.Issue;
import View.Buttons.Button1;

public class CollectionPage extends JPanel {
    private JPanel headerPanel;
    private Button1 modifyButton;
    private Button1 addButton;
    private boolean isEditMode = false;

    public CollectionPage() {
        setBackground(new Color(18, 18, 18));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        // Create and add components
        headerPanel = createHeaderPanel();
        add(headerPanel);
        add(Box.createVerticalStrut(20));
        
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
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(18, 18, 18));

        addButton = new Button1("+");
        addButton.setPreferredSize(new Dimension(40, 40));
        
        modifyButton = new Button1("Modify");
        modifyButton.addActionListener(e -> toggleEditMode());

        buttonsPanel.add(addButton);
        buttonsPanel.add(Box.createHorizontalStrut(10));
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
            new CollectionSection.RoundedBorder(Color.DARK_GRAY, 15, 2),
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

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        modifyButton.setText(isEditMode ? "Delete" : "Modify");
        
        Component[] components = this.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                toggleCheckboxes((JPanel)comp);
            }
        }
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
