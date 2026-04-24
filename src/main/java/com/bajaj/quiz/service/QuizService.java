package com.bajaj.quiz.service;

import com.bajaj.quiz.model.LeaderboardEntry;
import com.bajaj.quiz.model.PollResponse;
import com.bajaj.quiz.model.SubmitRequest;
import com.bajaj.quiz.model.SubmitResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class QuizService {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";

    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public QuizService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper();
    }

    public PollResponse poll(String regNo, int pollIndex) throws Exception {
        String url = BASE_URL + "/quiz/messages?regNo=" + regNo + "&poll=" + pollIndex;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Poll " + pollIndex + " failed with HTTP " +
                    response.statusCode() + ": " + response.body());
        }

        return mapper.readValue(response.body(), PollResponse.class);
    }

    public SubmitResponse submit(String regNo, List<LeaderboardEntry> leaderboard) throws Exception {
        String url = BASE_URL + "/quiz/submit";

        SubmitRequest submitRequest = new SubmitRequest(regNo, leaderboard);
        String requestBody = mapper.writeValueAsString(submitRequest);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new RuntimeException("Submit failed with HTTP " +
                    response.statusCode() + ": " + response.body());
        }

        return mapper.readValue(response.body(), SubmitResponse.class);
    }
}
