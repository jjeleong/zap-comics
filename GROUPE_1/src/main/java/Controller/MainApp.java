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
    	MainBDD mainBDD = new MainBDD();
        mainBDD.initializeDatabase();
        SearchModel model = new SearchModel();
        MainView mainView = new MainView();

 // Initialisation du contrôleur de connexion
        
        LoginApp loginApp = new LoginApp(mainView.getLoginView(), mainView);
        MainController controller = new MainController(model, mainView);

        

        // Afficher la fenêtre principale
        mainView.setVisible(true);
    }
}


/*
// Pour arrêter le serveur quand on quitte :
Runtime.getRuntime().addShutdownHook(new Thread(() -> {
    mainBDD.stopDatabase();
*/