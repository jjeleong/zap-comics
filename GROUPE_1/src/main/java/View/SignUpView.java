package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class SignUpView extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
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
                    0, 0, new Color(0, 0, 0),
                    0, getHeight(), new Color(10, 10, 10)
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
        JPanel formPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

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

        JLabel emailLabel = createLabel("Email:");
        formPanel.add(emailLabel, gbc);

        emailField = createTextField();
        formPanel.add(emailField, gbc);

        //Sign Up Form
        JLabel usernameLabel = createLabel("Username:");
        formPanel.add(usernameLabel, gbc);

        usernameField = createTextField();
        formPanel.add(usernameField, gbc);

        //Password Field
        JLabel passwordLabel = createLabel("Password:");
        formPanel.add(passwordLabel, gbc);

        passwordField = createPasswordField();
        formPanel.add(passwordField, gbc);

        // Password Confirmation Field
        JLabel confirmPasswordLabel = createLabel("Confirm Password:");
        formPanel.add(confirmPasswordLabel, gbc);

        confirmPasswordField = createPasswordField();
        formPanel.add(confirmPasswordField, gbc);

        signUpButton = createSignUpButton();
        formPanel.add(signUpButton, formGbc);

        backButton = createBackButton();
        formPanel.add(backButton, formGbc);

        gbc.weighty = 1.0;
        centerPanel.add(formPanel, gbc);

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

    public JTextField getEmailField() {
        return emailField;
    }
}
