package Model;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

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
    
    // Executor pour gérer les appels asynchrones
    // On utilise un pool de threads pour éviter de bloquer le thread principal
    // On limite le nombre de threads à 20 ou au double du nombre de coeurs disponibles du processeur
    private final ExecutorService executor = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors() * 2, 20));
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
        } catch (URISyntaxException e) {
            CompletableFuture<HttpResponse<String>> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }

    // Méthode pour rechercher les issues dans lesquelles apparaît un personnage
    public CompletableFuture<CharacterIssuesResult> searchIssuesWithCharacterAppearance(String characterName, int resultLimit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String encodedCharacterName = URLEncoder.encode(characterName, StandardCharsets.UTF_8.name());
                String urlCharacterSearch = API_BASE_URL + "/search/?api_key=" + API_KEY +
                        "&format=json" +
                        "&query=" + encodedCharacterName +
                        "&resources=character" +
                        "&limit=1";
                return new URI(urlCharacterSearch);
            } catch (UnsupportedEncodingException | URISyntaxException e) {
                throw new CompletionException(e);
            }
        }).thenCompose(uri -> {
            try {
                HttpRequest requestCharacter = HttpRequest.newBuilder()
                        .uri(uri)
                        .GET()
                        .build();
                return client.sendAsync(requestCharacter, HttpResponse.BodyHandlers.ofString());
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }).thenCompose(characterResponse -> {
            if (characterResponse.statusCode() != 200) {
                throw new CompletionException(new ApiException("HTTP Error: " + characterResponse.statusCode()));
            }
    
            JSONObject jsonResponse = new JSONObject(characterResponse.body());
            JSONArray results = jsonResponse.getJSONArray("results");
            if (results.length() == 0) {
                return CompletableFuture.completedFuture(new CharacterIssuesResult(null, new ArrayList<>()));
            }
    
            JSONObject characterJson = results.getJSONObject(0);
            String characterId = characterJson.optString("id", null);
            if (characterId == null) {
                return CompletableFuture.completedFuture(new CharacterIssuesResult(null, new ArrayList<>()));
            }
    
            try {
                String urlCharacterDetails = API_BASE_URL + "/character/4005-" + characterId + "/?api_key=" + API_KEY + "&format=json";
                HttpRequest requestDetails = HttpRequest.newBuilder()
                        .uri(new URI(urlCharacterDetails))
                        .GET()
                        .build();
                
                return client.sendAsync(requestDetails, HttpResponse.BodyHandlers.ofString())
                        .thenApply(detailsResponse -> {
                            if (detailsResponse.statusCode() != 200) {
                                throw new CompletionException(new ApiException("HTTP Error: " + detailsResponse.statusCode()));
                            }
    
                            List<Issue> issues = new ArrayList<>();
                            ComicCharacter character = processCharacterJson(characterJson);
                            JSONObject characterDetailsJson = new JSONObject(detailsResponse.body());
                            JSONObject characterResults = characterDetailsJson.optJSONObject("results");
                            
                            if (characterResults != null) {
                                JSONArray issueCredits = characterResults.optJSONArray("issue_credits");
                                if (issueCredits != null) {
                                    processIssueCredits(issueCredits, issues, resultLimit);
                                }
                            }
    
                            return new CharacterIssuesResult(character, issues);
                        });
            } catch (URISyntaxException e) {
                throw new CompletionException(e);
            }
        });
    }
    
    private ComicCharacter processCharacterJson(JSONObject characterJson) {
        JSONObject firstAppearance = characterJson.optJSONObject("first_appeared_in_issue");
        String firstAppearanceId = (firstAppearance != null) ? firstAppearance.optString("id", "Unknown Issue ID") : "Unknown Issue ID";
        JSONObject imageObject = characterJson.optJSONObject("image");
        String imageUrl = (imageObject != null) ? imageObject.optString("original_url", "No Image URL") : "No Image URL";
    
        return new ComicCharacter(
                characterJson.optString("id"),
                characterJson.optString("name", "Unknown Name"),
                characterJson.optString("aliases", "Unknown Alias"),
                firstAppearanceId,
                characterJson.optString("deck", "No description available"),
                imageUrl
        );
    }
    
    private void processIssueCredits(JSONArray issueCredits, List<Issue> issues, int resultLimit) {
        int count = Math.min(issueCredits.length(), resultLimit);
        for (int i = 0; i < count; i++) {
            JSONObject issueJson = issueCredits.getJSONObject(i);
            issues.add(new Issue(
                    issueJson.optString("id", "Unknown ID"),
                    issueJson.optString("name", "Unknown Issue"),
                    "",
                    issueJson.optString("deck", "No summary available"),
                    parseDate(issueJson.optString("cover_date")),
                    issueJson.optString("deck", "No summary available"),
                    issueJson.optInt("issue_number", 0),
                    null,
                    null,
                    null,
                    issueJson.optString("site_detail_url", "no url"),
                    null
            ));
        }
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
                        String volume = issueJson.optString("volume","unknown volume");
                        

                        issues.add(new Issue(issueId, issueTitle, issueImageUrl, issueDeck, issueDate, issueDeck, 
                                issueNumber, null, null, null, null,volume));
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
                JSONObject volumeJson = result.optJSONObject("volume");
               
                String volumeId = null;
                if (volumeJson != null) {
                    volumeId = volumeJson.optString("id");  
                }
                String volume = volumeId != null ? volumeId : "Unknown Volume";

                

                Document document = Jsoup.parse(issueDescription);
                Elements paragraphs = document.select("p");
                StringBuilder allParagraphs = new StringBuilder();
                for (Element paragraph : paragraphs) {
                    allParagraphs.append(paragraph.text()).append("\n\n");
                }

                String cleanedDescription = allParagraphs.length() > 0
                        ? allParagraphs.toString().trim()
                        : "No description available";
                
                

                issue = new Issue(issueId, issueTitle,issueImageUrl,cleanedDescription,issueDate,issueDeck,issueNumber,null,null,null,null,volume);
                

     		 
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

                issues.add(new Issue(issueId, issueTitle, issueImageUrl, null, issueDate, issueDeck, issueNumber, null, null, null, null,null));           
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }

        return issues;
    }
    
    
    // Méthode permettant de rechercher des comics qui pourraient plaire à l'utilisateur 
    
    public CompletableFuture<List<Issue>> searchWithFilters(String character, String storyArc, String team, int resultLimit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Issue> allIssues = new ArrayList<>();

                // Fonction effectuant les appels api 
                Function<String, List<Issue>> fetchIssues = (queryParam) -> {
                    try {
                        if (queryParam == null || queryParam.isEmpty()) {
                            return new ArrayList<>(); 
                        }

                        String encodedQuery = URLEncoder.encode(queryParam, StandardCharsets.UTF_8.name());
                        String url = API_BASE_URL + "/search/?api_key=" + API_KEY +
                                     "&format=json" +
                                     "&query=" + encodedQuery +
                                     "&resources=issue" +
                                     "&limit=" + resultLimit;

                        HttpResponse<String> response = makeAsyncRequest(url).join();

                        if (response.statusCode() == 200) {
                            JSONObject jsonResponse = new JSONObject(response.body());
                            JSONArray results = jsonResponse.getJSONArray("results");
                            List<Issue> issues = new ArrayList<>();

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

                                issues.add(new Issue(issueId, issueTitle, issueImageUrl, issueDeck, issueDate, issueDeck, issueNumber, null, null, null, null, null));
                            }

                            return issues;
                        } else {
                            throw new ApiException("HTTP Error: " + response.statusCode());
                        }
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                };

                // On effectue une requête pour chacun des champs 
                allIssues.addAll(fetchIssues.apply(character));
                allIssues.addAll(fetchIssues.apply(storyArc));
                allIssues.addAll(fetchIssues.apply(team));
                
                Collections.shuffle(allIssues);

                return allIssues;
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    
    // Méthode permettant de retirer l'issue d'après dans le volume :     
 
    public CompletableFuture<Issue> getNextIssueInVolume(Issue currentIssue) throws Exception {
        int currentIssueNumber = currentIssue.getNumberInVol();
        int nextIssueNumber = currentIssueNumber + 1;
        String volume = currentIssue.getVolume(); 
        if (volume == null || volume.isEmpty()) {
            throw new IllegalArgumentException("Volume ID is required to find the next issue.");
        }
       
        String url = API_BASE_URL + "/issues/?api_key=" + API_KEY +
                     "&format=json" +
                     "&limit=1" +
                     "&filter=volume:" + volume + ",issue_number:" + nextIssueNumber;

        HttpResponse<String> response = makeAsyncRequest(url).join();

        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONArray results = jsonResponse.getJSONArray("results");

            if (results.length() > 0) {
                JSONObject issueJson = results.getJSONObject(0);
              
                String issueId = issueJson.optString("id", "Unknown ID");
                String issueTitle = issueJson.optString("name", "Unknown Issue");
                String issueDeck = issueJson.optString("deck", "No summary available");
                String issueImageUrl = issueJson.optJSONObject("image") != null 
                        ? issueJson.getJSONObject("image").optString("original_url", "No image available")
                        : "";

                LocalDate issueDate = parseDate(issueJson.optString("cover_date"));
            
                return CompletableFuture.completedFuture(
                        new Issue(issueId, issueTitle, issueImageUrl, null, issueDate, issueDeck, nextIssueNumber, null, null, null, null, volume)
                );
            } else {
                throw new ApiException("No next issue found in the volume.");
            }
        } else {
            throw new ApiException("HTTP Error: " + response.statusCode());
        }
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
        	/*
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
            }*/

            // Test searchByTitle
            System.out.println("\nTesting searchByTitle...");
            List<Issue> titleIssues = api.searchByTitle("Immortal Combat!", 5).get();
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
            List<Issue> preferences = api.searchWithFilters("Batman", "Infinity-War", "Avengers", 10).get();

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
            
            Issue issue = new Issue(
            	    "667",
            	    "Batman of the Mounties",
            	    "https://comicvine.gamespot.com/a/uploads/original/0/4/623-796-667-1-batman.jpg",
            	    null,
            	    LocalDate.parse("1953-08-01"),
            	    "No summary available",
            	    78,
            	    null,
            	    null,
            	    null,
            	    "https://comicvine.gamespot.com/batman/4050-796/",
            	    "796"
            	);
            
            
            Issue issue2 = new Issue(
            	    "39913",  // ID
            	    "Immortal Combat!",  // Title
            	    "https://comicvine.gamespot.com/a/uploads/original/0/4/35746-3824-39913-1-wonder-woman.jpg",  // Image URL
            	    "No summary available",  // Description
            	    LocalDate.parse("1994-11-12"),  // Date
            	    "No summary available",  // Deck
            	    91,  // Number in Volume
            	    null,  // Team Credits
            	    null,  // Character Credits
            	    null,  // Story Arc Credits
            	    "https://comicvine.gamespot.com/wonder-woman/4050-3824/",  // Site URL
            	    "3824"  // Volume Name
            	);

            
            Issue nextIssue = api.getNextIssueInVolume(issue2).get();
            System.out.println(nextIssue);   	
        	 

          

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }



	

    
}
