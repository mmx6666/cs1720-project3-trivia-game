import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

import org.json.JSONArray;
import org.json.JSONObject;

public class TriviaGame {

    // Categories the user can choose from (Open Trivia Database category IDs)
    public static final int[] CATEGORY_IDS = {9, 17, 18, 21, 22, 23, 27};
    public static final String[] CATEGORY_NAMES = {"General Knowledge", "Science & Nature",
            "Computers", "Sports", "Geography", "History", "Animals"};

    // File that keeps the score of every game played
    public static final String SCORE_FILE = "scores.txt";

    public static void main(String[] args) throws IOException {
        Scanner console = new Scanner(System.in);
        System.out.println("Welcome to the Trivia Game!");

        String playAgain = "y";
        while (playAgain.equals("y")) {
            playGame(console);
            System.out.print("Play again? (y/n): ");
            playAgain = console.nextLine().trim().toLowerCase();
        }

        showPastScores();
        System.out.println("Thanks for playing!");
    }

    // Plays one full game: asks for choices, gets questions, quizzes the user, saves the score
    public static void playGame(Scanner console) throws IOException {
        System.out.print("What is your name? ");
        String name = console.nextLine().trim();

        int amount = getNumberInRange(console, "How many questions (1-10)? ", 1, 10);

        System.out.println("Categories:");
        for (int i = 0; i < CATEGORY_NAMES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + CATEGORY_NAMES[i]);
        }
        int choice = getNumberInRange(console, "Choose a category (1-" + CATEGORY_NAMES.length + "): ",
                1, CATEGORY_NAMES.length);
        int category = CATEGORY_IDS[choice - 1];

        String difficulty = getDifficulty(console);

        String url = buildUrl(amount, category, difficulty);
        String json = getResponseText(url);
        if (json == null) {
            return;
        }

        ArrayList<String[]> questions = parseQuestions(json);
        if (questions.size() == 0) {
            System.out.println("No questions were found. Try a different category or difficulty.");
            return;
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (askQuestion(console, questions.get(i), i + 1)) {
                score++;
            }
        }

        showFinalScore(score, questions.size());
        saveScore(name, CATEGORY_NAMES[choice - 1], difficulty, score, questions.size());
    }

    // Keeps asking until the user types a whole number between min and max
    public static int getNumberInRange(Scanner console, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = console.nextLine().trim();
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number, so ask again
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    // Keeps asking until the user types easy, medium, or hard
    public static String getDifficulty(Scanner console) {
        while (true) {
            System.out.print("Difficulty (easy, medium, hard): ");
            String difficulty = console.nextLine().trim().toLowerCase();
            if (difficulty.equals("easy") || difficulty.equals("medium") || difficulty.equals("hard")) {
                return difficulty;
            }
            System.out.println("Please type easy, medium, or hard.");
        }
    }

    // Builds the Open Trivia Database URL from the user's choices
    public static String buildUrl(int amount, int category, String difficulty) {
        return "https://opentdb.com/api.php?amount=" + amount
                + "&category=" + category
                + "&difficulty=" + difficulty
                + "&type=multiple";
    }

    // Sends the request and returns the response text if the status code is 200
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

    // Turns the JSON text into a list of questions.
    // Each question is a String array: [question, correct answer, wrong 1, wrong 2, wrong 3]
    public static ArrayList<String[]> parseQuestions(String json) {
        ArrayList<String[]> questions = new ArrayList<String[]>();
        JSONObject data = new JSONObject(json);

        if (data.getInt("response_code") != 0) {
            System.out.println("The API could not return questions (response_code "
                    + data.getInt("response_code") + ").");
            return questions;
        }

        JSONArray results = data.getJSONArray("results");
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.getJSONObject(i);
            JSONArray wrong = item.getJSONArray("incorrect_answers");

            String[] question = new String[2 + wrong.length()];
            question[0] = decodeHtml(item.getString("question"));
            question[1] = decodeHtml(item.getString("correct_answer"));
            for (int j = 0; j < wrong.length(); j++) {
                question[2 + j] = decodeHtml(wrong.getString(j));
            }
            questions.add(question);
        }
        return questions;
    }

    // Replaces common HTML codes in the API text with normal characters
    public static String decodeHtml(String text) {
        return text.replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&rsquo;", "'")
                .replace("&lsquo;", "'")
                .replace("&ldquo;", "\"")
                .replace("&rdquo;", "\"")
                .replace("&eacute;", "e")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }

    // Asks one question with shuffled choices. Returns true if the user is correct.
    public static boolean askQuestion(Scanner console, String[] question, int number) {
        ArrayList<String> choices = new ArrayList<String>();
        for (int i = 1; i < question.length; i++) {
            choices.add(question[i]);
        }
        Collections.shuffle(choices);

        System.out.println();
        System.out.println("Question " + number + ": " + question[0]);
        for (int i = 0; i < choices.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + choices.get(i));
        }

        int pick = getNumberInRange(console, "Your answer (1-" + choices.size() + "): ", 1, choices.size());
        String answer = choices.get(pick - 1);

        if (answer.equals(question[1])) {
            System.out.println("Correct!");
            return true;
        } else {
            System.out.println("Wrong. The correct answer is: " + question[1]);
            return false;
        }
    }

    // Shows the final score, the percentage, and a short message
    public static void showFinalScore(int score, int total) {
        double percent = 100.0 * score / total;
        System.out.println();
        System.out.println("You got " + score + " out of " + total + " correct.");
        System.out.printf("Your score: %.1f%%%n", percent);

        if (percent >= 80) {
            System.out.println("Great job!");
        } else if (percent >= 50) {
            System.out.println("Good effort!");
        } else {
            System.out.println("Keep practicing!");
        }
    }

    // Adds this game's result to the end of the score file
    public static void saveScore(String name, String category, String difficulty,
            int score, int total) throws IOException {
        PrintStream out = new PrintStream(new FileOutputStream(SCORE_FILE, true));
        out.println(name + " - " + category + " (" + difficulty + "): " + score + "/" + total);
        out.close();
    }

    // Prints every saved score from the score file
    public static void showPastScores() throws IOException {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return;
        }
        System.out.println();
        System.out.println("Past scores:");
        Scanner in = new Scanner(file);
        while (in.hasNextLine()) {
            System.out.println("  " + in.nextLine());
        }
        in.close();
    }
}
