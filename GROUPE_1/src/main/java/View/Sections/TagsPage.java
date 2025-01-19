package View.Sections;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import View.Buttons.Button1;

public class TagsPage extends JPanel {
    private JPanel tagsFlowPanel;
    private List<String> tags;
    private List<JPanel> tagPanels;
    private JButton addButton, deleteButton;
    private JPanel selectedTagPanel;
    
    
    public TagsPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        tags = new ArrayList<>();
        tagPanels = new ArrayList<>();
        
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();

        // Title
        JLabel titleLabel = new JLabel("Tags List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Tags Panel
        tagsFlowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tagsFlowPanel.setBackground(new Color(18, 18, 18));
        JScrollPane scrollPane = new JScrollPane(tagsFlowPanel);
        scrollPane.setPreferredSize(new Dimension(getWidth(), 150));
        scrollPane.setBorder(null);

        // Comics Panel
        JPanel comicsPanel = new JPanel(new BorderLayout());
        comicsPanel.setBackground(new Color(18, 18, 18));
        JLabel comicsLabel = new JLabel("No comics found with this tag");
        comicsLabel.setForeground(Color.WHITE);
        comicsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        comicsPanel.add(comicsLabel, BorderLayout.CENTER);
        
        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonsPanel.setBackground(new Color(18, 18, 18));
        
        addButton = new Button1("Add Tag");
        deleteButton = new Button1("Delete Tag");
        buttonsPanel.add(addButton);
        buttonsPanel.add(deleteButton);
        
        scrollPane.setPreferredSize(new Dimension(getWidth(), 80));
        scrollPane.setMinimumSize(new Dimension(200, 80));

        // Add components with GridBagLayout
        gbc.gridy = 0;  
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.insets = new Insets(2, 5, 2, 5);
        contentPanel.add(titleLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        gbc.insets = new Insets(5, 5, 0, 5);
        contentPanel.add(scrollPane, gbc);

        gbc.gridy = 2;
        gbc.weighty = 0.9; 
        gbc.fill = GridBagConstraints.BOTH;
        contentPanel.add(comicsPanel, gbc);
    
        // Add main panels to frame
        add(contentPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
        
        // Add listeners
        addButton.addActionListener(e -> addTag());
        deleteButton.addActionListener(e -> deleteTag());

        addInitialTags();
    }

    private void addTag() {
        // TODO : Add tag to database
    }
    
    private void deleteTag() {
        // TODO : Delete tag from database
    }
    
    private void addInitialTags() {
        // TODO : Get tags from database
    }  
}