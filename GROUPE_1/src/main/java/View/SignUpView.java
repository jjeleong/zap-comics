package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
// Class for the display the signup interface
public class SignUpView extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton signUpButton;
    private JButton backButton;

    public SignUpView() {
        setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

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

        // Form Panel
        JPanel formContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(30, 30, 30, 230));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        formContainer.setLayout(new GridBagLayout());
        formContainer.setOpaque(false);

        // Create two columns
        JPanel leftColumn = new JPanel(new GridBagLayout());
        JPanel rightColumn = new JPanel(new GridBagLayout());
        leftColumn.setOpaque(false);
        rightColumn.setOpaque(false);

        GridBagConstraints columnGbc = new GridBagConstraints();
        columnGbc.gridwidth = GridBagConstraints.REMAINDER;
        columnGbc.fill = GridBagConstraints.HORIZONTAL;
        columnGbc.insets = new Insets(5, 15, 5, 15);

        // Left column components
        leftColumn.add(createLabel("Username:"), columnGbc);
        usernameField = createTextField();
        leftColumn.add(usernameField, columnGbc);

        // Right column components
        rightColumn.add(createLabel("Password:"), columnGbc);
        passwordField = createPasswordField();
        rightColumn.add(passwordField, columnGbc);

        rightColumn.add(createLabel("Confirm Password:"), columnGbc);
        confirmPasswordField = createPasswordField();
        rightColumn.add(confirmPasswordField, columnGbc);

        // Add columns to form container
        GridBagConstraints containerGbc = new GridBagConstraints();
        containerGbc.insets = new Insets(10, 10, 10, 10);
        containerGbc.fill = GridBagConstraints.BOTH;
        
        containerGbc.gridx = 0;
        formContainer.add(leftColumn, containerGbc);
        
        containerGbc.gridx = 1;
        formContainer.add(rightColumn, containerGbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        
        backButton = createBackButton();
        signUpButton = createSignUpButton();
        
        buttonPanel.add(backButton);
        buttonPanel.add(signUpButton);

        containerGbc.gridx = 0;
        containerGbc.gridwidth = 2;
        containerGbc.gridy = 1;
        formContainer.add(buttonPanel, containerGbc);

        gbc.weighty = 1.0;
        centerPanel.add(formContainer, gbc);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel createLogoLabel() {
        JLabel logoLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                String zapText = "ZAP";
                String comicsText = "COMICS";
                Font zapFont = new Font("Arial Black", Font.BOLD, 120);
                Font comicsFont = new Font("Arial Black", Font.BOLD, 100);

                FontMetrics zapMetrics = g2d.getFontMetrics(zapFont);
                FontMetrics comicsMetrics = g2d.getFontMetrics(comicsFont);
                int leftOffset = 100;
                int centerX = leftOffset + (zapMetrics.stringWidth(zapText) / 2);
                int zapWidth = zapMetrics.stringWidth(zapText);
                int aPosition = centerX - (zapWidth / 2) + zapMetrics.stringWidth("Z");
                int adjustedComicsX = aPosition - (comicsMetrics.stringWidth("C"));

                g2d.setFont(zapFont);
                g2d.setColor(new Color(40, 40, 40));
                for (int i = 1; i <= 5; i++) {
                    g2d.drawString(zapText,
                        centerX - (zapMetrics.stringWidth(zapText) / 2) + i,
                        180 + i);
                }

                g2d.setColor(new Color(229, 9, 20));
                g2d.drawString(zapText,
                    centerX - (zapMetrics.stringWidth(zapText) / 2),
                    180);

                g2d.setFont(comicsFont);
                g2d.setColor(new Color(40, 40, 40));
                for (int i = 1; i <= 5; i++) {
                    g2d.drawString(comicsText,
                        adjustedComicsX + i,
                        260 + i);
                }

                g2d.setColor(new Color(229, 9, 20));
                g2d.drawString(comicsText,
                    adjustedComicsX,
                    260);
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 300);
            }
        };
        logoLabel.setOpaque(false);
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

    private JButton createSignUpButton() {
        JButton button = new JButton("Create an account");
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(229, 9, 20));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(300, 50));
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        return button;
    }

    private JButton createBackButton() {
        JButton button = new JButton("Back");
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(128, 128, 128));
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(300, 50));
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        return button;
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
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

    public void addBackButtonListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
}
