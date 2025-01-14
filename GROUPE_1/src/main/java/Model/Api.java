package Model;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

/**
 * Api class
 * 
 * Classe pour gérer les appels à l'API ComicVine
 */
public class Api {
    private static final String API_BASE_URL = "https://comicvine.gamespot.com/api";
    private static final String API_KEY = "505c68346738cb1294219f7950e0aa8f0cb15667";

    private final ExecutorService executor = Executors.newFixedThreadPool(20);
    private final HttpClient client = HttpClient.newBuilder()
            .executor(executor)
            .build();

    private CompletableFuture<HttpResponse<String>> makeAsyncRequest(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            CompletableFuture<HttpResponse<String>> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }

    // Méthode pour rechercher les issues dans lesquelles apparaît un personnage
    public CharacterIssuesResult searchIssuesWithCharacterAppearance(String characterName, int resultLimit) throws Exception {
        List<Issue> issues = new ArrayList<>();
        ComicCharacter character = null;

        String encodedCharacterName = URLEncoder.encode(characterName, StandardCharsets.UTF_8.name());
        String urlCharacterSearch = API_BASE_URL + "/search/?api_key=" + API_KEY +
                                    "&format=json" +
                                    "&query=" + encodedCharacterName +
                                    "&resources=character" +
                                    "&limit=1";

        HttpRequest requestCharacter = HttpRequest.newBuilder()
                                                  .uri(new URI(urlCharacterSearch))
                                                  .GET()
                                                  .build();
        HttpResponse<String> characterResponse = client.send(requestCharacter, HttpResponse.BodyHandlers.ofString());

        if (characterResponse.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(characterResponse.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            if (results.length() > 0) {
                JSONObject characterJson = results.getJSONObject(0);
                String characterId = characterJson.optString("id", null);

                if (characterId != null) {
                    String urlCharacterDetails = API_BASE_URL + "/character/4005-" + characterId + "/?api_key=" + API_KEY + "&format=json";

                    HttpRequest requestIssues = HttpRequest.newBuilder()
                                                           .uri(new URI(urlCharacterDetails))
                                                           .GET()
                                                           .build();
                    HttpResponse<String> characterDetailsResponse = client.send(requestIssues, HttpResponse.BodyHandlers.ofString());

                    if (characterDetailsResponse.statusCode() == 200) {
                        JSONObject characterDetailsJson = new JSONObject(characterDetailsResponse.body());
                        JSONObject characterResults = characterDetailsJson.optJSONObject("results");

                        if (characterResults != null) {                      
                            JSONObject firstAppearance = characterJson.optJSONObject("first_appeared_in_issue");
                            String firstAppearanceId = (firstAppearance != null) ? firstAppearance.optString("id", "Unknown Issue ID") : "Unknown Issue ID";

                            JSONObject imageObject = characterJson.optJSONObject("image");
                            String imageUrl = (imageObject != null) ? imageObject.optString("original_url", "No Image URL") : "No Image URL";

                            character = new ComicCharacter(
                                    characterId,
                                    characterJson.optString("name", "Unknown Name"),
                                    characterJson.optString("aliases", "Unknown Alias"),
                                    firstAppearanceId, 
                                    characterJson.optString("deck", "No description available"),
                                    imageUrl
                            );
                            JSONArray issueCredits = characterResults.optJSONArray("issue_credits");

                            if (issueCredits != null) {
                                int count = Math.min(issueCredits.length(), resultLimit);

                                for (int i = 0; i < count; i++) {
                                    JSONObject issueJson = issueCredits.getJSONObject(i);
                                    String issueId = issueJson.optString("id", "Unknown ID");
                                    String issueTitle = issueJson.optString("name", "Unknown Issue");
                                    int issueNumber = issueJson.optInt("issue_number", 0);
                                    LocalDate issueDate = parseDate(issueJson.optString("cover_date"));
                                    String issueDeck = issueJson.optString("deck", "No summary available");
                                    String siteURL = issueJson.optString("site_detail_url", "no url");                                 

                                    issues.add(new Issue(
                                    	    issueId, 
                                    	    issueTitle, 
                                    	    "",  
                                    	    issueDeck, 
                                    	    issueDate, 
                                    	    issueDeck,  
                                    	    issueNumber, 
                                    	    null,  
                                    	    null, 
                                    	    null,  
                                    	    siteURL  
                                    	));
                                }
                            }
                        }
                    }
                }
            }
        } else {
            throw new ApiException("HTTP Error while retrieving character: " + characterResponse.statusCode());
        }

        return new CharacterIssuesResult(character, issues);
    }


    
    public CompletableFuture<List<Issue>> searchByTitle(String title, int resultLimit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Issue> issues = new ArrayList<>();
                String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.name());
                String url = API_BASE_URL + "/issues/?api_key=" + API_KEY +
                            "&format=json" +
                            "&filter=name:" + encodedTitle + 
                            "&limit=" + resultLimit;

                HttpResponse<String> response = makeAsyncRequest(url).join();

                if (response.statusCode() == 200) {
                    JSONObject jsonResponse = new JSONObject(response.body());
                    JSONArray results = jsonResponse.getJSONArray("results");

                    for (int i = 0; i < results.length(); i++) {
                        JSONObject issueJson = results.getJSONObject(i);
                        String issueId = issueJson.optString("id", "Unknown ID");
                        String issueTitle = issueJson.optString("name", "Unknown Comic");
                        String issueDeck = issueJson.optString("deck", "No summary available");
                        String issueImageUrl = issueJson.optJSONObject("image") != null 
                                ? issueJson.getJSONObject("image").optString("original_url", "No image available")
                                : "";

                        int issueNumber = issueJson.optInt("issue_number", 0);
                        LocalDate issueDate = parseDate(issueJson.optString("cover_date"));

                        issues.add(new Issue(issueId, issueTitle, issueImageUrl, issueDeck, issueDate, issueDeck, 
                                issueNumber, null, null, null, null));
                    }
                    
                    return issues;
                } else {
                    throw new ApiException("HTTP Error: " + response.statusCode());
                }
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }



