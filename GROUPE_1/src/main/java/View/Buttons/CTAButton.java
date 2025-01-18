package View.Buttons;

import javax.swing.*;

import java.awt.*;
// Class to create another custom button
public class CTAButton extends JButton {

    public CTAButton(String text) {
        super(text);
        setFont(new Font("Arial", Font.BOLD, 14));
        setForeground(Color.WHITE);
        setBackground(new Color(229, 9, 20));
        setBorderPainted(false);
        setFocusPainted(true);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }
}
