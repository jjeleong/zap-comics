package Controller;

import Model.SearchModel;
import View.MainView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;

/* Cette classe permet de gérer les différents événements créés par 
les intéractions avec l'interface*/

public class MainController {
    private SearchModel model;
    private MainView view;

    public MainController(SearchModel model, MainView view) {
        this.model = model;
        this.view = view;

        // Ajout des écouteurs d'événements
        this.view.getSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearch();
            }
        });

        // Action pour le bouton "Home"
        this.view.getHomeButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showPage("HomePage");
            }
        });

        // Action pour le bouton "My Collection"
        this.view.getCollectionButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showPage("MyCollectionPage");
            }
        });
    }

    private void handleSearch() {
        String searchText = view.getSearchText();
        model.setSearchText(searchText);
        
        // Afficher le résultat de la recherche
        JOptionPane.showMessageDialog(view, "Vous avez recherché : " + model.getSearchText(), "Résultat de la recherche", JOptionPane.INFORMATION_MESSAGE);
    }
}
