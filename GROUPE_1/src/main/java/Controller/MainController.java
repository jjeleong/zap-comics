package Controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.JOptionPane;

import Model.Api;
import Model.Issue;
import Model.SearchModel;
import View.IssueDialog;
import View.MainView;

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

    public MainController(SearchModel model, MainView view) {
        this.model = model;
        this.view = view;
        this.api = new Api();

        // Listeners for the search and navigation buttons
        this.view.getSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearch();
            }
        });

        this.view.getHomeButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showPage("HomePage");
            }
        });

        this.view.getCollectionButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showPage("MyCollectionPage");
            }
        });

        // Ajouter un ActionListener au bouton "READ NOW"
        this.view.getReadNowButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleReadNow("162967");
            }
        });
        
        loadLatestComics();
    }

    private void handleSearch() {
        String searchText = view.getSearchText();
        String searchType = (String) view.getSearchTypeComboBox().getSelectedItem();

        if (searchText == null || searchText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(view, "Please enter a search term.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        executor.submit(() -> {
            try {
                List<Issue> issues = "Character".equals(searchType)
                        ? api.searchIssuesWithCharacterAppearance(searchText, 20)
                        : api.searchByTitle(searchText, 20);

                // Mise à jour de la vue avec les résultats
                view.updateSearchResults("", issues, this);
                view.showPage("SearchResultsPage");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view, "Error during API request: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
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
                    IssueDialog issueDialog = new IssueDialog();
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
                    IssueDialog issueDialog = new IssueDialog();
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
    
    public void loadLatestComics() {
        List<Issue> latestComics = new ArrayList<>(); 
        try {
            latestComics = api.getLatestComics(10); 
        } catch (Exception e) {
            e.printStackTrace(); 
        }
        view.updateLastComicsSection(latestComics); 
    }

}
