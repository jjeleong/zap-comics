package Model;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class IssueImageAssigner {

    public static void assignImagesToIssues(List<Issue> issues) {
        ExecutorService executorService = Executors.newFixedThreadPool(issues.size());
        List<Callable<Void>> tasks = new ArrayList<>();

        for (Issue issue : issues) {
            tasks.add(() -> {
                String imageUrl = ExtractImageURL.extractImageFromPage(issue.getURL());
                issue.setImageUrl(imageUrl);
                return null;
            });
        }

        try {
            List<Future<Void>> results = executorService.invokeAll(tasks);

            // Wait for all tasks to complete
            for (Future<Void> result : results) {
                result.get(); // Ensures exceptions are propagated if any
            }

            System.out.println("All images assigned to issues.");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error during image assignment.");
        } finally {
            executorService.shutdown();
        }
    }

    public static void main(String[] args) {
        // Example: Create a list of issues with URLs
        List<Issue> issues = new ArrayList<>();
        issues.add(new Issue("1", "Spider-Man 65", null, "Description 1", null, null, 1, null, null, null, "https://comicvine.gamespot.com/the-amazing-spider-man-65-the-8-deaths-of-spider-m/4000-1089473/", "Volume 1"));
        issues.add(new Issue("2", "Spider-Man 66", null, "Description 2", null, null, 2, null, null, null, "https://comicvine.gamespot.com/the-amazing-spider-man-66-the-spider-wars/4000-1089474/", "Volume 2"));
        issues.add(new Issue("3", "Spider-Man 67", null, "Description 3", null, null, 3, null, null, null, "https://comicvine.gamespot.com/the-amazing-spider-man-67-the-return-of-vulture/4000-1089475/", "Volume 3"));

        // Assign images to issues
        assignImagesToIssues(issues);

        // Print issues with assigned image URLs
        for (Issue issue : issues) {
            System.out.println(issue);
        }
    }
}
