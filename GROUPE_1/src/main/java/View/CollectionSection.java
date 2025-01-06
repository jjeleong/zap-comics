package View;

import javax.swing.*;
import java.awt.*;

public class CollectionSection {

    public JPanel createCollectionSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setMaximumSize(new Dimension(1200, 400));

        // Titre de la section
        JLabel titleLabel = new JLabel("My collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        // Grid pour les couvertures de comics
        JPanel grid = new JPanel(new GridLayout(1, 6, 10, 0));
        grid.setBackground(new Color(18, 18, 18));

        // Ajout des couvertures de comics
        String[] covers = { "ben-reilly.jpg", "ewoks.jpg", "conquest.jpg", "deadpool.jpg", "wolverine.jpg", "spider-man.jpg" };
        for (String cover : covers) {
            JPanel coverPanel = createCoverPanel("src/resources/" + cover);
            grid.add(coverPanel);
        }

        section.add(grid);
        return section;
    }

    // Create individual cover panel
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
