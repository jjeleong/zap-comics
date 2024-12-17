package View;

import java.awt.*;
import javax.swing.*;

public class LoginView extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginView() {
        setLayout(new BorderLayout());

        // Panel pour centrer le contenu
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false); // Rendre transparent pour voir le fond

        // Ajouter le logo
        JLabel logoLabel = new JLabel(new ImageIcon("src/resources/LOGO.png"));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajouter les champs de texte et le bouton
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Connexion");

        // Style des champs de texte et du bouton
        usernameField.setMaximumSize(new Dimension(300, 30));
        passwordField.setMaximumSize(new Dimension(300, 30));
        loginButton.setMaximumSize(new Dimension(300, 30));

        // Ajouter les composants au panel centré
        centerPanel.add(Box.createVerticalStrut(50)); // Espace en haut
        centerPanel.add(logoLabel);
        centerPanel.add(Box.createVerticalStrut(20)); // Espace entre le logo et le champ d'identifiant
        centerPanel.add(createLabel("Identifiant:"));
        centerPanel.add(usernameField);
        centerPanel.add(Box.createVerticalStrut(20)); // Espace entre les champs
        centerPanel.add(createLabel("Mot de passe:"));
        centerPanel.add(passwordField);
        centerPanel.add(Box.createVerticalStrut(20)); // Espace entre le champ et le bouton
        centerPanel.add(loginButton);

        // Ajouter le panel centré à la page de connexion
        add(centerPanel, BorderLayout.CENTER);

        // Ajouter un fond (vous pouvez ajouter une image de fond ici)
        setBackground(new Color(0, 0, 0)); // Fond noir pour un visuel similaire à Netflix
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    public JTextField getUsernameField() {
        return usernameField;
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

    public JButton getLoginButton() {
        return loginButton;
    }
}