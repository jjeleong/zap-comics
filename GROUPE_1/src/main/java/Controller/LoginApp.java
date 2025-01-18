package Controller;

import javax.swing.JOptionPane;

import Controller.BDD.CurrentUser;
import Controller.BDD.User;
import View.LoginView;
import View.MainView;

/**
 * LoginApp class
 *
 * Classe permettant de gérer la connexion de l'utilisateur Elle permet de
 * naviguer vers la page d'accueil après une connexion réussie Sinon, elle
 * affiche un message d'erreur Cette connexion se fera à l'aide d'une base de
 * données
 */
public class LoginApp {

    private LoginView loginView;
    private MainView mainView;
    private int userId;

    public LoginApp(LoginView loginView, MainView mainView) {
        this.loginView = loginView;
        this.mainView = mainView;

        // Ajouter un écouteur d'action pour le bouton de connexion
        this.loginView.getLoginButton().addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = loginView.getUsernameField().getText();
        String password = new String(loginView.getPasswordField().getPassword());

        this.userId = User.authenticateUserAndGetId(username, password);

        if (userId != -1) {
            // Mettre à jour CurrentUser avec l'ID de l'utilisateur authentifié
            CurrentUser.getInstance().setUserId(userId);
            
            System.out.println("Connexion réussie ! ID de l'utilisateur : " + userId);
            mainView.showPage("HomePage");
        } else {
            JOptionPane.showMessageDialog(loginView, "Identifiant ou mot de passe incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public int getUserId() {
        return this.userId;
    }
}
