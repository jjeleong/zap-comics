package Controller;
import View.LoginView;
import View.MainView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * LoginApp class
 * 
 * Classe permettant de gérer la connexion de l'utilisateur
 * Elle permet de naviguer vers la page d'accueil après une connexion réussie
 * Sinon, elle affiche un message d'erreur
 * Cette connexion se fera à l'aide d'une base de données
 */
public class LoginApp {
    private LoginView loginView;
    private MainView mainView;

    public LoginApp(LoginView loginView, MainView mainView) {
        this.loginView = loginView;
        this.mainView = mainView;

        // Ajouter un écouteur d'action pour le bouton de connexion
        this.loginView.getLoginButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }
    private void handleLogin() {
        String username = loginView.getUsernameField().getText();
        String password = new String(loginView.getPasswordField().getPassword());

        // Vérifiez les informations d'identification
        if ("admin".equals(username) && "password".equals(password)) {
            // Naviguer vers la page d'accueil après la connexion réussie
            mainView.showPage("HomePage");
        } else {
            JOptionPane.showMessageDialog(loginView, "Identifiant ou mot de passe incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
