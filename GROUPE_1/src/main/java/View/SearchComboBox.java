package View;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

import java.awt.*;

public class SearchComboBox extends JComboBox<String> {

    public SearchComboBox(String[] searchOptions) {
        super(searchOptions);

        // Set basic properties
        setBackground(new Color(229, 9, 20));
        setForeground(Color.BLACK);
        setFont(new Font("Arial", Font.PLAIN, 14));

        // Custom renderer for items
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

        // Remove default button border
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton();
                button.setBackground(new Color(18, 18, 18));
                button.setBorder(BorderFactory.createEmptyBorder());
                return button;
            }
        });
    }
}

