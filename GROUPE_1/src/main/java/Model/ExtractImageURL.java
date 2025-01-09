package Model;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExtractImageURL {

    /**
     * Méthode pour extraire l'URL d'une image depuis une page HTML.
     *
     * @param pageUrl L'URL de la page à analyser.
     * @return L'URL de l'image ou un message d'erreur.
     */
    public static String extractImageFromPage(String pageUrl) {
        try {
            // Charger le contenu HTML de la page
            Document document = Jsoup.connect(pageUrl).get();

            // Trouver la balise <img> avec une classe spécifique
            Element imageElement = document.selectFirst("div.imgboxart.issue-cover img");

            // Extraire l'attribut src (URL de l'image)
            if (imageElement != null) {
                return imageElement.attr("src");
            } else {
                return "Image non trouvée !";
            }
        } catch (Exception e) {
            return "Erreur lors de l'extraction : " + e.getMessage();
        }
    }

    /**
     * Méthode pour extraire les URLs d'images à partir d'une liste d'URLs.
     *
     * @param pageUrls Liste d'URLs des pages à analyser.
     * @return Une liste des résultats d'extraction des URLs d'images.
     */
    public static List<String> extractImagesFromPages(List<String> pageUrls) {
        // Création d'un ExecutorService pour gérer les threads
        ExecutorService executorService = Executors.newFixedThreadPool(pageUrls.size());
        List<Callable<String>> tasks = new ArrayList<>();

        // Créer une tâche pour chaque URL dans la liste
        for (String url : pageUrls) {
            tasks.add(() -> extractImageFromPage(url));
        }

        try {
            // Exécuter les tâches en parallèle
            List<Future<String>> results = executorService.invokeAll(tasks);

            // Récupérer les résultats
            List<String> imageUrls = new ArrayList<>();
            for (Future<String> result : results) {
                imageUrls.add(result.get());  // Ajouter l'URL d'image (ou l'erreur)
            }

            return imageUrls;

        } catch (Exception e) {
            e.printStackTrace();
            return List.of("Erreur lors de l'exécution des tâches.");
        } finally {
            // Arrêter l'executor
            executorService.shutdown();
        }
    }

    public static void main(String[] args) {
        // Exemple de liste d'URLs de pages à analyser
        List<String> urls = List.of(
            "https://comicvine.gamespot.com/the-amazing-spider-man-65-the-8-deaths-of-spider-m/4000-1089473/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-66-the-spider-wars/4000-1089474/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-67-the-return-of-vulture/4000-1089475/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-68-magic-and-mayhem/4000-1089476/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-69-new-challenges/4000-1089477/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-70-a-journey-into-danger/4000-1089478/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-71-the-spider-man-legacy/4000-1089479/"
        );

        // Appeler la méthode pour extraire les URLs des images
        List<String> imageUrls = extractImagesFromPages(urls);

        // Afficher les résultats
        for (String imageUrl : imageUrls) {
            System.out.println("URL de l'image : " + imageUrl);
        }
    }
}
