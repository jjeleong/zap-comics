package Controller;

import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import Controller.BDD.Collection;
import Controller.BDD.CurrentUser;
import Model.Api;
import Model.CharacterIssuesResult;
import Model.ComicCharacter;
import Model.Issue;
import Model.SearchModel;
import View.LoginView;
import View.MainView;
import View.Sections.CollectionPage;
import View.Sections.LastComicsSection;
import View.Sections.RecommendedSection;
import View.Utilities.IssueDialog;

/**
 * MainController class
 *
 * Classe principale pour gérer les actions de l'utilisateur
 */
public class MainController {

    private SearchModel model;
    private MainView view;
    private Api api;
    private ExecutorService executor = Executors.newFixedThreadPool(3);
    private LoginView loginView;
    private LoginApp loginApp;
    private int currentuserid;

    public MainController(SearchModel model, MainView view, LoginApp loginApp) {
        this.model = model;
        this.view = view;
        this.api = new Api();
        this.loginView = view.getLoginView();
        this.loginApp = loginApp;

        // Listeners for the search, navigation, collection and logout buttons
        this.view.getSearchButton().addActionListener((ActionEvent e) -> {
            handleSearch();
        });

        this.view.getHomeButton().addActionListener((ActionEvent e) -> {
            view.showPage("HomePage");
        });

        this.view.getCollectionButton().addActionListener((ActionEvent e) -> {
            CollectionPage collectionPage = view.getCollectionPage();
            refreshCollectionPage();
            try {
				collectionPage.selectCollection("My Collection");
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
            view.showPage("MyCollectionPage");
        });

        this.view.getLogoutButton().addActionListener((ActionEvent e) -> {
            CurrentUser.getInstance().logout();
            loginView.resetFields();
            view.showPage("LoginPage");
        });

        // Ajouter un ActionListener au bouton "READ NOW"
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

        // Afficher la page de chargement avant de commencer la recherche
        SwingUtilities.invokeLater(() -> view.showLoadingPage());
        view.showPage("SearchResultsPage");

        executor.submit(() -> {
            try {
                CharacterIssuesResult result = null;

                if ("Character".equals(searchType)) {
                    result = api.searchIssuesWithCharacterAppearance(searchText, 20).get();

                    if (result != null && result.getIssues() != null) {
                        api.addImageUrlsToIssues(result.getIssues()).get();
                    }
                } else {
                    List<Issue> issues = api.searchByTitle(searchText, 20).get();
                    result = new CharacterIssuesResult(null, issues);
                }

                ComicCharacter character = result.getCharacter();
                List<Issue> issues = result.getIssues();

                // Afficher les résultats une fois chargés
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
                // Requête pour récupérer les détails de l'issue par ID
                Issue issueDetails = api.searchIssueById(issueId);

                if (issueDetails != null) {
                    // Appel d'une méthode dans la vue pour afficher les détails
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
                // Récupérer l'issue actuelle à partir de son ID
                Issue currentIssue = api.searchIssueById(currentIssueId);

                if (currentIssue == null) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(view, "Issue not found.", "Error", JOptionPane.ERROR_MESSAGE));
                    return;
                }

                // Appeler la méthode getNextIssueInVolume() pour obtenir l'issue suivante
                CompletableFuture<Issue> nextIssueFuture = api.getNextIssueInVolume(currentIssue);
                nextIssueFuture.thenAccept(nextIssue -> {
                    if (nextIssue != null) {
                        // Afficher l'issue suivante dans un dialog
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
                // Vérifier si l'ID est valide
                if (issueId == null || issueId.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "No issue ID provided.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Appeler l'API pour obtenir les détails du comic via son ID
                Issue issueDetails = api.searchIssueById(issueId);
                if (issueDetails != null) {
                    // Afficher les détails dans la vue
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
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Failed to load the latest comics.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Update the view (LastComicsSection) with the fetched comics
        updateLastComicsSection(latestComics);
    }

    /**
     * Updates the LastComicsSection with the fetched comics.
     *
     * @param latestComics the list of latest comics to be displayed.
     */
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

    public void refreshCollectionPage() {
        // Récupération de l'utilisateur actuel
        CollectionPage collectionPage = (CollectionPage) view.getCollectionPage();
        int userId = CurrentUser.getInstance().getUserId();
        Connection conn = CurrentUser.getInstance().getConnection();

        List<Integer> userCollectionIds = CurrentUser.getCollectionIdsForUser(conn, userId);

        System.out.println("User ID: " + userId);
        System.out.println("User collection IDs: " + userCollectionIds);

        for (Integer collectionId : userCollectionIds) {
            String collectionName = Collection.getCollectionNameById(conn, collectionId);
            if (collectionName != null) {
                collectionPage.addCollection(collectionName);
            }
        }
        collectionPage.revalidate();
        collectionPage.repaint();

    }

}
