# Trivia Game (CS1720 Project 3)

A text-based quiz game that uses the Open Trivia Database API: https://opentdb.com/api_config.php

## What it does
1. Asks the player's name, how many questions (1-10), a category, and a difficulty.
2. Builds the request URL from those choices, for example:
   https://opentdb.com/api.php?amount=5&category=18&difficulty=easy&type=multiple
3. Sends the request and parses the JSON (`response_code`, `results`, `question`, `correct_answer`, `incorrect_answers`) into Java data.
4. Asks each question with the answer choices shuffled and checks the player's answer.
5. Shows the final score, the percentage, and a short message.
6. Saves every game's score to `scores.txt` and shows all past scores at the end (extra feature: file reading and writing).

## Methods
| Method | What it does |
|---|---|
| `main` | Runs games until the player stops, then shows past scores |
| `playGame` | Runs one game from start to finish |
| `getNumberInRange` | Asks until the player types a whole number in a range |
| `getDifficulty` | Asks until the player types easy, medium, or hard |
| `buildUrl` | Builds the request URL from the player's choices |
| `getResponseText` | Sends the request and returns the JSON text if the status code is 200 |
| `parseQuestions` | Turns the JSON text into a list of questions |
| `decodeHtml` | Replaces HTML codes like `&quot;` with normal characters |
| `askQuestion` | Asks one question and returns whether the answer is correct |
| `showFinalScore` | Shows the score, percentage, and a message |
| `saveScore` | Adds the game's result to `scores.txt` |
| `showPastScores` | Prints every saved score |

## Run
The program uses the org.json library in `lib/`.

Windows:
```
javac -cp lib/json-20260814.jar TriviaGame.java
java -cp ".;lib/json-20260814.jar" TriviaGame
```

Mac / Linux:
```
javac -cp lib/json-20260814.jar TriviaGame.java
java -cp ".:lib/json-20260814.jar" TriviaGame
```
