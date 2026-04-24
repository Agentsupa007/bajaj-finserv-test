# Bajaj Finserv Internship Test

Built a Java application that polls a quiz API 10 times, aggregates participant scores, and submits a leaderboard.

## How it works

The program calls **GET /quiz/messages** 10 times with a 5 second delay between each call. Each response contains score events with a round ID, participant name, and score. Since the same event can appear across multiple polls, each event is tracked using a **roundId + participant** key to ensure it is counted only once we are adding it to set data structure. We calc each user's current total using a hashmap. Once polling is complete scores are totalled per participant then sorted in descending order and submitted via **POST /quiz/submit**.

## Tech Stack

- Java 21
- Jackson (JSON parsing)
- Maven

## Run

```bash
mvn clean package
java -jar target/quiz-leaderboard.jar
```
