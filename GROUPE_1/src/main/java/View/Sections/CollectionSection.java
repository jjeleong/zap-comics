package View.Sections;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;

import Controller.BDD.Collection;
import Model.Issue;

public class CollectionSection {
    private List<Collection> allCollections;
    private static final String DB_URL = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    public CollectionSection() {
        this.allCollections = loadCollections();
    }

    private List<Collection> loadCollections() {
        List<Collection> collections = new ArrayList<>();
        String query = "SELECT c.id, c.name, c.user_id, cc.comic_id " +
                      "FROM collection c " +
                      "LEFT JOIN collection_comics cc ON c.id = cc.collection_id";
                      
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int userId = rs.getInt("user_id");
                List<Integer> comicIds = new ArrayList<>();
                
                // Add the current comic_id if it exists
                int comicId = rs.getInt("comic_id");
                if (!rs.wasNull()) {
                    comicIds.add(comicId);
                }
                
                // Continue reading for the same collection to get all comic_ids
                while (rs.next() && rs.getInt("id") == id) {
                    comicId = rs.getInt("comic_id");
                    if (!rs.wasNull()) {
                        comicIds.add(comicId);
                    }
                }
                rs.previous(); // Move back one row since we went one too far
                
                collections.add(new Collection(name, userId, comicIds));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return collections;
    }

    private List<Issue> getComicsFromDatabase(List<Integer> comicIds) {
        if (comicIds == null || comicIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Issue> comics = new ArrayList<>();
        String query = "SELECT id, title, image_url FROM comics WHERE id IN (" + 
                      String.join(",", comicIds.stream().map(String::valueOf).toArray(String[]::new)) + ")";
                      
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
    
            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String title = rs.getString("title");
                String imageUrl = rs.getString("image_url");
                comics.add(new Issue(id, title, imageUrl, "", null, 0, ""));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comics;
    }

    public JPanel createCollectionSection() {
        JPanel section = new JPanel();
        section.setBackground(new Color(18, 18, 18));
        section.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(Color.DARK_GRAY, 20, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setPreferredSize(new Dimension(1200, 400));
        section.setName("CollectionSection");

        JLabel titleLabel = new JLabel("My collection");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        section.add(titleLabel);
        section.add(Box.createVerticalStrut(20));

        JPanel grid = new JPanel(new GridLayout(1, 10, 10, 0));
        grid.setBackground(new Color(18, 18, 18));
        grid.setName("CollectionGrid");

        List<Issue> collectionComics = getCollectionComics();

        for (Issue comic : collectionComics) {
            JPanel coverPanel = createCoverPanel(comic.getImageUrl());
            grid.add(coverPanel);
        }

        section.add(grid);
        return section;
    }

        // Méthode pour récupérer la collection "My Collection"
        private Collection getMyCollection() {
            for (Collection collection : allCollections) {
                if (collection.getName().equals("My Collection")) {
                    return collection;
                }
            }
            return null;
        }

    //Synchonisation de la collection par défaut
    public void updateMyCollectionSection(JPanel section) {
        Collection myCollection = getMyCollection();
        List<Issue> issues = myCollection != null ? getComicsFromDatabase(myCollection.getComicIds()) : new ArrayList<>();
        section.removeAll();

        for (Issue issue : issues) {
            JPanel coverPanel = createCoverPanel(issue.getImageUrl());
            section.add(coverPanel);
        }

        section.revalidate();
        section.repaint();
    }


    private JPanel createCoverPanel(String imagePath) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 18));
        panel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(Color.DARK_GRAY, 15, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ImageIcon coverIcon = new ImageIcon(imagePath);
        Image scaledImage = coverIcon.getImage().getScaledInstance(150, 225, Image.SCALE_SMOOTH);
        JLabel coverLabel = new JLabel(new ImageIcon(scaledImage));

        panel.add(coverLabel);
        return panel;
    }

    private List<Issue> getCollectionComics() {
        Collection myCollection = getMyCollection();
    if (myCollection == null) {
        return new ArrayList<>();
    }
    return getComicsFromDatabase(myCollection.getComicIds());
    }

    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;

        public RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2, width - thickness, height - thickness, radius, radius);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + radius / 2, thickness + radius / 2, thickness + radius / 2, thickness + radius / 2);
        }

        @Override
        public boolean isBorderOpaque() {
        return false;
    }
}
}