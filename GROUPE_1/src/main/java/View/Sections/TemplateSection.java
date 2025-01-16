package View.Sections;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import View.Utilities.CustomScrollBar;
import View.Utilities.RoundedBorder;

class TemplateSection {

    public TemplateSection() {}

    public JPanel createTemplateSection(String p_name, String p_title) {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(new RoundedBorder(new Color(64, 64, 64), 20, 2)); 
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setName(p_name);

        JLabel titleLabel = new JLabel(p_title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 20));

        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        // grille pour afficher les couvertures
        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("LastComicsGrid");

        JScrollPane scrollPane = new JScrollPane(grid,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER, 
            JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);     
    
        scrollPane.getHorizontalScrollBar().setUI(new CustomScrollBar());
        scrollPane.setPreferredSize(new Dimension(1200, 300)); 
        section.add(scrollPane);      
        scrollPane.setBorder(null);         
        scrollPane.getViewport().setBackground(new Color(18, 18, 18));


        return section;
    }
}