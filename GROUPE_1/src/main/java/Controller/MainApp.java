package Controller;

import Model.SearchModel;
import View.MainView;

/**
 * MainApp class
 * 
 * Classe principale pour lancer l'application
 */
public class MainApp {
    public static void main(String[] args) {
        // Initialisation du modèle, de la vue et du contrôleur
        SearchModel model = new SearchModel();
        MainView view = new MainView();

        // Initialisation du contrôleur de connexion
        LoginApp loginApp = new LoginApp(view.getLoginView(), view);

        MainController controller = new MainController(model, view);

        // Afficher la fenêtre principale
        view.setVisible(true);
    }
}
