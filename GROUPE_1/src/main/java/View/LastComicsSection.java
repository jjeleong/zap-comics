package View;

import javax.swing.*;

import Model.Issue;

import java.awt.*;
import java.util.List;

public class LastComicsSection {

    // Creates the Last Comics Section
    public JPanel createLastComicsSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));       
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setName("LastComicsSection"); 

        JLabel titleLabel = new JLabel("Last 10 Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // Create the grid to display comic covers
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("LastComicsGrid"); 

        section.add(grid);
        section.setPreferredSize(new Dimension(200, 400));
        return section;
    }

    // Updates the Last Comics Section with the given list of comics
    public void update(List<Issue> lastComics, JPanel homePage) {
        JPanel lastComicsSection = null;
        // Iterate through the homePage components to find the Last Comics section
        for (Component comp : homePage.getComponents()) {
            if (comp instanceof JPanel && "LastComicsSection".equals(((JPanel) comp).getName())) {
                lastComicsSection = (JPanel) comp;
                break;
            }
        }

        if (lastComicsSection != null) {
            JPanel grid = null;
            // Iterate through the components of Last Comics Section to find the grid
            for (Component comp : lastComicsSection.getComponents()) {
                if (comp instanceof JPanel && "LastComicsGrid".equals(((JPanel) comp).getName())) {
                    grid = (JPanel) comp;
                    break;
                }
            }

            if (grid != null) {
                // Clear the grid before updating it
                grid.removeAll();

                // Add new comics to the grid
                for (Issue comic : lastComics) {
                    JPanel coverPanel = createCoverPanel(comic.getImageUrl());
                    grid.add(coverPanel);
                }

                // Revalidate and repaint the grid to display the new comics
                grid.revalidate();
                grid.repaint();
            }
        }
    }

    // Helper method to create cover panel for each comic
    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(coverLabel);
        return panel;
    }
}
