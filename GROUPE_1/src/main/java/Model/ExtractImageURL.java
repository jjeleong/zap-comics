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

/* This class allows the extraction of images from comics URLs.
* Indeed, for the search by character, it is necessary to make additional requests
* in order to remove the images, it is an expensive process in requests. This method allows to bypass
* the API by retrieving the links of the images by analyzing the HTML page associated with the comic endpoint.
*/

public class ExtractImageURL {

   
	//Method to extract the URL of an image from an HTML page. 
	   
    public static String extractImageFromPage(String pageUrl) {
        try {    
            Document document = Jsoup.connect(pageUrl).get();
            
            Element imageElement = document.selectFirst("div.imgboxart.issue-cover img");
    
            if (imageElement != null) {
                return imageElement.attr("src");
            } else {
                return "Image non trouvée !";
            }
        } catch (Exception e) {
            return "Erreur lors de l'extraction : " + e.getMessage();
        }
    }

 // Method to extract image URLs from a list of URLs.
     
    public static List<String> extractImagesFromPages(List<String> pageUrls) { 
        ExecutorService executorService = Executors.newFixedThreadPool(pageUrls.size());
        List<Callable<String>> tasks = new ArrayList<>();
        for (String url : pageUrls) {
            tasks.add(() -> extractImageFromPage(url));
        }

        try {  
            List<Future<String>> results = executorService.invokeAll(tasks);

            List<String> imageUrls = new ArrayList<>();
            for (Future<String> result : results) {
                imageUrls.add(result.get());  
            }
            return imageUrls;

        } catch (Exception e) {
            e.printStackTrace();
            return List.of("Erreur lors de l'exécution des tâches.");
        } finally {        
            executorService.shutdown();
        }
    }

    public static void main(String[] args) {
    	// Example list of page URLs to analyze
        List<String> urls = List.of(
            "https://comicvine.gamespot.com/the-amazing-spider-man-65-the-8-deaths-of-spider-m/4000-1089473/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-66-the-spider-wars/4000-1089474/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-67-the-return-of-vulture/4000-1089475/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-68-magic-and-mayhem/4000-1089476/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-69-new-challenges/4000-1089477/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-70-a-journey-into-danger/4000-1089478/",
            "https://comicvine.gamespot.com/the-amazing-spider-man-71-the-spider-man-legacy/4000-1089479/"
        );

    
        List<String> imageUrls = extractImagesFromPages(urls);


        for (String imageUrl : imageUrls) {
            System.out.println("URL de l'image : " + imageUrl);
        }
    }
}