    /*
       public List<Issue> searchByTitle(String title, int resultLimit) throws Exception {
           List<Issue> issues = new ArrayList<>();

           String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.name());
           String url = API_BASE_URL + "/issues/?api_key=" + API_KEY +
                        "&format=json" +
                        "&filter=name:" + encodedTitle + 
                        "&limit=" + resultLimit;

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
                   JSONObject issueJson = results.getJSONObject(i);
                   String issueId = issueJson.optString("id", "Unknown ID");
                   String issueTitle = issueJson.optString("name", "Unknown Comic");
                   String issueDeck = issueJson.optString("deck", "No summary available");

                   int issueNumber = issueJson.optInt("issue_number", 0);
                   LocalDate issueDate = parseDate(issueJson.optString("cover_date"));

                   // Ajouter le champ image
                   String imageUrl = null;
                   if (issueJson.has("image")) {
                       JSONObject imageObject = issueJson.getJSONObject("image");
                       imageUrl = imageObject.optString("original_url", null);
                   }

                   issues.add(new Issue(issueId, issueTitle, imageUrl, issueDeck, issueDate, issueNumber, issueDeck));
               }
           } else {
               throw new ApiException("HTTP Error: " + response.statusCode());
           }

           return issues;
       }
       */

    
    
    /*Méthode pour ajouter l'URL de l'image aux objets Issue (on est obligé de l'appeler pour
    la méthode qui recherche les issues dans lesquelles sont apparus des personnages car elle 
    ne parmet pas de retourner les url des images). */
    
   /* public void addImageUrlsToIssues(List<Issue> issues) throws Exception {
        int threadCount = 20; 
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<Void>> futures = new ArrayList<>();

        for (Issue issue : issues) {
            futures.add(executor.submit(() -> {
                try {
                    String issueId = issue.getId();
                    String url = API_BASE_URL + "/issue/4000-" + issueId + "/?api_key=" + API_KEY + "&format=json";

                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest request = HttpRequest.newBuilder()
                                                     .uri(new URI(url))
                                                     .GET()
                                                     .build();
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                    if (response.statusCode() == 200) {
                        JSONObject jsonResponse = new JSONObject(response.body());
                        JSONObject result = jsonResponse.optJSONObject("results");

                        if (result != null && result.has("image")) {
                            JSONObject imageObject = result.getJSONObject("image");
                            String imageUrl = imageObject.optString("original_url", "No Image URL");
                            issue.setImageUrl(imageUrl); 
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error fetching image for issue " + issue.getId() + ": " + e.getMessage());
                }
                return null; 
            }));
        }

      
        for (Future<Void> future : futures) {
            try {
                future.get(); 
            } catch (Exception e) {
                System.err.println("Error in task: " + e.getMessage());
            }
        }

        executor.shutdown();
    }

  */

