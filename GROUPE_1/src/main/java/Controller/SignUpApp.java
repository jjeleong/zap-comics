package Controller;

import javax.swing.JOptionPane;
import Controller.BDD.User;
import View.SignUpView;
import View.MainView;

public class SignUpApp {
    private SignUpView signUpView;
    private MainView mainView;

    public SignUpApp(SignUpView signUpView, MainView mainView) {
        this.signUpView = signUpView;
        this.mainView = mainView;

        // Listeners for the buttons
        this.signUpView.getSignUpButton().addActionListener(e -> handleSignUp());
        this.signUpView.getBackButton().addActionListener(e -> mainView.showPage("LoginPage"));
    }

    private void handleSignUp() {
        String username = signUpView.getUsernameField().getText();
        String password = new String(signUpView.getPasswordField().getPassword());
        String confirmPassword = new String(signUpView.getConfirmPasswordField().getPassword());
        String email = signUpView.getEmailField().getText();

        //Check if all fields are filled
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(signUpView,
                "Please fill in all fields",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            signUpView.clearFields();
            return;
        }
    
        // Validate email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(signUpView,
                "Invalid email format",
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
        // if (User.createUser(username, password, email)) {
        //     JOptionPane.showMessageDialog(signUpView, 
        //         "Compte créé avec succès !", 
        //         "Succès", 
        //         JOptionPane.INFORMATION_MESSAGE);
        //     mainView.showPage("LoginPage");
        // } else {
        //     JOptionPane.showMessageDialog(signUpView, 
        //         "Erreur lors de la création du compte. L'utilisateur existe peut-être déjà.", 
        //         "Erreur", 
        //         JOptionPane.ERROR_MESSAGE);
        // }
    }
}
