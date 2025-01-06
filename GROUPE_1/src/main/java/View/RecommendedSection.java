package View;

import javax.swing.*;
import Model.Issue;

import java.awt.*;
import java.util.Collections;
import java.util.List;

public class RecommendedSection {

    // Creates the Recommended Section with an empty list of comics
    public JPanel createRecommendedSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));       
        section.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));  // Add white border
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setPreferredSize(new Dimension(1200, 400)); // Fixed size for each section
        section.setName("RecommendedSection");  // Set the section name

        // Title label
        JLabel titleLabel = new JLabel("Recommended Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // Create the grid for comic covers (with 10 columns)
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0)); // Grid with 10 comics
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("RecommendedGrid"); // Set grid name

        // Empty list of recommended comics (no comics for now)
        List<Issue> recommendedComics = getRecommendedComics();

        // Add the comics to the grid (empty for now)
        for (Issue comic : recommendedComics) {
            JPanel coverPanel = createCoverPanel(comic.getImageUrl());
            grid.add(coverPanel);
        }

        section.add(grid);
        return section;
    }

    // Helper method to create a cover panel for each comic
    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(coverLabel);
        return panel;
    }

    // Simulated method to get an empty list of recommended comics (no comics for now)
    private List<Issue> getRecommendedComics() {
        // Return an empty list for now
        return Collections.emptyList();
    }
}
