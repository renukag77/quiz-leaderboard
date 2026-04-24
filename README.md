Quiz Leaderboard System

Solution for Bajaj Finserv Health Limited - Java Qualifier

Approach: 
1. Poll the validator API 10 times (poll=0 to 9) with 5-second delays
2. Deduplicate events using composite key `roundId + participant`
3. Aggregate scores per participant using a HashMap
4. Sort leaderboard by totalScore descending
5. Submit final leaderboard once

## Tech Stack
- Java 
- Maven
- JSON parsing
- Built-in HttpClient


How to Run:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.quiz.QuizSolver"
