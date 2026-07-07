package syos.tests;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestClientCheckout {

    private static final String CHECKOUT_URL = "http://localhost:8080/checkout";
    private static final int NUM_CUSTOMERS = 10;

    public static void main(String[] args) {
        System.out.println("🛒 STARTING CHECKOUT STRESS TEST (10 Simultaneous Customers) 🛒");
        System.out.println("Each customer is buying 2x S01 at once!");
        System.out.println("This proves synchronized blocks prevent double-selling.\n");

        HttpClient client = HttpClient.newHttpClient();
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 1; i <= NUM_CUSTOMERS; i++) {
            final int customerId = i;
            executor.submit(() -> {
                try {
                    
                    String params = "cart=S01:2:100.00&total=200.00&type=COUNTER";

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(CHECKOUT_URL + "?" + params))
                            .POST(HttpRequest.BodyPublishers.noBody())
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println("[Customer #" + customerId + "] Response: " + response.body());
                } catch (Exception e) {
                    System.out.println("[Customer #" + customerId + "] FAILED: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
            System.out.println("\n✅ CHECKOUT STRESS TEST COMPLETE!");
            System.out.println("Check your server console — you should see synchronized FEFO processing.");
            System.out.println("Check your database — stock should be reduced correctly, no overselling!");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}