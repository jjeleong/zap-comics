package View.Utilities;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.border.LineBorder;


public class TagsPanel extends JPanel {

    private List<String> currentTags;
    private List<String> existingTags;
    private JPanel tagsPanel;
    private JButton addTagButton;

    public TagsPanel(List<String> currentTags, List<String> existingTags) {
        this.currentTags = currentTags;
        this.existingTags = existingTags;
        setupUI();
        initializeTags();
        updateTagsPanel();
    }

    private void setupUI() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        JLabel tagsHeader = new JLabel("Tags:");
        tagsHeader.setForeground(Color.WHITE);
        tagsHeader.setFont(new Font("Arial", Font.BOLD, 14));
        tagsHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        add(tagsHeader, BorderLayout.NORTH);

        tagsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        tagsPanel.setBackground(Color.BLACK);

        updateTagsPanel();

        add(tagsPanel, BorderLayout.CENTER);
    }

    private void initializeTags() {
        currentTags.add("Action");
        currentTags.add("Adventure");

        existingTags.add("Superhero");
        existingTags.add("Fantasy");
        existingTags.add("Adventure");
        existingTags.add("Action");
        existingTags.add("Marvel");
        existingTags.add("DC");
    }

    private JPanel createTagLabel(String tag) {
        JPanel tagPanel = new JPanel();
        tagPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
        tagPanel.setBackground(new Color(45, 45, 45));
        tagPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 70), 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));

        JLabel tagLabel = new JLabel(tag);
        tagLabel.setForeground(Color.WHITE);
        tagLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        tagPanel.add(tagLabel);
        return tagPanel;
    }

    private void updateTagsPanel() {
        tagsPanel.removeAll();

        // Add all current tags
        for (String tag : currentTags) {
            JPanel tagBox = createTagLabel(tag);
            tagsPanel.add(tagBox);
        }

        JButton addTagButton = createAddTagButton();
        tagsPanel.add(addTagButton);

        // Revalidate and repaint after changes
        tagsPanel.revalidate();
        tagsPanel.repaint();
    }

    private JButton createAddTagButton() {
        JButton addButton = new JButton("+");
        addButton.setPreferredSize(new Dimension(30, 30));
        addButton.setBackground(new Color(45, 45, 45));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorder(new LineBorder(new Color(70, 70, 70), 1, true));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        addButton.addActionListener(e -> showTagSelectionPopup());
        return addButton;
    }

    private void showTagSelectionPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(Color.DARK_GRAY);

        JTextField searchField = new JTextField(15);
        searchField.setBackground(Color.DARK_GRAY);
        searchField.setForeground(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 70, 70), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBackground(Color.DARK_GRAY);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton createButton = new JButton("Create New Tag");
        createButton.setBackground(new Color(70, 130, 180));
        createButton.setForeground(Color.WHITE);
        createButton.setFocusPainted(false);
        createButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        createButton.setVisible(false);
        createButton.addActionListener(e -> {
            String newTag = searchField.getText().trim();
            if (!newTag.isEmpty() && !currentTags.contains(newTag)) {
                currentTags.add(newTag);
                updateTagsPanel();
                popup.setVisible(false);
            }
        });
        searchPanel.add(createButton, BorderLayout.SOUTH);

        popup.add(searchPanel);
        popup.addSeparator();

        for (String tag : existingTags) {
            JMenuItem item = new JMenuItem(tag);
            item.setBackground(Color.DARK_GRAY);
            item.setForeground(Color.WHITE);

            item.addActionListener(e -> {
                if (!currentTags.contains(tag)) {
                    currentTags.add(tag);
                    updateTagsPanel();
                }
                popup.setVisible(false);
            });

            popup.add(item);
        }

        searchField.addActionListener(e -> updatePopupMenu(popup, searchField, createButton));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            private void update() {
                updatePopupMenu(popup, searchField, createButton);
            }
        });

        popup.show(this, 0, 0);
    }

    private void updatePopupMenu(JPopupMenu popup, JTextField searchField, JButton createButton) {
        String query = searchField.getText().toLowerCase();
        for (Component comp : popup.getComponents()) {
            if (comp instanceof JMenuItem) {
                JMenuItem item = (JMenuItem) comp;
                item.setVisible(item.getText().toLowerCase().contains(query));
            }
        }
        createButton.setVisible(query.length() > 0);
    }
}

