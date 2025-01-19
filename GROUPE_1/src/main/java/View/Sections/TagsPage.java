package View.Sections;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;

import java.util.ArrayList;
import java.util.List;

public class TagsPage extends JPanel {
    private JPanel tagsFlowPanel;
    private List<String> tags;
    private List<JPanel> tagPanels;
    private JButton addButton, editButton, deleteButton;
    private JPanel selectedTagPanel;
    
    
    public TagsPage() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        tags = new ArrayList<>();
        tagPanels = new ArrayList<>();
        
        // Title
        JLabel titleLabel = new JLabel("Tags List");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Tags Panel
        tagsFlowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tagsFlowPanel.setBackground(new Color(18, 18, 18));
        
        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonsPanel.setBackground(new Color(18, 18, 18));
        
        addButton = createButton("Add Tag");
        editButton = createButton("Edit Tag");
        deleteButton = createButton("Delete Tag");
        buttonsPanel.add(addButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        
        // Add components
        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(tagsFlowPanel), BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
        
        // Add listeners
        addButton.addActionListener(e -> addTag());
        editButton.addActionListener(e -> editTag());
        deleteButton.addActionListener(e -> deleteTag());

        addInitialTags();
    }
    
    private void addInitialTags() {
        String[] initialTags = {
            "Manga", "Manhwa", "Manhua", "Graphic novel", "BD", "Comics",
            "Webtoon", "Cartoon", "Anthology series", "One-shot", "Light novel",
            "Superheroes", "Science fiction", "Fantasy", "Horror", "Comedy", "Drama",
            "Romance", "Adventure", "Detective", "Post-apocalyptic", "Mystery",
            "Steampunk", "Cyberpunk", "Espionage", "Historical", "Anti-heroes", "Villains",
            "Shonen", "Shojo", "Seinen", "Josei", "Slice of life", "Urban fantasy",
            "Batman", "Superman", "Wonder Woman", "Spider-Man", "Iron Man", "Captain America",
            "Hulk", "Thor", "Black Widow", "Doctor Strange", "Deadpool", "Wolverine",
            "Cyclops", "Jean Grey (Phoenix)", "The Joker", "Harley Quinn", "Lex Luthor",
            "Green Lantern", "Flash", "Aquaman", "Goku", "Vegeta", "Naruto Uzumaki", 
            "Sasuke", "Luffy", "Zoro", "Ichigo Kurosaki", "Edward Elric", "Saitama",
            "Light Yagami", "Levi Ackerman", "Eren Yeager", "Gon Freecss", "Killua Zoldyck",
            "Asterix", "Obelix", "Tintin", "Captain Haddock", "Lucky Luke", "The Dalton",
            "Spirou", "Fantasio", "Blake", "Mortimer", "Rorschach", "V", "The Comedian",
            "Dr. Manhattan", "Hellboy", "Sandman", "Spawn", "Judge Dredd", "Constantine",
        };
        
        for (String tag : initialTags) {
            addTagToPanel(tag);
            tags.add(tag);
        }
        revalidate();
        repaint();
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(50, 50, 50));
        button.setForeground(Color.WHITE);
        return button;
    }
    
    private void addTagToPanel(String tagText) {
        JPanel tagPanel = createTagPanel(tagText);
        tagPanels.add(tagPanel);
        tagsFlowPanel.add(tagPanel);
        tagsFlowPanel.revalidate();
        tagsFlowPanel.repaint();
    }
    
    private JPanel createTagPanel(String tagText) {
        JPanel tagPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2)) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            g2.dispose();
        }
    };
    
    tagPanel.setBackground(new Color(50, 50, 50));
    tagPanel.setOpaque(false);
    tagPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
    
    JLabel tagLabel = new JLabel(tagText);
    tagLabel.setForeground(Color.WHITE);
    tagPanel.add(tagLabel);
    
    tagPanel.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            selectTag(tagPanel);
        }
    });
    
    return tagPanel;
}

    private void selectTag(JPanel tagPanel) {
        if (selectedTagPanel != null) {
            selectedTagPanel.setBackground(new Color(50, 50, 50));
        }
        
        selectedTagPanel = tagPanel;
        tagPanel.setBackground(new Color(70, 130, 180));
        repaint(); 
    }
    
    public String getSelectedTag() {
        if (selectedTagPanel != null) {
            Component[] components = selectedTagPanel.getComponents();
            for (Component c : components) {
                if (c instanceof JLabel) {
                    return ((JLabel) c).getText();
                }
            }
        }
        return null;
    }
    
    private void addTag() {
        String newTag = JOptionPane.showInputDialog(this, "Enter new tag:");
        if (newTag != null && !newTag.trim().isEmpty()) {
            String trimmedTag = newTag.trim();
            tags.add(trimmedTag);
            addTagToPanel(trimmedTag);
        }
    }
    
    private void editTag() {
        // Show a dialog to select a tag to edit
        String[] tagsArray = tags.toArray(new String[0]);
        String selectedTag = (String) JOptionPane.showInputDialog(
            this,
            "Select tag to edit:",
            "Edit Tag",
            JOptionPane.QUESTION_MESSAGE,
            null,
            tagsArray,
            tagsArray[0]
        );
        
        if (selectedTag != null) {
            String newTag = JOptionPane.showInputDialog(this, "Edit tag:", selectedTag);
            if (newTag != null && !newTag.trim().isEmpty()) {
                int index = tags.indexOf(selectedTag);
                tags.set(index, newTag.trim());
                refreshTagsPanel();
            }
        }
    }
    
    private void deleteTag() {
        // Show a dialog to select a tag to delete
        String[] tagsArray = tags.toArray(new String[0]);
        String selectedTag = (String) JOptionPane.showInputDialog(
            this,
            "Select tag to delete:",
            "Delete Tag",
            JOptionPane.QUESTION_MESSAGE,
            null,
            tagsArray,
            tagsArray[0]
        );
        
        if (selectedTag != null) {
            if (JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this tag?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                tags.remove(selectedTag);
                refreshTagsPanel();
            }
        }
    }
    
    private void refreshTagsPanel() {
        tagsFlowPanel.removeAll();
        for (String tag : tags) {
            addTagToPanel(tag);
        }
        tagsFlowPanel.revalidate();
        tagsFlowPanel.repaint();
    }
}