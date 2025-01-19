package Controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import org.mindrot.jbcrypt.BCrypt;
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

    private boolean createUser(String username, String password, String email) {
        try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE", "sa", "")) {
            String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }

            String insertQuery = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, BCrypt.hashpw(password, BCrypt.gensalt()));
                insertStmt.setString(3, email);
                insertStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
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
        if (createUser(username, password, email)) {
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
}
