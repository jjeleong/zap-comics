package View.Sections;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;

import Model.Issue;

public class RecommendedSection {

    public JPanel createRecommendedSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));       
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setPreferredSize(new Dimension(1200, 400)); 
        section.setName("RecommendedSection");  

        // Apply both padding and border
        section.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(64, 64, 64), 20, 2), 
            BorderFactory.createEmptyBorder(20, 20, 20, 20)  
        ));

        JLabel titleLabel = new JLabel("Recommended Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0)); 
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("RecommendedGrid"); 

        List<Issue> recommendedComics = getRecommendedComics();

        for (Issue comic : recommendedComics) {
            JPanel coverPanel = createCoverPanel(comic.getImageUrl());
            grid.add(coverPanel);
        }

        section.add(grid);
        return section;
    }

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));
        
        // Add padding inside the cover panel
        panel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(64, 64, 64), 20, 2), 
            BorderFactory.createEmptyBorder(10, 10, 10, 10)  
        ));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(coverLabel);
        return panel;
    }

    private List<Issue> getRecommendedComics() {
        return Collections.emptyList();
    }
 
    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int cornerRadius;
        private final int thickness;

        public RoundedBorder(Color color, int cornerRadius, int thickness) {
            this.color = color;
            this.cornerRadius = cornerRadius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, cornerRadius,
                    cornerRadius);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.top = insets.bottom = thickness;
            return insets;
        }
    }
}
