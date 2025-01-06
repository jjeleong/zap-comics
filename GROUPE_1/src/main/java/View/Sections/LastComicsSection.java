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
import java.awt.geom.RoundRectangle2D;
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

public class LastComicsSection {

    public JPanel createLastComicsSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(new RoundedBorder(new Color(64, 64, 64), 20, 2)); 
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setName("LastComicsSection");

        JLabel titleLabel = new JLabel("Last 10 Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // Créer la grille pour afficher les couvertures
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("LastComicsGrid");

        section.add(grid);
        section.setPreferredSize(new Dimension(1200, 400));
        return section;
    }

    // Met à jour la section des derniers comics
    public void update(List<Issue> lastComics, JPanel homePage) {
        JPanel lastComicsSection = null;

        // Recherche la section Last Comics dans la page d'accueil
        for (Component comp : homePage.getComponents()) {
            if (comp instanceof JPanel && "LastComicsSection".equals(((JPanel) comp).getName())) {
                lastComicsSection = (JPanel) comp;
                break;
            }
        }

        if (lastComicsSection != null) {
            JPanel grid = null;

            // Recherche la grille dans la section Last Comics
            for (Component comp : lastComicsSection.getComponents()) {
                if (comp instanceof JPanel && "LastComicsGrid".equals(((JPanel) comp).getName())) {
                    grid = (JPanel) comp;
                    break;
                }
            }

            if (grid != null) {
                // Efface les anciennes couvertures avant de les mettre à jour
                grid.removeAll();

                // Ajoute les nouvelles couvertures
                for (Issue comic : lastComics) {
                    JPanel coverPanel = createCoverPanel(comic.getImageUrl());
                    grid.add(coverPanel);
                }

                // Met à jour la grille
                grid.revalidate();
                grid.repaint();
            }
        }
    }

    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
            }
        };

        panel.setBackground(new Color(18, 18, 18));
        panel.setBorder(BorderFactory.createLineBorder(new Color(64, 64, 64), 2));

        
        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(coverLabel);
        return panel;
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
