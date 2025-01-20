package Controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JOptionPane;

import Model.BDD.Collection;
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
            
            System.out.println("Login successful! User ID: " + userId);
            mainView.showPage("HomePage");
        } else {
            JOptionPane.showMessageDialog(loginView, "Incorrect username or password.", "Error", JOptionPane.ERROR_MESSAGE);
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
      
     // Create user 
        User newUser = new User(username, password);
        
        // Check if the user was added successfully
        if (newUser.addUser()) {  // If the user is added successfully
            // Create collections for the user
            Collection myCollection = new Collection("My Collection", newUser.getId(), new ArrayList<>());
            myCollection.addCollection();  

            // Create another collection 
            Collection listeAchat = new Collection("Liste d'achat", newUser.getId(), new ArrayList<>());
            listeAchat.addCollection();  

            //Add default tags for user
            List<String> defaultTags = Arrays.asList(
                    "Action", "Adventure", "Fantasy", "Sci-Fi", "Superhero", "Mystery", "Comedy",
                    "Horror", "Drama", "Romance", "Déjà lu", "Nouveauté", "À lire", "Favoris",
                    "Recommandé", "Série", "Collector", "Indépendant", "Marvel", "DC", "Avengers",
                    "Justice League", "X-Men", "Spider-Man", "Batman", "Superman", "Iron Man", "Wonder Woman",
                    "En cours de lecture", "Terminé", "Possédé"
            );
            
            // Add tags for user in database
            try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
                addDefaultTagsForUser(conn, newUser.getId(), defaultTags);
            } catch (SQLException e) {
                System.err.println("Database connection error while adding tags: " + e.getMessage());
            }
            JOptionPane.showMessageDialog(signUpView, 
                    "Account successfully created !", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                signUpView.clearFields();
                mainView.showPage("LoginPage");
                } else {
            JOptionPane.showMessageDialog(signUpView, 
                "Username already taken", 
                "Recreate an account", 
                JOptionPane.INFORMATION_MESSAGE);
            signUpView.clearFields();
            mainView.showPage("LoginPage");}
        } 
    /*else {
            JOptionPane.showMessageDialog(signUpView, 
                "Error creating account. User may already exist.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            signUpView.clearFields();
        }*/
    //}

    public int getUserId() {
        return this.userId;
    }
    private void addDefaultTagsForUser(Connection conn, int userId, List<String> defaultTags) {
        try {
            createDefaultComic(conn);
            String insertTagQuery = "INSERT INTO user_comic_tags (user_id, comic_id, tag) VALUES (?, ?, ?)";

            // Insert default tags for the user 
            for (String tag : defaultTags) {
                try (PreparedStatement stmt = conn.prepareStatement(insertTagQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, -1);  
                    stmt.setString(3, tag);
                    stmt.executeUpdate();
                }
            }

            System.out.println("Default tags added for user " + userId);
        } catch (SQLException e) {
            System.err.println("Error adding default tags for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void createDefaultComic(Connection conn) {
        try {
            // Check if the default comic with ID = -1 already exists
            String checkComicExistsQuery = "SELECT COUNT(*) FROM comics WHERE id = -1";
            try (PreparedStatement stmt = conn.prepareStatement(checkComicExistsQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    // If comic with ID = -1 does not exist, create it
                    String insertComicQuery = "INSERT INTO comics (id, title, release_date, image_url, description, issue_number, deck) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertComicQuery)) {
                        insertStmt.setInt(1, -1);
                        insertStmt.setString(2, "Default Comic");
                        insertStmt.setDate(3, Date.valueOf("2025-01-01")); // Generic release date
                        insertStmt.setString(4, ""); // No image url for this comic by default
                        insertStmt.setString(5, ""); // No description
                        insertStmt.setInt(6, 1);  // Generic edition number
                        insertStmt.setString(7, ""); // No additional text
                        insertStmt.executeUpdate();
                        System.out.println("Default comic created with ID -1");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating default comic: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
