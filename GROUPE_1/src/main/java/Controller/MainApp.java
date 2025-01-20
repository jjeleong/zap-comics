package Controller;

import Model.SearchModel;
import View.MainView;

//Main class to load the app 
public class MainApp {

    public static void main(String[] args) {
        // Initializing the Model, View, and Controller
        MainBDD mainBDD = new MainBDD();
        SearchModel model = new SearchModel();
        MainView mainView = new MainView();

        // Initializing the connection controller
        LoginApp loginApp = new LoginApp(mainView.getLoginView(), mainView, mainView.getSignUpView());
        MainController controller = new MainController(model, mainView, loginApp);

        // Show main window
        mainView.setVisible(true);

    }
}
