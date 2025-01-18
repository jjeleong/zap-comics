package View.Utilities;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

// Class to create a custum scroll bar 
public class CustomScrollBar extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
        this.thumbColor = Color.GRAY; // Color of the handle
        this.trackColor = Color.DARK_GRAY; // Color of the track
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createCustomButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createCustomButton();
    }

    private JButton createCustomButton() {
        JButton button = new JButton();
        button.setBackground(Color.DARK_GRAY);
        button.setBorder(BorderFactory.createEmptyBorder()); 
        return button;
    }
}
