package View.Buttons;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JFrame;

// Classe permettant de personnaliser le bouton originel JButton

public class Button1 extends JButton {
    private Color defaultColor;
    private Color hoverColor;
    private Color clickColor;
    private Color textColor;


    public Button1() {
        this("Button1", Color.LIGHT_GRAY, Color.CYAN, Color.RED, Color.WHITE);
    }

    
    public Button1(String text) {
        this(text, Color.BLACK, Color.DARK_GRAY, Color.RED, Color.WHITE);
    }

    
    public Button1(String text, Color defaultColor, Color hoverColor, Color clickColor) {
        this(text, defaultColor, hoverColor, clickColor, Color.WHITE);
    }

   
    public Button1(String text, Color defaultColor, Color hoverColor, Color clickColor, Color textColor) {
        super(text);
        this.defaultColor = defaultColor;
        this.hoverColor = hoverColor;
        this.clickColor = clickColor;
        this.textColor = textColor;


        setBackground(defaultColor);
        setForeground(textColor); 
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);

       
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor); 
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(defaultColor); 
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(clickColor); 
            }

            @Override
            public void mouseReleased(MouseEvent e) {
               
                if (contains(e.getPoint())) {
                    setBackground(hoverColor);
                } else {
                    setBackground(defaultColor);
                }
            }
        });
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Button1 Example");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 200);
        frame.setLayout(new FlowLayout());

   
        Button1 defaultButton = new Button1();

        Button1 textOnlyButton = new Button1("Bouton simple");

        
        Button1 customButton = new Button1(
                "Custom Button",
                Color.WHITE,
                Color.ORANGE,
                Color.RED,
                Color.BLACK 
        );

      
        frame.add(defaultButton);
        frame.add(textOnlyButton);
        frame.add(customButton);
    
        frame.setVisible(true);
    }
}
