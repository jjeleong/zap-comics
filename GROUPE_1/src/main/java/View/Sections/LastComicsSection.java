package View.Sections;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;

import Controller.MainController;
import Model.Issue;
import View.Utilities.CustomScrollBar;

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
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 20));

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // grille pour afficher les couvertures
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("LastComicsGrid");

        JScrollPane scrollPane = new JScrollPane(grid,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER, 
            JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);     
    
        scrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());

      

        scrollPane.setPreferredSize(new Dimension(1200, 300)); 
        section.add(scrollPane);      
        scrollPane.setBorder(null);         
        scrollPane.getViewport().setBackground(new Color(18, 18, 18));


        return section;
    }

    public void update(List<Issue> lastComics, JPanel homePage,MainController controller) {
        JPanel lastComicsSection = null;

        for (Component comp : homePage.getComponents()) {
            if (comp instanceof JPanel && "LastComicsSection".equals(((JPanel) comp).getName())) {
                lastComicsSection = (JPanel) comp;
                break;
            }
        }

        if (lastComicsSection != null) {
            JPanel grid = null;

            for (Component comp : lastComicsSection.getComponents()) {
                if (comp instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) comp;
                    grid = (JPanel) scrollPane.getViewport().getView();
                    break;
                }
            }

            if (grid != null) {              
                grid.removeAll();

              
                for (Issue comic : lastComics) {
                    JPanel coverPanel = comic.createThumbnail(controller);  
                    grid.add(coverPanel);
                }

              
                grid.revalidate();
                grid.repaint();
            }
        }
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

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, cornerRadius,
                    cornerRadius);
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.top = insets.bottom = thickness;
            return insets;
        }
    }
}