    public CompletableFuture<Void> addImageUrlsToIssues(List<Issue> issues) {
        // Liste pour stocker tous les CompletableFuture
        List<CompletableFuture<Void>> futures = issues.stream()
            .map(issue -> CompletableFuture.runAsync(() -> {
                try {                
                    String issueId = issue.getId();
                    String url = API_BASE_URL + "/issue/4000-" + issueId + "/?api_key=" + API_KEY + "&format=json";                
                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest request = HttpRequest.newBuilder()
                                                     .uri(new URI(url))
                                                     .GET()
                                                     .build();
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                
                    if (response.statusCode() == 200) {
                        JSONObject jsonResponse = new JSONObject(response.body());
                        JSONObject result = jsonResponse.optJSONObject("results");

                  
                        if (result != null && result.has("image")) {
                            JSONObject imageObject = result.getJSONObject("image");
                            String imageUrl = imageObject.optString("original_url", "No Image URL");
                            issue.setImageUrl(imageUrl); 
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error fetching image for issue " + issue.getId() + ": " + e.getMessage());
                }
            }))
            .toList();        
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }



    // Recherche des informations détaillées d'une issue
    public Issue searchIssueById(String issueId) throws Exception {
        Issue issue = null;

        String url = API_BASE_URL + "/issue/4000-" + issueId + "/?api_key=" + API_KEY + "&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI(url))
                                         .GET()
                                         .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONObject result = jsonResponse.optJSONObject("results");
            
            System.out.println("Réponse brute de l'API :");
            System.out.println(response.body());

            if (result != null) {
                String issueTitle = result.optString("name", "Unknown Comic");
                String issueDeck = result.optString("deck", "No summary available");
                String issueDescription = result.optString("description", "No description available");
                String issueImageUrl = result.optJSONObject("image") != null
                        ? result.getJSONObject("image").optString("original_url", "")
                        : "";

                int issueNumber = result.optInt("issue_number", 0);
                LocalDate issueDate = parseDate(result.optString("cover_date"));

                Document document = Jsoup.parse(issueDescription);
                Elements paragraphs = document.select("p");
                StringBuilder allParagraphs = new StringBuilder();
                for (Element paragraph : paragraphs) {
                    allParagraphs.append(paragraph.text()).append("\n\n");
                }

                String cleanedDescription = allParagraphs.length() > 0
                        ? allParagraphs.toString().trim()
                        : "No description available";
                
                

                issue = new Issue(issueId, issueTitle,issueImageUrl,cleanedDescription,issueDate,issueDeck,issueNumber,null,null,null,null);
                

     		 
            }
            
          
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issue;
    }
    
    
    
    // Recherche des 10 derniers comics ajoutés dans l'api
    public List<Issue> getLatestComics(int resultLimit) throws Exception {
        List<Issue> issues = new ArrayList<>();
      
        String url = API_BASE_URL + "/issues/?api_key=" + API_KEY +
                     "&format=json" +
                     "&limit=" + resultLimit +
                     "&sort=date_added:desc";  
        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(new URI(url))
                                         .GET()
                                         .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {
                JSONObject issueJson = results.getJSONObject(i);
                String issueId = issueJson.optString("id", "Unknown ID");
                String issueTitle = issueJson.optString("name", "Unknown Comic");
                String issueDeck = issueJson.optString("deck", "No summary available");
                String issueImageUrl = issueJson.optJSONObject("image") != null
                        ? issueJson.getJSONObject("image").optString("original_url", "")
                        : "";

                int issueNumber = issueJson.optInt("issue_number", 0);
                LocalDate issueDate = parseDate(issueJson.optString("cover_date"));

                issues.add(new Issue(issueId, issueTitle, issueImageUrl, null, issueDate, issueDeck, issueNumber, null, null, null, null));







                
                
               
                		
                		
                
             
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issues;
    }
    
    
    // Méthode permettant de rechercher des comics qui pourraient plaire à l'utilisateur 
    
    public CompletableFuture<List<Issue>> searchWithFilters(String query, String character, String storyArc, String team, int resultLimit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Issue> issues = new ArrayList<>();

                // Encodage des paramètres
                StringBuilder filters = new StringBuilder();
                if (character != null && !character.isEmpty()) {
                    filters.append("character:" + URLEncoder.encode(character, StandardCharsets.UTF_8.name()) + ",");
                }
                if (storyArc != null && !storyArc.isEmpty()) {
                    filters.append("story_arc:" + URLEncoder.encode(storyArc, StandardCharsets.UTF_8.name()) + ",");
                }
                if (team != null && !team.isEmpty()) {
                    filters.append("team:" + URLEncoder.encode(team, StandardCharsets.UTF_8.name()) + ",");
                }

                String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name());
                String url = API_BASE_URL + "/search/?api_key=" + API_KEY +
                            "&format=json" +
                            "&query=" + encodedQuery +
                            "&resources=issue" +
                            "&filter=" + filters +
                            "&limit=" + resultLimit;

                HttpResponse<String> response = makeAsyncRequest(url).join();

                if (response.statusCode() == 200) {
                    JSONObject jsonResponse = new JSONObject(response.body());
                    JSONArray results = jsonResponse.getJSONArray("results");

                    for (int i = 0; i < results.length(); i++) {
                        JSONObject issueJson = results.getJSONObject(i);
                        String issueId = issueJson.optString("id", "Unknown ID");
                        String issueTitle = issueJson.optString("name", "Unknown Comic");
                        String issueDeck = issueJson.optString("deck", "No summary available");
                        String issueImageUrl = issueJson.optJSONObject("image") != null 
                                ? issueJson.getJSONObject("image").optString("original_url", "No image available")
                                : "";

                        int issueNumber = issueJson.optInt("issue_number", 0);
                        LocalDate issueDate = parseDate(issueJson.optString("cover_date"));

                        issues.add(new Issue(issueId, issueTitle, issueImageUrl, issueDeck, issueDate, issueDeck, issueNumber, null, null, null, null));
                    }

                    return issues;
                } else {
                    throw new ApiException("HTTP Error: " + response.statusCode());
                }
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }






    private LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(dateString, DateTimeFormatter.ISO_DATE);
        } catch (Exception e) {
            System.out.println("Error parsing date: " + dateString);
            return null;
        }
    }

