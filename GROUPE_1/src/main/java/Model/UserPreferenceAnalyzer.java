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

    public static void main(String[] args) {
       
        List<Issue> issuesRead = generateIssuesBasedOnUserPreferences(50);
        
        // Affichage des issues générées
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

        // Analyser les préférences de l'utilisateur
        Map<String, String> preferences = analyzePreferences(issuesRead);

        // Affichage des préférences suggérées
        System.out.println("Préférences de l'utilisateur :");
        preferences.forEach((key, value) -> System.out.println(key + ": " + value));
    }

    /**
     * Méthode pour analyser les préférences de l'utilisateur en identifiant les éléments les plus fréquents
     * dans les comics qu'il a lus (équipe, personnages, arcs d'histoires).
     *
     * @param issues Liste des issues lues par l'utilisateur.
     * @return Map des préférences de l'utilisateur par champ (équipe, personnage, arc d'histoire).
     */
    public static Map<String, String> analyzePreferences(List<Issue> issues) {
        Map<String, String> preferences = new HashMap<>();
        
        // Analyser l'élément le plus fréquent pour chaque champ
        preferences.put("team_credits", mostFrequent(issues, Issue::getTeamCredits));
        preferences.put("character_credits", mostFrequent(issues, Issue::getCharacterCredits));
        preferences.put("story_arc_credits", mostFrequent(issues, Issue::getStoryArcCredits));

        return preferences;
    }

    /**
     * Méthode permettant de trouver l'élément le plus fréquent dans une liste d'issues pour une caractéristique 
     * spécifique qui peut être une liste d'éléments (équipe, personnage, etc.).
     *
     * @param issues Liste des issues.
     * @param fieldGetter Fonction pour accéder au champ spécifique à analyser.
     * @return L'élément le plus fréquent du champ, ou "No Preference" s'il n'y en a pas.
     */
    public static String mostFrequent(List<Issue> issues, Function<Issue, List<String>> fieldGetter) {
        // Fusionner tous les éléments des listes dans une seule liste
        List<String> allItems = issues.stream()
                .flatMap(issue -> fieldGetter.apply(issue).stream()) // Fusionner les listes de chaque issue
                .collect(Collectors.toList());

        // Compter les occurrences de chaque élément
        Map<String, Long> frequencyMap = allItems.stream()
                .collect(Collectors.groupingBy(e -> e, Collectors.counting()));

        // Trouver l'élément le plus fréquent
        return frequencyMap.entrySet().stream()
                .max(Map.Entry.comparingByValue()) // Sélectionner l'élément avec la fréquence maximale
                .map(Map.Entry::getKey)
                .orElse("No Preference"); // Si aucun élément n'est trouvé, renvoyer "No Preference"
    }

    /**
     * Méthode permettant de générer des issues basées sur les préférences 
     * d'un utilisateur afin de tester l'algorithme.
     *
     * @param count Nombre d'issues à générer.
     * @return Liste d'issues simulées selon les préférences de l'utilisateur.
     */
    public static List<Issue> generateIssuesBasedOnUserPreferences(int count) {
        List<Issue> issues = new ArrayList<>();
        Random random = new Random();
       
        String[] teams = {"Avengers", "Justice League", "X-Men", "Fantastic Four", "Suicide Squad"};
        String[] characters = {"Spider-Man", "Batman", "Iron Man", "Superman", "Wonder Woman", "Captain America", "Hulk"};
        String[] storyArcs = {"Infinity War", "Civil War", "Dark Knight Rises", "Secret Wars", "Death of Superman", "Blackest Night"};

        // Simuler un profil d'utilisateur avec des préférences spécifiques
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
                    random.nextInt(10) + 1,
                    "Deck description for issue #" + i,
                    teamCredits,
                    characterCredits,
                    storyArcCredits
            );
            issues.add(issue);
        }
        return issues;
        
    }

    /**
     * Générer une liste d'éléments aléatoires en fonction des préférences de l'utilisateur.
     * 
     * @param array Tableau d'éléments à choisir.
     * @param random Générateur de nombres aléatoires.
     * @param preferences Carte des préférences avec des probabilités.
     * @param size Taille de la liste à générer.
     * @return Liste d'éléments choisis aléatoirement en fonction des préférences.
     */
    public static List<String> getWeightedRandomList(String[] array, Random random, Map<String, Double> preferences, int size) {
        List<String> list = new ArrayList<>();
        List<String> weightedList = new ArrayList<>();

        // Construire une liste pondérée basée sur les préférences
        preferences.forEach((key, value) -> {
            int count = (int) (value * 100); // Convertir la probabilité en nombre d'apparitions
            for (int i = 0; i < count; i++) {
                weightedList.add(key);
            }
        });

        // Sélectionner les éléments de manière pondérée
        for (int i = 0; i < size; i++) {
            String selected = weightedList.get(random.nextInt(weightedList.size()));
            list.add(selected);
        }

        return list;
    }
}
