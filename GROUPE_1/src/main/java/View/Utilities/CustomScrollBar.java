package View.Utilities;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

// Classe permettant d'avoir une barre de défilement personnalisée 
public class CustomScrollBar extends BasicScrollBarUI {
    @Override
    protected void configureScrollBarColors() {
        this.thumbColor = Color.GRAY; // Couleur de la poignée
        this.trackColor = Color.DARK_GRAY; // Couleur de la piste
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