    public class ApiException extends Exception {
        public ApiException(String message) {
            super(message);
        }
    }
    
    public static void main(String[] args) {
        Api api = new Api();

        try {
            // Test searchIssuesWithCharacterAppearance
            System.out.println("Testing searchIssuesWithCharacterAppearance...");
            CharacterIssuesResult result = api.searchIssuesWithCharacterAppearance("Spider-Man", 5);
            
            // Récupération et affichage des informations du personnage
            ComicCharacter character = result.getCharacter();
            if (character != null) {
                System.out.println("Character Info:");
                System.out.println("Name: " + character.getName());
                System.out.println("Alias: " + character.getAlias());
                System.out.println("First Appearance: " + character.getFirstAppearance());
                System.out.println("Description: " + character.getDescription());
                System.out.println("Image URL: " + character.getImageUrl());
            } else {
                System.out.println("Character not found.");
            }

            // Affichage des issues du personnage
            List<Issue> characterIssues = result.getIssues();
            if (characterIssues.isEmpty()) {
                System.out.println("No issues found for this character.");
            } else {
                System.out.println("Character Issues:");
                for (Issue issue : characterIssues) {
                    System.out.println(issue);
                }
            }

            // Test searchByTitle
            System.out.println("\nTesting searchByTitle...");
            List<Issue> titleIssues = api.searchByTitle("When the e", 5).get();
            for (Issue issue : titleIssues) {
                System.out.println(issue);
            }

            // Test searchIssueById
            System.out.println("\nTesting searchIssueById...");
            String issueId = "123456"; 
            Issue detailedIssue = api.searchIssueById(issueId);
            System.out.println(detailedIssue);

            // Test getLatestComics
            System.out.println("\nTesting getLatestComics...");
            List<Issue> latestComics = api.getLatestComics(10);  
            for (Issue issue : latestComics) {
                System.out.println(issue);
            }

            // Test searchWithPreferences
            System.out.println("\nTesting searchWithPreferences...");
            List<Issue> preferences = api.searchWithFilters("Nick Fury", "Spider-Man", "", "", 10).get();

            if (preferences.isEmpty()) {
                System.out.println("No issues found matching the preferences.");
            } else {
                for (Issue issue : preferences) {
                    System.out.println("Issue Title: " + issue.getTitle());
                    System.out.println("Issue ID: " + issue.getId());
                    System.out.println("Issue Number: " + issue.getNumberInVol());
                    System.out.println("Cover Date: " + issue.getDate());
                    System.out.println("Summary: " + issue.getDeck());
                    System.out.println("Image URL: " + issue.getImageUrl());
                    System.out.println("------------------------------");
                }
            }

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }


	

    
}
