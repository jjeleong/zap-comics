package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSplitPaneDivider;

import Controller.BDD.ComicDAO;
import Controller.UserController;
import Model.BDD.Collection;
import Model.Issue;
import View.Buttons.Button1;
import View.Utilities.CustomScrollBar;
import View.Utilities.IssueDialog;
import View.Utilities.RoundedBorder;
import View.Utilities.RoundedPanel;

public class CollectionView extends JPanel {

    private JPanel headerPanel;
    private JPanel contentPanel;
    private JPanel collectionListPanel;
    private JPanel selectedCollectionPanel;
    private Button1 modifyButton;
    private Button1 newButton;
    private List<String> collections;
    // private List<JPanel> comicPanels;
    private String selectedCollection;

    // Multithreading
    private ExecutorService currentExecutor;
    private volatile boolean isLoadingCancelled = false;
    private String currentlyLoadingCollection = null;

    
    public CollectionView() {
        setBackground(new Color(18, 18, 18));
        setLayout(new BorderLayout());

        collections = new ArrayList<>();
        // comicPanels = new ArrayList<>();

        // Create a parent panel with padding
        JPanel paddedPanel = new JPanel(new BorderLayout());
        paddedPanel.setBackground(new Color(18, 18, 18));
        paddedPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20)); 

        // Create contentPanel
        createContentPanel();

        // Add contentPanel inside the paddedPanel
        paddedPanel.add(contentPanel, BorderLayout.CENTER);

        // Add the paddedPanel to the main panel
        add(paddedPanel, BorderLayout.CENTER);

        // Retrieve user collections
        int userId = UserController.getInstance().getUserId();
        Connection conn = UserController.getInstance().getConnection();

        List<Integer> userCollectionIds = UserController.getCollectionIdsForUser(conn, userId);

        if (userCollectionIds.isEmpty()) {
            addCollection("My Collection");
        } else {
            for (Integer collectionId : userCollectionIds) {
                String collectionName = Collection.getCollectionNameById(conn, collectionId);
                if (collectionName != null) {
                    addCollection(collectionName);
                }
            }
        }
    }


    private JPanel createContentPanel() {
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(18, 18, 18));
        contentPanel.setBorder(BorderFactory.createEmptyBorder()); 

        headerPanel = createHeaderPanel();

        collectionListPanel = new JPanel();
        collectionListPanel.setLayout(new BoxLayout(collectionListPanel, BoxLayout.Y_AXIS));
        collectionListPanel.setBackground(new Color(18, 18, 18));	   
	    RoundedBorder roundedBorder = new RoundedBorder(new Color(50, 50, 50), 20, 4);    
	    EmptyBorder paddingBorder = new EmptyBorder(0, 10, 10, 10); 	   
	    collectionListPanel.setBorder(new CompoundBorder(roundedBorder, paddingBorder));
      

        selectedCollectionPanel = new JPanel(new BorderLayout());
        selectedCollectionPanel.setBackground(new Color(18, 18, 18));
        selectedCollectionPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // Scroll pane for the collection list
        JScrollPane selectedScrollPanel = new JScrollPane(selectedCollectionPanel);
        selectedScrollPanel.getVerticalScrollBar().setUI(new CustomScrollBar());
        selectedScrollPanel.setBorder(null);

        // Created the split pane to separate the collection list and the content
        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            collectionListPanel,
            selectedScrollPanel
        );

        splitPane.setDividerLocation(200);
        splitPane.setDividerSize(0);
        splitPane.setBackground(new Color(18, 18, 18));
        splitPane.setBorder(BorderFactory.createEmptyBorder()); 
      
        
     // Created the split pane to separate the collection list and the content   ;
        splitPane.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(new Color(18, 18, 18)); 
                        g.fillRect(0, 0, getWidth(), getHeight());
                        super.paint(g);
                    }
                };
            }
        });   


        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(splitPane, BorderLayout.CENTER);

        add(contentPanel);
        return contentPanel;
    }


    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 18, 18));


        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(18, 18, 18));

        newButton = new Button1("New");
        //modifyButton = new Button1("Modify");

        newButton.addActionListener(e -> promptForCollection());
        // modifyButton.addActionListener(e -> toggleEditMode());

        buttonsPanel.add(newButton);
        //buttonsPanel.add(modifyButton);    
        header.add(buttonsPanel, BorderLayout.EAST);

        return header;
    }

    private void promptForCollection() {
        String collectionName = JOptionPane.showInputDialog(
                this,
                "Enter collection name:",
                "New Collection",
                JOptionPane.PLAIN_MESSAGE
        );

        if (collectionName != null && !collectionName.trim().isEmpty()) {
            int currentUserId = UserController.getInstance().getUserId();
            Collection newCollection = new Collection(collectionName.trim(), currentUserId, new ArrayList<>());
            newCollection.addCollection();
            UserController.getInstance().refreshCollections();
            addCollection(collectionName.trim());
        }
    }

    public void addCollection(String collectionName) {
        if (!collections.contains(collectionName)) {
            collections.add(collectionName);

            //Panel containing the collection and the "Delete" button           
            RoundedPanel collectionPanel = new RoundedPanel(20, new Color(50, 50, 50));
            collectionPanel.setLayout(new BorderLayout());
            collectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); 
            collectionPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); 


            // Create the collection button
            JButton collectionButton = new JButton(collectionName);
            collectionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            collectionButton.setBackground(new Color(50,50,50));
            collectionButton.setFont(new Font("Arial", Font.BOLD, 16));
            collectionButton.setForeground(Color.WHITE);
            collectionButton.setBorderPainted(false);
            collectionButton.setFocusPainted(false);         

            //Action when clicking on a collection
            collectionButton.addActionListener(e -> {
                try {
                    selectCollection(collectionName, false);
                } catch (SQLException e1) {
                    System.err.println("Error while selecting collection: " + e1.getMessage());
                }
            });

            // "Delete" button
            if (!collectionName.equals("Ma collection")) {
                JButton deleteButton = new JButton("X");
                deleteButton.setBackground(new Color(255, 69, 58));
                deleteButton.setForeground(Color.WHITE);
                deleteButton.setFocusPainted(false);
                deleteButton.setBorderPainted(false);
                deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
                deleteButton.setPreferredSize(new Dimension(25, 25));
                deleteButton.setMargin(new Insets(0, 0, 0, 0));
                // Action to delete the collection
                deleteButton.addActionListener(e -> deleteCollection(collectionName, collectionPanel));
                collectionPanel.add(deleteButton, BorderLayout.EAST);
            }

            collectionPanel.add(collectionButton, BorderLayout.CENTER);

            collectionListPanel.add(Box.createVerticalStrut(10));
            collectionListPanel.add(collectionPanel);

            // Select the new collection
            //selectCollection(collectionName);
            revalidate();
            repaint();
        }
    }

    private void deleteCollection(String collectionName, JPanel collectionPanel) {
        // Vérifier si la collection est "My Collection"
        if (collectionName.equals("My Collection")) {
            JOptionPane.showMessageDialog(this, "The collection \"My Collection\" cannot be deleted.", "Error", JOptionPane.ERROR_MESSAGE);
            return;  // Sortir de la méthode si "My Collection" est sélectionnée
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the collection \"" + collectionName + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            // Retrieve current user ID
            UserController currentUser = UserController.getInstance();
            int userId = currentUser.getUserId();

            // Retrieve collection ID
            int collectionId = Collection.getCollectionId(collectionName, userId);

            if (collectionId == -1) {
                JOptionPane.showMessageDialog(this, "Collection not found in the database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Delete comics related to the collection
                Connection conn = currentUser.getConnection();
                String deleteCollectionComicsQuery = "DELETE FROM collection_comics WHERE collection_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteCollectionComicsQuery)) {
                    stmt.setInt(1, collectionId);
                    stmt.executeUpdate();
                }

                // Delete the collection itself
                String deleteCollectionQuery = "DELETE FROM collection WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteCollectionQuery)) {
                    stmt.setInt(1, collectionId);
                    stmt.executeUpdate();
                }

                // Remove collection from UI
                collections.remove(collectionName);
                collectionListPanel.remove(collectionPanel);

                // If the deleted collection is the selected collection
                if (collectionName.equals(selectedCollection)) {
                    selectedCollection = null;
                    selectedCollectionPanel.removeAll();
                    JLabel defaultLabel = new JLabel("No collection selected");
                    defaultLabel.setForeground(Color.WHITE);
                    defaultLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    selectedCollectionPanel.add(defaultLabel, BorderLayout.CENTER);
                }

                // Refresh user's collection list
                UserController.getInstance().refreshCollections();

                revalidate();
                repaint();

                JOptionPane.showMessageDialog(this, "Collection deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "An error occurred while deleting the collection: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                System.err.println("Error while deleting collection: " + e.getMessage());
            }
        }
    }

    public void selectCollection(String collectionName, boolean isDeleteRefresh) throws SQLException {
        // Cancel any ongoing loading
        if (currentExecutor != null && !currentExecutor.isShutdown()) {
            isLoadingCancelled = true;
            currentExecutor.shutdownNow();
        }
        
        isLoadingCancelled = false;
        currentlyLoadingCollection = collectionName;
        selectedCollection = collectionName;
        selectedCollectionPanel.removeAll();
    
        // Title of the collection
        JLabel collectionTitle = new JLabel(collectionName);
        collectionTitle.setFont(new Font("Arial", Font.BOLD, 20));
        collectionTitle.setForeground(Color.WHITE);
        collectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
    
        // Only show loading indicator if not refreshing after delete
        if (!isDeleteRefresh) {
            JPanel loadingPanel = new JPanel(new GridBagLayout());
            loadingPanel.setBackground(new Color(18, 18, 18));
            JLabel loadingLabel = new JLabel("Loading comics...");
            loadingLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            loadingLabel.setForeground(Color.WHITE);
            loadingPanel.add(loadingLabel);
            selectedCollectionPanel.add(loadingPanel, BorderLayout.CENTER);
            selectedCollectionPanel.revalidate();
            selectedCollectionPanel.repaint();
        }

        new SwingWorker<List<Issue>, Boolean>() {
            @Override
            protected List<Issue> doInBackground() throws Exception {
                if (isLoadingCancelled) return new ArrayList<>();
                
                int userId = UserController.getInstance().getUserId();
                int collectionId = Collection.getCollectionId(collectionName, userId);
                Connection conn = UserController.getInstance().getConnection();
                List<Issue> comics = ComicDAO.getComicsByCollection(conn, collectionId);
                
                if (comics.isEmpty()) {
                    publish(true);
                }
                return comics;
            }

            @Override
            protected void process(List<Boolean> chunks) {
                if (isLoadingCancelled) return;
                if (!chunks.isEmpty() && chunks.get(0)) {
                    showEmptyCollectionMessage();
                }
            }

            private void showEmptyCollectionMessage() {
                selectedCollectionPanel.removeAll();
                JPanel emptyPanel = new JPanel(new GridBagLayout());
                emptyPanel.setBackground(new Color(18, 18, 18));
                JLabel emptyLabel = new JLabel("The collection is empty");
                emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
                emptyLabel.setForeground(Color.WHITE);
                emptyPanel.add(emptyLabel);
                selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
                selectedCollectionPanel.add(emptyPanel, BorderLayout.CENTER);
                selectedCollectionPanel.revalidate();
                selectedCollectionPanel.repaint();
            }

            @Override
            protected void done() {
                if (isLoadingCancelled) return;
                
                try {
                    List<Issue> collectionComics = get();
                    if (!collectionName.equals(currentlyLoadingCollection)) return;

                    if (collectionComics.isEmpty()) {
                        showEmptyCollectionMessage();
                    } else {
                        loadComicThumbnails(collectionComics, collectionName);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showErrorMessage("Error loading comics: " + e.getMessage());
                }
            }

            private void loadComicThumbnails(List<Issue> collectionComics, String collectionName) {
                JPanel comicsGrid = new JPanel(new GridLayout(0, 4, 10, 10));
                comicsGrid.setBackground(new Color(18, 18, 18));

                currentExecutor = Executors.newFixedThreadPool(
                    Math.min(collectionComics.size(), Runtime.getRuntime().availableProcessors())
                );

                List<CompletableFuture<JPanel>> futures = collectionComics.stream()
                    .map(comic -> CompletableFuture.supplyAsync(() -> {
                        if (isLoadingCancelled) return null;
                        try {
                            JPanel comicPanel = comic.createThumbnailCollection(null, collectionName);
                            if (comicPanel != null) {
                                comicPanel.addMouseListener(createComicClickListener(comic));
                            }
                            return comicPanel;
                        } catch (Exception e) {
                            e.printStackTrace();
                            return null;
                        }
                    }, currentExecutor))
                    .collect(Collectors.toList());

                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .orTimeout(30, TimeUnit.SECONDS)
                    .thenAccept(v -> {
                        if (!isLoadingCancelled) {
                            futures.stream()
                                .map(CompletableFuture::join)
                                .filter(panel -> panel != null)
                                .forEach(comicsGrid::add);
                            
                            SwingUtilities.invokeLater(() -> {
                                if (!isLoadingCancelled) {
                                    selectedCollectionPanel.removeAll();
                                    selectedCollectionPanel.add(collectionTitle, BorderLayout.NORTH);
                                    JScrollPane scrollPane = new JScrollPane(comicsGrid);
                                    scrollPane.setBorder(null);
                                    scrollPane.getViewport().setBackground(new Color(18, 18, 18));
                                    scrollPane.getVerticalScrollBar().setUI(new CustomScrollBar());
                                    selectedCollectionPanel.add(scrollPane, BorderLayout.CENTER);
                                    selectedCollectionPanel.revalidate();
                                    selectedCollectionPanel.repaint();
                                }
                            });
                        }
                    })
                    .exceptionally(throwable -> {
                        showErrorMessage("Error loading thumbnails: " + throwable.getMessage());
                        return null;
                    });
                
                currentExecutor.shutdown();
            }

            private MouseAdapter createComicClickListener(Issue comic) {
                return new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        IssueDialog issueDialog = new IssueDialog(null, 
                            UserController.getInstance().getUserId());
                        issueDialog.showIssueDetailsInDialog(comic);
                    }
                };
            }

            private void showErrorMessage(String message) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(selectedCollectionPanel, 
                        message,
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                });
            }
        }.execute();
    }


    public class WrapLayout extends FlowLayout {

        public WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, false);
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getWidth();
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + hgap * 2;
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int nmembers = target.getComponentCount();
                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth) {
                            addRow(dim, rowWidth, rowHeight);
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth > 0) {
                            rowWidth += hgap;
                        }
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                addRow(dim, rowWidth, rowHeight);
                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }

    public void clearCollections() {
        collections.clear();
        collectionListPanel.removeAll();
        selectedCollectionPanel.removeAll();
        selectedCollection = null;
    }

    public Button1 getAddButton() {
        return newButton;
    }

    public Button1 getModifyButton() {
        return modifyButton;
    }

    public String getSelectedCollection() {
        return this.selectedCollection;
    }

}
