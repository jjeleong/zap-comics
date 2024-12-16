package Controller;


//Point d'entrée de l'application

import Model.SearchModel;
import View.MainView;

public class MainApp {
    public static void main(String[] args) {        
        SearchModel model = new SearchModel();
        MainView view = new MainView();
        MainController controller = new MainController(model, view);
        view.setVisible(true); // fenêtre principale 
    }
}
