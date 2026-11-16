import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TriviaGame {

    public static void main(String[] args) {
        // For the check-in, these values are hard-coded.
        // In the final version, the user will choose them.
        int amount = 5;
        int category = 18; // 18 = Science: Computers
        String difficulty = "easy";

        String url = buildUrl(amount, category, difficulty);
        System.out.println("Request URL: " + url);

        String json = getResponseText(url);
        if (json != null) {
            System.out.println(json);
        }
    }

    // Builds the Open Trivia Database URL from the user's choices.
    public static String buildUrl(int amount, int category, String difficulty) {
        return "https://opentdb.com/api.php?amount=" + amount
                + "&category=" + category
                + "&difficulty=" + difficulty
                + "&type=multiple";
    }

    // Sends the request and returns the response text if the status code is 200.
    public static String getResponseText(String url) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return response.body();
            } else {
                System.out.println("Request failed. Status code: " + response.statusCode());
            }
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
        return null;
    }
}
