package View.Utilities;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class SearchComboBox extends JComboBox<String> {

    public SearchComboBox(String[] searchOptions) {
        super(searchOptions);
      
        //setBackground(new Color(229, 9, 20));
        setBackground(Color.WHITE);
        setForeground(Color.BLACK);
  

        setFont(new Font("Arial", Font.PLAIN, 14));
     
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                setBackground(isSelected ? new Color(229, 9, 20) : new Color(18, 18, 18));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                return this;
            }
        });

        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    public void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int width = getWidth();
                        int height = getHeight();
                        g2.setColor(Color.WHITE);
                        int[] xPoints = {width / 2 - 5, width / 2 + 5, width / 2};
                        int[] yPoints = {height / 2 - 2, height / 2 - 2, height / 2 + 5};
                        g2.fillPolygon(xPoints, yPoints, 3);
                        g2.dispose();
                    }
                };

                button.setBackground(new Color(18, 18, 18));
                button.setBorder(BorderFactory.createEmptyBorder());
                return button;
            }
        });
    }
}
