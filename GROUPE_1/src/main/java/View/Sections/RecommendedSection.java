package View.Sections;

import java.awt.Component;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;

import Controller.MainController;
import Model.Issue;

public class RecommendedSection {

    public JPanel createRecommendedSection() {
    	TemplateSection templateSection = new TemplateSection();
        return templateSection.createTemplateSection("RecommendedSection", "Recommended Comics");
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
