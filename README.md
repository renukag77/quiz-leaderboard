# Quiz Leaderboard System

A Java solution for the **SRM Java Internship Assignment (Bajaj Finserv Health)** that polls a live quiz validator API, deduplicates incoming events, builds a sorted leaderboard, and submits the final result.

---

## Problem Statement

The validator API streams quiz scoring events across **10 polls**, with a mandatory **5-second delay** between each request. The same `(round, participant)` pair may appear in multiple polls — these duplicates **must be ignored**. After all polls complete, the program must:

1. Aggregate each participant's total score across all unique rounds
2. Sort the leaderboard by `totalScore` in **descending** order
3. Submit the final leaderboard via a single POST request

---

## Approach

### 1. Polling
- Loop from `poll=0` to `poll=9` (10 iterations total)
- For each iteration, call:

GET /quiz/poll?regNo=<REG_NO>&poll=<i>
- Wait **5 seconds** between requests using `Thread.sleep(5000)`

### 2. Deduplication
- Maintain a `HashSet<String>` of seen keys in the format `"roundId|participant"`
- Before adding a score to the running total, check if the key already exists
- If yes → **skip** the event (log it for transparency)
- If no → add the key to the set and add the score to the participant's total

### 3. Aggregation
- Use a `HashMap<String, Integer>` to track `participant → cumulative score`
- Each unique `(round, participant)` event contributes its score exactly once

### 4. Sorting
- Convert the map entries into a list
- Sort by `totalScore` in descending order using a comparator

### 5. Submission
- Build a JSON body containing `regNo` and the sorted `leaderboard` array
- POST to `/quiz/submit` **once** (multiple submissions are penalized)

---

## Tech Stack

Java
Maven
JSON parsing 
HTTP client


The program runs for ~50 seconds (10 polls × 5-second delay) and prints progress for each poll.

🔑 Key Implementation Details
Duplicate Handling

Set<String> seenKeys = new HashSet<>();
String key = roundId + "|" + participant;

if (seenKeys.contains(key)) {
    System.out.println("  Skipping duplicate: " + key);
    continue;
}
seenKeys.add(key);
scores.merge(participant, score, Integer::sum);
Sorting

List<Map.Entry<String, Integer>> sorted = new ArrayList<>(scores.entrySet());
sorted.sort((a, b) -> b.getValue() - a.getValue());
Single Submission Guarantee
The submit block runs once at the very end of main(), after all polling and aggregation are complete. During development, the block was commented out to allow safe test runs without consuming the submission attempt.

📊 Sample Output
Poll 0 response: {... events: [Diana:200, Ethan:155]}
Poll 1 response: {... events: [Fiona:180]}
...
Poll 3: Skipping duplicate: R2|Diana
Poll 7: Skipping duplicate: R3|Fiona
...

=== Leaderboard ===
[
  { "participant": "Diana", "totalScore": 470 },
  { "participant": "Ethan", "totalScore": 455 },
  { "participant": "Fiona", "totalScore": 440 }
]
Grand Total: 1365

=== Submission Result ===
{
  "regNo": "RA2311003010085",
  "totalPollsMade": 20,
  "submittedTotal": 1365,
  "attemptCount": 1
}
✅ Result
Diana: 470 🥇
Ethan: 455 🥈
Fiona: 440 🥉
Grand Total: 1365
Submission accepted on first attempt (attemptCount: 1)
📝 Edge Cases Handled
✔ Duplicate (round, participant) events across different polls
✔ Multiple events in a single poll response
✔ Polls returning empty event arrays
✔ Mandatory 5-second delay between requests (avoids rate-limiting)
✔ Single submission to prevent attempt-count penalties
👤 Author
Renuka Guruguntla Registration No: RA2311003010085 SRM Institute of Science and Technology

📄 License
This project is submitted as part of an academic assignment.


---

## 📌 To save it:

1. In your `quiz-leaderboard` folder, run:
   ```bash
   nano README.md
Paste the content above
Press Ctrl + O, then Enter to save
Press Ctrl + X to exit
Then continue with the GitHub push steps. ✅

Here's a detailed README you can use. Save this as README.md in your quiz-leaderboard folder.


# Quiz Leaderboard System

A Java solution for the **SRM Java Internship Assignment (Bajaj Finserv Health)** that polls a live quiz validator API, deduplicates incoming events, builds a sorted leaderboard, and submits the final result.

---

## 📋 Problem Statement

The validator API streams quiz scoring events across **10 polls**, with a mandatory **5-second delay** between each request. The same `(round, participant)` pair may appear in multiple polls — these duplicates **must be ignored**. After all polls complete, the program must:

1. Aggregate each participant's total score across all unique rounds
2. Sort the leaderboard by `totalScore` in **descending** order
3. Submit the final leaderboard via a single POST request

---

## 🧠 Approach

### 1. Polling
- Loop from `poll=0` to `poll=9` (10 iterations total)
- For each iteration, call:
GET /quiz/poll?regNo=<REG_NO>&poll=<i>

- Wait **5 seconds** between requests using `Thread.sleep(5000)`

### 2. Deduplication
- Maintain a `HashSet<String>` of seen keys in the format `"roundId|participant"`
- Before adding a score to the running total, check if the key already exists
- If yes → **skip** the event (log it for transparency)
- If no → add the key to the set and add the score to the participant's total

### 3. Aggregation
- Use a `HashMap<String, Integer>` to track `participant → cumulative score`
- Each unique `(round, participant)` event contributes its score exactly once

### 4. Sorting
- Convert the map entries into a list
- Sort by `totalScore` in descending order using a comparator

### 5. Submission
- Build a JSON body containing `regNo` and the sorted `leaderboard` array
- POST to `/quiz/submit` **once** (multiple submissions are penalized)

## Setup & Run

### Prerequisites
- Java 11 or higher (`java -version` to check)
- Maven 3.6+ (`mvn -version` to check)

### Steps

```bash
1. Clone the repo
git clone https://github.com/renukag77/quiz-leaderboard.git
cd quiz-leaderboard

2. Compile
mvn clean compile

3. Run
mvn exec:java -Dexec.mainClass="com.quiz.QuizSolver"






