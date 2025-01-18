package View.Utilities;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicComboBoxUI;
// Class to create a custom combo box 
public class ComboBoxPerso {

    private JComboBox<String> searchTypeComboBox;

    public JComboBox<String> createComboBox(String[] searchOptions) {
        searchTypeComboBox = new JComboBox<>(searchOptions);
        searchTypeComboBox.setBackground(Color.BLACK);
        searchTypeComboBox.setForeground(Color.BLACK);
        searchTypeComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        searchTypeComboBox.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        searchTypeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(229, 9, 20) : Color.BLACK);
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });

        searchTypeComboBox.setUI(new BasicComboBoxUI() {
        	@Override
        	protected JButton createArrowButton() {
        	    return new JButton() {
        	        @Override
        	        public void paintComponent(Graphics g) {
        	            super.paintComponent(g);

        	            // Draw the background
        	            g.setColor(Color.BLACK);
        	            g.fillRect(0, 0, getWidth(), getHeight());

        	            // Draw the arrow 
        	            g.setColor(Color.GRAY);
        	            int[] xPoints = {getWidth() / 2 - 5, getWidth() / 2 + 5, getWidth() / 2};
        	            int[] yPoints = {getHeight() / 2 - 3, getHeight() / 2 - 3, getHeight() / 2 + 3};
        	            g.fillPolygon(xPoints, yPoints, 3);
        	        }

        	        @Override
        	        public Dimension getPreferredSize() {
        	            return new Dimension(20, 20); 
        	        }
        	    };
        	}

        });

        return searchTypeComboBox;
    }
    
    public JComboBox<String> getSearchTypeComboBox() {
        return searchTypeComboBox;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ComboBox Personnalisée");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 200);
            frame.setLayout(new FlowLayout());

            String[] options = {"Option 1", "Option 2", "Option 3"};
            ComboBoxPerso customComboBox = new ComboBoxPerso();
            JComboBox<String> comboBox = customComboBox.createComboBox(options);

            frame.add(comboBox);
            frame.setVisible(true);
        });
    }
}
