package View;

import javax.swing.*;
import java.awt.*;

public class SignUpView extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton signUpButton;
    private JButton backButton;

    public SignUpView() {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);

        //Sign Up Form
        JLabel usernameLabel = new JLabel("Username:");
        formPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        //Password Field
        JLabel passwordLabel = new JLabel("Password:");
        formPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // Password Confirmation Field
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        formPanel.add(confirmPasswordLabel, gbc);

        confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        signUpButton = new JButton("Create Account");
        formPanel.add(signUpButton, gbc);

        backButton = new JButton("Back");
        formPanel.add(backButton, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    public JTextField getUsernameField() {
        return usernameField;
    }

    public JPasswordField getPasswordField() {
        return passwordField;
    }

    public JPasswordField getConfirmPasswordField() {
        return confirmPasswordField;
    }

    public JButton getSignUpButton() {
        return signUpButton;
    }

    public JButton getBackButton() {
        return backButton;
    }
}
