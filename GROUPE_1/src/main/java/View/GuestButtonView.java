package View;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class GuestButtonView extends JButton {
    
    public GuestButtonView() {
        super("Continuer en tant qu'invité");
        setupButton();
    }
    
    private void setupButton() {
        setForeground(Color.GRAY);
        setBackground(new Color(30, 30, 30));
        setFont(new Font("Arial", Font.PLAIN, 14));
        setPreferredSize(new Dimension(300, 40));
        setBorderPainted(false);
        setFocusPainted(false);
    }
}