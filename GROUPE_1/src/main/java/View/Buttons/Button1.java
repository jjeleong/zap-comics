package View.Buttons;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.JFrame;

// Class to create a custom rounded button 
public class Button1 extends JButton {
    private Color defaultColor;
    private Color hoverColor;
    private Color clickColor;
    private Color textColor;
    private int cornerRadius = 20;
    private boolean isPressed = false;

    public Button1() {
        this("Button1", Color.LIGHT_GRAY, Color.CYAN, Color.RED, Color.WHITE);
    }

    public Button1(String text) {
        this(text, new Color(18, 18, 18), Color.DARK_GRAY, Color.RED, Color.WHITE);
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
        setOpaque(false);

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
                isPressed = true;
                setBackground(clickColor);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                setBackground(contains(e.getPoint()) ? hoverColor : defaultColor);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color currentColor = isPressed ? clickColor : getBackground();
        g2.setColor(currentColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(getText(), getWidth() / 2 - g2.getFontMetrics().stringWidth(getText()) / 2,
                getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.DARK_GRAY);
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));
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
