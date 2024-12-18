package View;

import java.awt.*;
import javax.swing.*;

public class LoginView extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginView() {
        setLayout(new BorderLayout());

        // Panel central avec dégradé similaire à la page d'accueil
        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // Créer un dégradé noir profond similaire à la page d'accueil
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(18, 18, 18),
                    0, getHeight(), new Color(0, 0, 0)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Logo ZapComics
        JLabel logoLabel = createLogoLabel();
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(logoLabel, gbc);

        // Panel de formulaire
        JPanel formPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // Fond semi-transparent
                g2d.setColor(new Color(50, 50, 50, 150));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        formPanel.setOpaque(false);
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.gridwidth = GridBagConstraints.REMAINDER;
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.insets = new Insets(10, 20, 10, 20);

        // Champ Identifiant
        JLabel usernameLabel = createLabel("Identifiant:");
        formPanel.add(usernameLabel, formGbc);
        
        usernameField = createTextField();
        formPanel.add(usernameField, formGbc);

        // Champ Mot de passe
        JLabel passwordLabel = createLabel("Mot de passe:");
        formPanel.add(passwordLabel, formGbc);
        
        passwordField = createPasswordField();
        formPanel.add(passwordField, formGbc);

        // Bouton de connexion
        loginButton = createLoginButton();
        formPanel.add(loginButton, formGbc);

        gbc.weighty = 1.0;
        centerPanel.add(formPanel, gbc);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createLogoLabel() {
        JLabel logoLabel = new JLabel();
        try {
            ImageIcon logoIcon = new ImageIcon("Groupe_1/src/resources/LOGO.png");
            Image img = logoIcon.getImage();
            
            // Récupérer les dimensions originales
            int originalWidth = logoIcon.getIconWidth();
            int originalHeight = logoIcon.getIconHeight();
             
            // Dimensions images
            int targetHeight = 80; // Hauteur cible
            int targetWidth = (int) ((double) targetHeight / originalHeight * originalWidth);

             // Redimensionner l'image
             Image resizedImage = img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
 
             logoLabel.setIcon(new ImageIcon(resizedImage));
             logoLabel.setPreferredSize(new Dimension(targetWidth, targetHeight));
        } catch (Exception e) {
            logoLabel.setText("ZapComics");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 36));
            logoLabel.setForeground(Color.WHITE);
        }
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        return logoLabel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField textField = new JTextField(20);
        textField.setForeground(Color.WHITE);
        textField.setBackground(new Color(30, 30, 30));
        textField.setCaretColor(Color.WHITE);
        textField.setPreferredSize(new Dimension(300, 40));
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        return textField;
    }

    private JPasswordField createPasswordField() {
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setForeground(Color.WHITE);
        passwordField.setBackground(new Color(30, 30, 30));
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        return passwordField;
    }

    private JButton createLoginButton() {
        JButton button = new JButton("Connexion");
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(229, 9, 20));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(300, 50));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        
        return button;
    }

    // Getters (restent identiques)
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