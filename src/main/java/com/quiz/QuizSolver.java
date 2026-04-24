package com.quiz;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;

public class QuizSolver {
    static final String BASE = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "RA2311003010085"; 

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper om = new ObjectMapper();

        Set<String> seen = new HashSet<>();
        Map<String, Integer> totals = new LinkedHashMap<>();

        for (int poll = 0; poll < 10; poll++) {
            String url = BASE + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.println("Poll " + poll + " response: " + res.body());

            JsonNode root = om.readTree(res.body());
            for (JsonNode e : root.path("events")) {
                String roundId = e.path("roundId").asText();
                String participant = e.path("participant").asText();
                int score = e.path("score").asInt();

                String key = roundId + "|" + participant;
                if (seen.add(key)) {  
                    totals.merge(participant, score, Integer::sum);
                } else {
                    System.out.println("  Skipping duplicate: " + key);
                }
            }

            if (poll < 9) {
                System.out.println("Waiting 5 seconds...");
                Thread.sleep(5000);
            }
        }


        ArrayNode lb = om.createArrayNode();
        int grandTotal = 0;
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        for (Map.Entry<String, Integer> en : sorted) {
            ObjectNode o = om.createObjectNode();
            o.put("participant", en.getKey());
            o.put("totalScore", en.getValue());
            lb.add(o);
            grandTotal += en.getValue();
        }

        System.out.println("\n=== Leaderboard ===");
        System.out.println(lb.toPrettyString());
        System.out.println("Grand Total: " + grandTotal);

        ObjectNode body = om.createObjectNode();
        body.put("regNo", REG_NO);
        body.set("leaderboard", lb);

        HttpRequest submit = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(om.writeValueAsString(body)))
                .build();

        HttpResponse<String> r = client.send(submit, HttpResponse.BodyHandlers.ofString());
        System.out.println("\n=== Submission Result ===");
        System.out.println(r.body());
    }
}
