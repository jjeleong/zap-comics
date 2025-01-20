package Controller;

import javax.swing.JOptionPane;

import Model.BDD.User;
import View.LoginView;
import View.MainView;
import View.SignUpView;

/*Class to manage user login. It allows to
* navigate to the home page after a successful login Otherwise, it
* displays an error message This connection will be made using a database
 */
public class LoginApp {

    private LoginView loginView;
    private SignUpView signUpView;
    private MainView mainView;
    private int userId;

    public LoginApp(LoginView loginView, MainView mainView, SignUpView signUpView) {
        this.loginView = loginView;
        this.mainView = mainView;
        this.signUpView = signUpView;

        // Listener for the connexion button 
        this.loginView.getLoginButton().addActionListener(e -> handleLogin());
        this.loginView.getSignUpButton().addActionListener(e -> mainView.showPage("SignUpPage"));
        this.signUpView.getSignUpButton().addActionListener(e -> handleSignUp());
        this.signUpView.getBackButton().addActionListener(e -> mainView.showPage("LoginPage"));
    }

    private void handleLogin() {
        String username = loginView.getUsernameField().getText();
        String password = new String(loginView.getPasswordField().getPassword());

        this.userId = User.authenticateUserAndGetId(username, password);

        if (userId != -1) {
            // Update CurrentUser with the authenticated user ID
            UserController.getInstance().setUserId(userId);
            
            System.out.println("Connexion réussie ! ID de l'utilisateur : " + userId);
            mainView.showPage("HomePage");
        } else {
            JOptionPane.showMessageDialog(loginView, "Identifiant ou mot de passe incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSignUp() {
        String username = signUpView.getUsernameField().getText();
        String password = new String(signUpView.getPasswordField().getPassword());
        String confirmPassword = new String(signUpView.getConfirmPasswordField().getPassword());

        //Check if all fields are filled
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(signUpView,
                "Please fill in all fields",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            signUpView.clearFields();
            return;
        }
    
        // Check password match
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(signUpView,
                "Passwords do not match",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            signUpView.clearFields();
            return;
        }

        // Create the user
        if (User.createUser(username, password)) {
            JOptionPane.showMessageDialog(signUpView, 
                "Compte créé avec succès !", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
            signUpView.clearFields();
            mainView.showPage("LoginPage");
        } else {
            JOptionPane.showMessageDialog(signUpView, 
                "Erreur lors de la création du compte. L'utilisateur existe peut-être déjà.", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            signUpView.clearFields();
        }
    }

    public int getUserId() {
        return this.userId;
    }
}
