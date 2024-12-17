package Controller;
import View.LoginView;
import View.MainView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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

        // Vérifiez les informations d'identification (vous pouvez remplacer cette logique par une vérification réelle)
        if ("admin".equals(username) && "password".equals(password)) {
            // Naviguer vers la page d'accueil
            mainView.showPage("HomePage");
        } else {
            JOptionPane.showMessageDialog(loginView, "Identifiant ou mot de passe incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
