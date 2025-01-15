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
import javax.swing.SwingWorker;

import Controller.MainController;
import Model.Issue;
import View.Utilities.CustomScrollBar;
import View.Utilities.RoundedBorder;

public class RecommendedSection {

    public JPanel createRecommendedSection() {
        JPanel section = new JPanel();
        section.setPreferredSize((new Dimension(1200, 300)));
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(new RoundedBorder(new Color(64, 64, 64), 20, 2));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setName("RecommendedSection");

        JLabel titleLabel = new JLabel("Recommended Comics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 20));

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("RecommendedGrid");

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

 

    public void update(List<Issue> recommendedComics, JPanel homePage, MainController controller) {
        JPanel recommendedSection = null;

        for (Component comp : homePage.getComponents()) {
            if (comp instanceof JPanel && "RecommendedSection".equals(((JPanel) comp).getName())) {
                recommendedSection = (JPanel) comp;
                break;
            }
        }

        if (recommendedSection != null) {
            JPanel grid = null;

            for (Component comp : recommendedSection.getComponents()) {
                if (comp instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) comp;
                    grid = (JPanel) scrollPane.getViewport().getView();
                    break;
                }
            }

            if (grid != null) {
                grid.removeAll();

                // Création du SwingWorker pour charger les comics en arrière-plan
                JPanel finalGrid = grid;
                new SwingWorker<Void, JPanel>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        // Chargement des vignettes en arrière-plan
                        for (Issue comic : recommendedComics) {
                            JPanel coverPanel = comic.createThumbnail(controller);
                            publish(coverPanel); 
                        }
                        return null;
                    }

                    @Override
                    protected void process(List<JPanel> chunks) {
                        // Met à jour l'interface utilisateur avec les vignettes chargées
                        for (JPanel coverPanel : chunks) {
                            finalGrid.add(coverPanel);
                            finalGrid.revalidate(); 
                            finalGrid.repaint();
                        }
                    }

                    @Override
                    protected void done() {
                     
                        System.out.println("Tous les comics sont chargés !");
                    }
                }.execute(); 
            }
        }
    }
}
