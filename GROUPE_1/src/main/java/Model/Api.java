package Model;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class Api {
    private static final String API_BASE_URL = "https://comicvine.gamespot.com/api";
    private static final String API_KEY = "1a582c946b0b328eea2d5389e530355572e95a27";
    
 // Méthode pour rechercher les issues dans lesquelles apparaît un personnage
    public List<Issue> searchIssuesWithCharacterAppearance(String characterName, int resultLimit) throws Exception {
        List<Issue> issues = new ArrayList<>();

        // Encodage du nom du personnage
        String encodedCharacterName = URLEncoder.encode(characterName, StandardCharsets.UTF_8.name());

        // Construire l'URL pour rechercher le personnage
        String urlCharacterSearch = API_BASE_URL + "/search/?api_key=" + API_KEY +
                                    "&format=json" +
                                    "&query=" + encodedCharacterName +
                                    "&resources=character" +
                                    "&limit=1";

        System.out.println("Request URL for character search: " + urlCharacterSearch);

        // Envoyer la requête pour récupérer le personnage
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest requestCharacter = HttpRequest.newBuilder()
                                                  .uri(new URI(urlCharacterSearch))
                                                  .GET()
                                                  .build();
        HttpResponse<String> characterResponse = client.send(requestCharacter, HttpResponse.BodyHandlers.ofString());

        if (characterResponse.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(characterResponse.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            if (results.length() > 0) {
                // Récupérer l'ID du personnage
                JSONObject character = results.getJSONObject(0);
                String characterId = character.optString("id", null);

                if (characterId != null) {
                    // Construire l'URL pour récupérer les informations du personnage (champ issue_credits)
                    String urlCharacterDetails = API_BASE_URL + "/character/4005-" + characterId + "/?api_key=" + API_KEY + "&format=json";

                    System.out.println("Request URL for character details: " + urlCharacterDetails);

                    HttpRequest requestIssues = HttpRequest.newBuilder()
                                                           .uri(new URI(urlCharacterDetails))
                                                           .GET()
                                                           .build();
                    HttpResponse<String> characterDetailsResponse = client.send(requestIssues, HttpResponse.BodyHandlers.ofString());

                    if (characterDetailsResponse.statusCode() == 200) {
                        JSONObject characterDetailsJson = new JSONObject(characterDetailsResponse.body());
                        JSONObject characterResults = characterDetailsJson.optJSONObject("results");

                        if (characterResults != null) {
                            JSONArray issueCredits = characterResults.optJSONArray("issue_credits");

                            if (issueCredits != null) {
                                int count = Math.min(issueCredits.length(), resultLimit);

                                for (int i = 0; i < count; i++) {
                                    JSONObject issue = issueCredits.getJSONObject(i);
                                    String issueId = issue.optString("id", "Unknown ID");
                                    String issueTitle = issue.optString("name", "Unknown Issue");

                                    issues.add(new Issue(issueId, issueTitle, "", ""));
                                }
                            } else {
                                System.out.println("No issues found for this character.");
                            }
                        }
                    } else {
                        throw new ApiException("HTTP Error while retrieving character details: " + characterDetailsResponse.statusCode());
                    }
                } else {
                    System.out.println("Character ID not found.");
                }
            } else {
                System.out.println("No results found for the character search.");
            }
        } else {
            throw new ApiException("HTTP Error while retrieving character: " + characterResponse.statusCode());
        }

        return issues;
    }


    // Méthode pour rechercher les issues associées à un personnage
    public List<Issue> searchComicsByCharacter(String characterName, int resultLimit) throws Exception {
        List<Issue> issues = new ArrayList<>();

        // Encodage du nom du personnage
        String encodedCharacterName = URLEncoder.encode(characterName, StandardCharsets.UTF_8);

        // Construire l'URL
        String url = API_BASE_URL + "/search/?api_key=" + API_KEY +
                     "&format=json" +
                     "&query=" + encodedCharacterName +
                     "&resources=character" +
                     "&limit=" + resultLimit;

        System.out.println("Request URL: " + url);

        // Envoyer la requête HTTP
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI(url))
                                         .GET()
                                         .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {
                JSONObject issue = results.getJSONObject(i);
                String issueTitle = issue.optString("name", "Unknown Comic");
                String issueId = issue.optString("id", "Unknown ID");

                issues.add(new Issue(issueId, issueTitle,"",""));
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issues;
    }

    // Recherche des issues par titre
    public List<Issue> searchByTitle(String title, int resultLimit) throws Exception {
        List<Issue> issues = new ArrayList<>();

        // Encodage du titre
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.name());

        // Construire l'URL
        String url = API_BASE_URL + "/issues/?api_key=" + API_KEY +
                     "&format=json" +
                     "&filter=name:" + encodedTitle + 
                     "&limit=" + resultLimit;

        System.out.println("Request URL: " + url);

        // Envoyer la requête HTTP
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI(url))
                                         .GET()
                                         .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {
                JSONObject issue = results.getJSONObject(i);
                String issueTitle = issue.optString("name", "Unknown Comic");
                String issueId = issue.optString("id", "Unknown ID");

                issues.add(new Issue(issueId, issueTitle,"",""));
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issues;
    }
    
    
    // Fonction permettant de rechercher les informations détaillées d'une isssue en particulier  


    public Issue searchIssueById(String issueId) throws Exception {
        Issue issue = null;
      
        String url = API_BASE_URL + "/issue/4000-" + issueId + "/?api_key=" + API_KEY + "&format=json";

        System.out.println("Request URL: " + url);

        // Envoyer la requête HTTP
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI(url))
                                         .GET()
                                         .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONObject result = jsonResponse.optJSONObject("results");

            if (result != null) {
                String issueTitle = result.optString("name", "Unknown Comic");
                String issueDescription = result.optString("description", "No description available");
                String issueImageUrl = result.optJSONObject("image") != null
                        ? result.getJSONObject("image").optString("original_url", "")
                        : "";

                // Nettoyer la description HTML et récupérer tous les paragraphes
                Document document = Jsoup.parse(issueDescription);
                Elements paragraphs = document.select("p");

                // Chaîne contenant tous les paragraphes
                StringBuilder allParagraphs = new StringBuilder();
                for (Element paragraph : paragraphs) {
                    allParagraphs.append(paragraph.text()).append("\n\n");
                }

                // Si aucun paragraphe n'a été trouvé, utiliser une description par défaut
                String cleanedDescription = allParagraphs.length() > 0
                        ? allParagraphs.toString().trim()
                        : "No description available";

                issue = new Issue(issueId, issueTitle, issueImageUrl, cleanedDescription);
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issue;
    }

    // Exception personnalisée
    public class ApiException extends Exception {
        public ApiException(String message) {
            super(message);
        }
    }

    public static void main(String[] args) {
        Api api = new Api();

        try {
            // Recherche par personnage
            System.out.println("Testing searchComicsByCharacter...");
            List<Issue> characterIssues = api.searchComicsByCharacter("Spider-Man", 3);
            characterIssues.forEach(issue -> System.out.println(issue));

            // Recherche par titre
            System.out.println("Testing searchByTitle...");
            List<Issue> titleIssues = api.searchByTitle("Spider-Man", 3);
            titleIssues.forEach(issue -> System.out.println(issue));

            // Recherche par ID
            System.out.println("Testing searchIssueById...");
            Issue specificIssue = api.searchIssueById("6239"); 
            if (specificIssue != null) {
                System.out.println("Found Issue: " + specificIssue);
            } else {
                System.out.println("Issue not found.");
            }

            // Recherche des issues où apparaît un personnage
            System.out.println("Testing searchIssuesWithCharacterAppearance...");
            List<Issue> characterAppearanceIssues = api.searchIssuesWithCharacterAppearance("Batman", 3);
            if (characterAppearanceIssues.isEmpty()) {
                System.out.println("No issues found where the character appears.");
            } else {
                characterAppearanceIssues.forEach(issue -> System.out.println(issue));
            }
        } catch (Exception e) {
            System.out.println("An error occurred while testing the API:");
            e.printStackTrace();
        }
    }

}
