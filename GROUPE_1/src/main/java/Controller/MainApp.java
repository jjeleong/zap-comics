package Controller;

import javax.swing.JPanel;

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

        // Configurer la mise à jour automatique de la collection
        setupCollectionUpdates(mainView);

        // Afficher la fenêtre principale
        mainView.setVisible(true);
    }

    private static void setupCollectionUpdates(MainView mainView) {
        // Mettre à jour la collection toutes les 30 secondes
        javax.swing.Timer timer = new javax.swing.Timer(30000, e -> {
            JPanel collectionSection = mainView.findCollectionSection();
            if (collectionSection != null) {
                mainView.getCollectionSection().updateMyCollectionSection(collectionSection);
            }
        });
        timer.start();
    }
}


/*
// Pour arrêter le serveur quand on quitte :
Runtime.getRuntime().addShutdownHook(new Thread(() -> {
    mainBDD.stopDatabase();
*/