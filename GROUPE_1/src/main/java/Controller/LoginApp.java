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
      
     // Créer l'utilisateur
        User newUser = new User(username, password);
        
        // Vérifier si l'utilisateur a été ajouté avec succès
        if (newUser.addUser()) {  // Si l'utilisateur est ajouté avec succès
            // Créer les collections pour l'utilisateur
            Collection myCollection = new Collection("My Collection", newUser.getId(), new ArrayList<>());
            myCollection.addCollection();  // Ajouter la collection

            // Créer une autre collection (par exemple "Liste d'achat")
            Collection listeAchat = new Collection("Liste d'achat", newUser.getId(), new ArrayList<>());
            listeAchat.addCollection();  // Ajouter cette collection

            // Ajouter les tags par défaut pour l'utilisateur
            List<String> defaultTags = Arrays.asList(
                    "Action", "Adventure", "Fantasy", "Sci-Fi", "Superhero", "Mystery", "Comedy",
                    "Horror", "Drama", "Romance", "Déjà lu", "Nouveauté", "À lire", "Favoris",
                    "Recommandé", "Série", "Collector", "Indépendant", "Marvel", "DC", "Avengers",
                    "Justice League", "X-Men", "Spider-Man", "Batman", "Superman", "Iron Man", "Wonder Woman",
                    "En cours de lecture", "Terminé", "Possédé"
            );
            
            // Ajouter les tags pour l'utilisateur dans la base de données
            try (Connection conn = DriverManager.getConnection("jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;", "sa", "")) {
                addDefaultTagsForUser(conn, newUser.getId(), defaultTags);
            } catch (SQLException e) {
                System.err.println("Erreur de connexion à la base de données lors de l'ajout des tags : " + e.getMessage());
            }
            JOptionPane.showMessageDialog(signUpView, 
                    "Compte créé avec succès !", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                signUpView.clearFields();
                mainView.showPage("LoginPage");
                } else {
            JOptionPane.showMessageDialog(signUpView, 
                "Nom d'utilisateur existant", 
                "Recréez un compte", 
                JOptionPane.INFORMATION_MESSAGE);
            signUpView.clearFields();
            mainView.showPage("LoginPage");}
        } 
    /*else {
            JOptionPane.showMessageDialog(signUpView, 
                "Erreur lors de la création du compte. L'utilisateur existe peut-être déjà.", 
                "Erreur", 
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

            // Insert default tags for the user (set comic_id to 0 or another value for the default case)
            for (String tag : defaultTags) {
                try (PreparedStatement stmt = conn.prepareStatement(insertTagQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, -1);  // Assuming comic_id = 0 or another default comic ID (you can adjust this as needed)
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
            // Vérifier si le comic par défaut avec ID = -1 existe déjà
            String checkComicExistsQuery = "SELECT COUNT(*) FROM comics WHERE id = -1";
            try (PreparedStatement stmt = conn.prepareStatement(checkComicExistsQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    // Si le comic avec ID = -1 n'existe pas, le créer
                    String insertComicQuery = "INSERT INTO comics (id, title, release_date, image_url, description, issue_number, deck) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertComicQuery)) {
                        insertStmt.setInt(1, -1);
                        insertStmt.setString(2, "Default Comic");
                        insertStmt.setDate(3, Date.valueOf("2025-01-01")); // Date de sortie générique
                        insertStmt.setString(4, ""); // Pas d'URL d'image pour ce comic par défaut
                        insertStmt.setString(5, ""); // Pas de description
                        insertStmt.setInt(6, 1);  // Numéro d'édition générique
                        insertStmt.setString(7, ""); // Pas de texte supplémentaire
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
