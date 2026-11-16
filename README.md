# Trivia Game (CS1720 Project 3)

A quiz game that uses the Open Trivia Database API: https://opentdb.com/api_config.php

## Checkpoint (Project 3A)
`TriviaGame.java` sends a request to the API with hard-coded choices and prints the JSON response if the status code is 200.

Example request URL (5 easy questions about computers):
https://opentdb.com/api.php?amount=5&category=18&difficulty=easy&type=multiple

## Plan for the final version (Project 3B)
- Ask the user how many questions, which category, and which difficulty.
- Build the request URL from those choices.
- Parse the JSON into Java data (question, correct answer, wrong answers).
- Ask each question, shuffle the answer choices, and check the user's answer.
- Keep score and show the final score and percentage at the end.

Planned methods: `buildUrl`, `getResponseText`, `parseQuestions`, `askQuestion`, `showFinalScore`.

## Run
```
javac TriviaGame.java
java TriviaGame
```
