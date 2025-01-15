package View.Sections;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import Controller.MainController;
import Model.Issue;
import View.Utilities.CustomScrollBar;
import View.Utilities.RoundedBorder;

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
}
