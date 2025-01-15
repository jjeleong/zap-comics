package Model;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/* Classe permettant d'implémenter un algorithme qui permet d'identifier les préférences de 
lecture d'un utilisateur. On analyse les caractéristiques des comics qu'il lit et ensuite on 
détermine un pattern de lecture. Les caractéristiques qui reviennent le plus souvent sont 
déterminées grâce à un algorithme de fréquence. */

public class UserPreferenceAnalyzer {
    

    /**
     * Méthode pour analyser les préférences de l'utilisateur en identifiant les éléments les plus fréquents
     * parmi certaines caractéristiques(team_credits,stori_arc,...)des comics qu'il a lus . 
     */
    public static Map<String, String> analyzePreferences(List<Issue> issues) {
        Map<String, String> preferences = new HashMap<>();     
        preferences.put("team_credits", mostFrequent(issues, Issue::getTeamCredits));
        preferences.put("character_credits", mostFrequent(issues, Issue::getCharacterCredits));
        preferences.put("story_arc_credits", mostFrequent(issues, Issue::getStoryArcCredits));

        return preferences;
    }

    /* Méthode permettant de trouver l'élément le plus fréquent dans une liste d'issues pour une caractéristique 
      spécifique qui est dans la plupart des cas (d'après la documentation de l'api comic vine)une liste .
     */
    public static String mostFrequent(List<Issue> issues, Function<Issue, List<String>> fieldGetter) {
        List<String> allItems = issues.stream()
                .flatMap(issue -> fieldGetter.apply(issue).stream()) // On fusionne les listes pour une charactéristique en particulier 
                .collect(Collectors.toList());
        Map<String, Long> frequencyMap = allItems.stream()
                .collect(Collectors.groupingBy(e -> e, Collectors.counting()));
       
        return frequencyMap.entrySet().stream()
                .max(Map.Entry.comparingByValue()) 
                .map(Map.Entry::getKey)
                .orElse("No Preference"); 
    }
    
    
    
    
    
    // Méthodes de simulation afin de tester l'algorithme
    

  
     /*Méthode permettant de générer des issues basées sur les préférences 
     d'un utilisateur afin de tester l'algorithme. */
    
    public static List<Issue> generateIssuesBasedOnUserPreferences(int count) {
        List<Issue> issues = new ArrayList<>();
        Random random = new Random();
       
        String[] teams = {"Avengers", "Justice League", "X-Men", "Fantastic Four", "Suicide Squad"};
        String[] characters = {"Spider-Man", "Batman", "Iron Man", "Superman", "Wonder Woman", "Captain America", "Hulk"};
        String[] storyArcs = {"Infinity War", "Civil War", "Dark Knight Rises", "Secret Wars", "Death of Superman", "Blackest Night"};

        // On simule un profil d'utilisateur avec des préférences spécifiques
        Map<String, Double> userPreferences = new HashMap<>();
        userPreferences.put("Avengers", 0.4);
        userPreferences.put("Justice League", 0.2);
        userPreferences.put("X-Men", 0.2);
        userPreferences.put("Fantastic Four", 0.1);
        userPreferences.put("Suicide Squad", 0.1);

        // On va simuler le fait que l'utilisateur préfère certains personnages et arcs d'histoires
        Map<String, Double> userCharacterPreferences = new HashMap<>();
        userCharacterPreferences.put("Spider-Man", 0.5);
        userCharacterPreferences.put("Iron Man", 0.3);
        userCharacterPreferences.put("Batman", 0.2);

        Map<String, Double> userStoryArcPreferences = new HashMap<>();
        userStoryArcPreferences.put("Infinity War", 0.5);
        userStoryArcPreferences.put("Civil War", 0.3);
        userStoryArcPreferences.put("Secret Wars", 0.2);

        for (int i = 1; i <= count; i++) {
            List<String> teamCredits = getWeightedRandomList(teams, random, userPreferences, 2);
            List<String> characterCredits = getWeightedRandomList(characters, random, userCharacterPreferences, 3);
            List<String> storyArcCredits = getWeightedRandomList(storyArcs, random, userStoryArcPreferences, 2);

            Issue issue = new Issue(
                    String.valueOf(i),                                    
                    "Comic Book #" + i,                              
                    "https://example.com/image" + i,                     
                    "Description of comic book #" + i,                   
                    LocalDate.now().minusDays(random.nextInt(1000)),     
                    "Deck description for issue #" + i,                   
                    random.nextInt(10) + 1,                               
                    teamCredits,                                        
                    characterCredits,                                    
                    storyArcCredits,                                      
                    "https://example.com/comic" + i ,null                      
            );
            issues.add(issue);
        }
        return issues;
        
    }

    /* On Génère une liste d'éléments aléatoires en fonction des préférences de l'utilisateur
     */
    public static List<String> getWeightedRandomList(String[] array, Random random, Map<String, Double> preferences, int size) {
        List<String> list = new ArrayList<>();
        List<String> weightedList = new ArrayList<>();
     
        preferences.forEach((key, value) -> {
            int count = (int) (value * 100); 
            for (int i = 0; i < count; i++) {
                weightedList.add(key);
            }
        });
  
        for (int i = 0; i < size; i++) {
            String selected = weightedList.get(random.nextInt(weightedList.size()));
            list.add(selected);
        }

        return list;
    }
    
    
    public static void main(String[] args) {
        
        List<Issue> issuesRead = generateIssuesBasedOnUserPreferences(50);       
 
        System.out.println("Liste des issues générées :");
        issuesRead.forEach(issue -> {
            System.out.println("Issue #" + issue.getId() + ": " + issue.getTitle());
            System.out.println("Date de publication: " + issue.getDate());
            System.out.println("Équipes: " + String.join(", ", issue.getTeamCredits()));
            System.out.println("Personnages: " + String.join(", ", issue.getCharacterCredits()));
            System.out.println("Arcs d'histoires: " + String.join(", ", issue.getStoryArcCredits()));
            System.out.println("Description: " + issue.getDescription());
            System.out.println("Déck Description: " + issue.getDeck());
            System.out.println("--------------------------------------------------");
        });
        Map<String, String> preferences = analyzePreferences(issuesRead);

        System.out.println("Préférences de l'utilisateur :");
        preferences.forEach((key, value) -> System.out.println(key + ": " + value));
    }
}
