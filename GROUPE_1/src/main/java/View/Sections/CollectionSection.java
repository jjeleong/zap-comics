package View.Sections;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;

import Model.Issue;
import View.Buttons.Button1;

public class CollectionSection {
    private JPanel headerPanel;
    private Button1 modifyButton;
    private Button1 addButton;
    private boolean isEditMode = false;

    public JPanel createCollectionSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(Color.DARK_GRAY, 20, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setPreferredSize(new Dimension(1200, 400));
        section.setName("CollectionSection");

       // JLabel titleLabel = new JLabel("My Collection");
        //titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        //titleLabel.setForeground(Color.WHITE);
        //titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        //section.add(titleLabel);
        //section.add(Box.createVerticalStrut(20));

        headerPanel = createHeaderPanel();
        section.add(headerPanel);
        section.add(Box.createVerticalStrut(20));

        //JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        //grid.setBackground(new Color(18, 18, 18));
        //grid.setName("CollectionGrid");

       // List<Issue> collectionComics = getCollectionComics();

        //for (Issue comic : collectionComics) {
        //    JPanel coverPanel = createCoverPanel(comic.getImageUrl());
        //    grid.add(coverPanel);
        //}
        JPanel grid = createComicsGrid();
        section.add(grid);
        return section;
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 18, 18));

        // Title
        JLabel titleLabel = new JLabel("Ma Collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(18, 18, 18));

        // Add button
        addButton = new Button1("+");
        addButton.setPreferredSize(new Dimension(40, 40));
        
        // Modify button
        modifyButton = new Button1("Modifier");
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
        grid.setName("CollectionGrid");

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
            new RoundedBorder(Color.DARK_GRAY, 15, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        // Checkbox for selection (initially invisible)
        JCheckBox selectBox = new JCheckBox();
        selectBox.setBackground(new Color(18, 18, 18));
        selectBox.setVisible(false);

        panel.add(coverLabel, BorderLayout.CENTER);
        panel.add(selectBox, BorderLayout.NORTH);
        return panel;
    }

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        modifyButton.setText(isEditMode ? "Supprimer" : "Modifier");
        
        // Toggle checkboxes visibility
        Component[] components = getComicsGrid().getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                Component[] subComps = ((JPanel) comp).getComponents();
                for (Component subComp : subComps) {
                    if (subComp instanceof JCheckBox) {
                        subComp.setVisible(isEditMode);
                    }
                }
            }
        }
    }
    
    private JPanel getComicsGrid() {
        Component[] components = getParentSection().getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel && "CollectionGrid".equals(comp.getName())) {
                return (JPanel) comp;
            }
        }
        return null;
    }
    private JPanel getParentSection() {
        Container parent = headerPanel.getParent();
        while (parent != null && !"CollectionSection".equals(parent.getName())) {
            parent = parent.getParent();
        }
        return (JPanel) parent;
    }

    private List<Issue> getCollectionComics() {
        return Collections.emptyList();
    }

    public Button1 getAddButton() {
        return addButton;
    }

    public Button1 getModifyButton() {
        return modifyButton;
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

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, radius, radius);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + radius / 2, thickness + radius / 2, thickness + radius / 2, thickness + radius / 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
