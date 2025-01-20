package Controller;

import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import Model.Api;
import Model.CharacterIssuesResult;
import Model.ComicCharacter;
import Model.Issue;
import Model.SearchModel;
import View.CollectionView;
import View.LoginView;
import View.MainView;
import View.Sections.LastComicsSection;
import View.Sections.RecommendedSection;
import View.Utilities.IssueDialog;

// Main class to handle user actions
 
public class MainController {

    // private SearchModel model;
    private final MainView view;
    private final Api api;
    private UserController userController;
    private final ExecutorService executor = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors() * 2, 4));
    private LoginView loginView;
    private final LoginApp loginApp;

    public MainController(SearchModel model, MainView view, LoginApp loginApp) {
        // this.model = model;
        this.view = view;
        this.api = new Api();
        this.loginView = view.getLoginView();
        this.loginApp = loginApp;
        this.view.getLoginView().getSignUpButton().addActionListener(e -> showSignUpPage());
        this.view.getSignUpView().addBackButtonListener(e -> showLoginPage());
        this.userController = UserController.getInstance(view);

        // Listeners for the search, navigation, collection and logout buttons
        this.view.getSearchButton().addActionListener((ActionEvent e) -> {
            handleSearch();
        });

        this.view.getHomeButton().addActionListener((ActionEvent e) -> {
            view.showPage("HomePage");
        });

        this.view.getTagsButton().addActionListener((ActionEvent e) -> {
            view.showPage("TagsPage");
        });

        this.view.getCollectionButton().addActionListener((ActionEvent e) -> {
            // Show loading indicator immediately
            view.showPage("MyCollectionPage");
            
            // Run heavy operations in background
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    userController.getConnection();
                    return null;
                }
                
                @Override
                protected void done() {
                    CollectionView collectionPage = view.getCollectionPage();
                    userController.refreshCollectionPage();
                    
                    // Always refresh the collection when button is clicked
                    try {
                        String currentCollection = collectionPage.getSelectedCollection();
                        if (currentCollection == null) {
                            currentCollection = "My Collection";
                        }
                        collectionPage.selectCollection(currentCollection, false);
                    } catch (SQLException e1) {
                        System.err.println("Error selecting collection: " + e1.getMessage());
                    }
                }
            }.execute();
        });

        this.view.getLogoutButton().addActionListener((ActionEvent e) -> {
            UserController.getInstance().logout();
            loginView.resetFields();
            view.showPage("LoginPage");
        });

        // Add an ActionListener to the "READ NOW" button
        this.view.getMarvelBannerSection().getReadNowButton().addActionListener((ActionEvent e) -> {
            handleReadNow("31450");
        });

        // Load the latest comics when the controller is initialized
        loadLatestComics();
        handleSearchWithFilters("Batman", "Infinity War", "Avengers", 10);
    }

    private void handleSearch() {
        String searchText = view.getSearchText();
        String searchType = (String) view.getSearchTypeComboBox().getSelectedItem();

        if (searchText == null || searchText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Please enter a search term.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Show loading page before starting search
        SwingUtilities.invokeLater(() -> view.showLoadingPage());
        view.showPage("SearchResultsPage");

        executor.submit(() -> {
            try {
                CharacterIssuesResult result = null;

                switch (searchType) {
                    case "Character" -> {
                        result = api.searchByCharacter(searchText, 20).get();
                        if (result != null && result.getIssues() != null) {
                            api.addImageUrlsToIssues(result.getIssues()).get();
                        }
                    }
                    case "Title" -> {
                        List<Issue> issues = api.searchByTitle(searchText, 20).get();
                        result = new CharacterIssuesResult(null, issues);
                } 
            }

                final ComicCharacter character;
                final List<Issue> issues;
                if (result != null) {
                    character = result.getCharacter();
                    issues = result.getIssues();
                } else {
                    character = null;
                    issues = null;
                }

                // Show results once loaded
                SwingUtilities.invokeLater(() -> {
                    view.updateSearchResults(searchText, issues, character, this);
                    view.showPage("SearchResultsPage");
                });

            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        view,
                        "Error during API request: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                ));
            }
        });
    }

    // Handles the display of the information of one comic in particular
    public void handleIssueDetails(String issueId) {
        executor.submit(() -> {
            try {
                // Query to retrieve issue details by ID
                Issue issueDetails = api.searchIssueById(issueId);

                if (issueDetails != null) {
                    // Call a method in the view to display details
                    IssueDialog issueDialog = new IssueDialog(this, getCurrentUserId());
                    issueDialog.showIssueDetailsInDialog(issueDetails);
                } else {
                    JOptionPane.showMessageDialog(view, "Issue details not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view, "Error fetching issue details: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void handleNextIssue(String currentIssueId) {
        executor.submit(() -> {
            try {
                // Retrieve the current issue from its ID
                Issue currentIssue = api.searchIssueById(currentIssueId);

                if (currentIssue == null) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(view, "Issue not found.", "Error", JOptionPane.ERROR_MESSAGE));
                    return;
                }

                // Call the getNextIssueInVolume() method to get the next issue
                CompletableFuture<Issue> nextIssueFuture = api.getNextIssueInVolume(currentIssue);
                nextIssueFuture.thenAccept(nextIssue -> {
                    if (nextIssue != null) {
                        // Show the next issue in a dialog
                        SwingUtilities.invokeLater(() -> {
                            IssueDialog issueDialog = new IssueDialog(this, getCurrentUserId());
                            issueDialog.showIssueDetailsInDialog(nextIssue);
                        });
                    }
                }).exceptionally(e -> {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(view, "Error loading next issue: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
                    return null;
                });

            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(view, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    private void handleReadNow(String issueId) {
        executor.submit(() -> {
            try {
                // Check if the ID is valid
                if (issueId == null || issueId.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "No issue ID provided.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Call the API to get comic details via its ID
                Issue issueDetails = api.searchIssueById(issueId);
                if (issueDetails != null) {
                    // Show details in view
                    IssueDialog issueDialog = new IssueDialog(this, getCurrentUserId());
                    issueDialog.showIssueDetailsInDialog(issueDetails);
                } else {
                    JOptionPane.showMessageDialog(view, "Issue details not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view, "Error fetching issue details: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Loads the latest comics and updates the LastComicsSection in the view.
     */
    public void loadLatestComics() {
        List<Issue> latestComics = new ArrayList<>();

        // Fetch the latest comics using the API
        try {
            latestComics = api.getLatestComics(10);
        } catch (Exception e) {
            System.err.println("Error fetching latest comics: " + e.getMessage());
            JOptionPane.showMessageDialog(view, "Failed to load the latest comics.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Update the view (LastComicsSection) with the fetched comics
        updateLastComicsSection(latestComics);
    }

    //Updates the LastComicsSection with the fetched comics
    private void updateLastComicsSection(List<Issue> latestComics) {
        // Find the LastComicsSection in the view and update it with the new comics
        LastComicsSection lastComicsSection = view.getLastComicsSection();
        if (lastComicsSection != null) {
            lastComicsSection.update(latestComics, view.getMainPanel(), this);

        } else {
            JOptionPane.showMessageDialog(view, "Last Comics section not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleSearchWithFilters(String character, String story_arc, String team, int limit) {
        executor.submit(() -> {
            try {
                // Fetch recommended comics based on filters
                List<Issue> recommendedComics = api.searchWithFilters(character, story_arc, team, 3).get();

                if (recommendedComics != null && !recommendedComics.isEmpty()) {
                    // Update the RecommendedSection in the view
                    SwingUtilities.invokeLater(() -> {
                        RecommendedSection recommendedSection = view.getRecommendedSection();
                        if (recommendedSection != null) {
                            recommendedSection.update(recommendedComics, view.getMainPanel(), this);
                        } else {
                            JOptionPane.showMessageDialog(view, "Recommended section not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                } else {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                            view, "No recommended comics found for the given filters.", "Information", JOptionPane.INFORMATION_MESSAGE));
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        view, "Error fetching recommended comics: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    public int getCurrentUserId() {
        return loginApp.getUserId();
    }

    private void showSignUpPage() {
        view.showPage("SignUpPage");
    }

    private void showLoginPage() {
        view.showPage("LoginPage");
    }
}
