package View;

import javax.swing.*;
import Model.Issue;

import java.awt.*;
import java.util.Collections;
import java.util.List;

public class CollectionSection {

    // Creates the Collection Section with an empty list of comics
    public JPanel createCollectionSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));       
        section.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));  
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setPreferredSize(new Dimension(1200, 400)); 
        section.setName("CollectionSection");  

        // Title label
        JLabel titleLabel = new JLabel("My Collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // Create the grid for comic covers (with 10 columns)
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0)); 
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("CollectionGrid"); 

      
        List<Issue> collectionComics = getCollectionComics();

       
        for (Issue comic : collectionComics) {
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

   
    private List<Issue> getCollectionComics() {
        // Return an empty list for now
        return Collections.emptyList();
    }
}
