package View.Sections;

import java.awt.Component;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import Controller.MainController;
import Model.Issue;
// Class to create the Last 10 Comics section of the home page 
public class LastComicsSection {

    public JPanel createLastComicsSection() {
        TemplateSection templateSection = new TemplateSection();
        return templateSection.createTemplateSection("LastComicsSection", "Last 10 Comics");
    }

    public void update(List<Issue> lastComics, JPanel homePage, MainController controller) {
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
