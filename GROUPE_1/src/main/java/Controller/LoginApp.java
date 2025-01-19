package Controller;

import javax.swing.JOptionPane;

import Controller.BDD.CurrentUser;
import Controller.BDD.User;
import View.LoginView;
import View.MainView;

/*Class to manage user login. It allows to
* navigate to the home page after a successful login Otherwise, it
* displays an error message This connection will be made using a database
 */
public class LoginApp {

    private LoginView loginView;
    private MainView mainView;
    private GuestController guestController;
    private int userId;

    public LoginApp(LoginView loginView, MainView mainView) {
        this.loginView = loginView;
        this.mainView = mainView;
        this.guestController = new GuestController(mainView);

        // Listener for the connexion button 
        this.loginView.getLoginButton().addActionListener(e -> handleLogin());
        this.loginView.getSignUpButton().addActionListener(e -> mainView.showPage("SignUpPage"));
        this.loginView.getGuestButton().addActionListener(e -> guestController.handleGuestLogin());
    }

    private void handleLogin() {
        String username = loginView.getUsernameField().getText();
        String password = new String(loginView.getPasswordField().getPassword());

        this.userId = User.authenticateUserAndGetId(username, password);

        if (userId != -1) {
            // Update CurrentUser with the authenticated user ID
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
