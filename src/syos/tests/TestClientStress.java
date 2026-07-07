package syos.tests;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestClientStress {

    private static final String TARGET_URL = "http://localhost:8080/stock";
    private static final int NUM_REQUESTS = 50; 

    public static void main(String[] args) {
        System.out.println("🚀 STARTING STRESS TEST (50 Concurrent Requests) 🚀");
        System.out.println("Target: " + TARGET_URL);
        
        HttpClient client = HttpClient.newHttpClient();
        ExecutorService executor = Executors.newFixedThreadPool(20); 

        for (int i = 1; i <= NUM_REQUESTS; i++) {
            final int requestId = i;
            executor.submit(() -> {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(TARGET_URL))
                            .GET()
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println("[Client] Request #" + requestId + " | Status: " + response.statusCode() + " | Stock returned successfully.");
                } catch (Exception e) {
                    System.out.println("[Client] Request #" + requestId + " | FAILED: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
            System.out.println("✅ STRESS TEST COMPLETE!");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}