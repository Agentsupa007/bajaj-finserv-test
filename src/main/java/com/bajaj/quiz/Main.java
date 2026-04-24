package com.bajaj.quiz;

import com.bajaj.quiz.model.Event;
import com.bajaj.quiz.model.LeaderboardEntry;
import com.bajaj.quiz.model.PollResponse;
import com.bajaj.quiz.model.SubmitResponse;
import com.bajaj.quiz.service.QuizService;

import java.util.*;
import java.util.stream.Collectors;

public class Main {

    private static final String REG_NO      = "RA2311003010567";
    private static final int    TOTAL_POLLS = 10;
    private static final int    DELAY_MS    = 5000;

    public static void main(String[] args) throws Exception {
        QuizService service = new QuizService();

        Set<String>          seenKeys = new HashSet<>();
        Map<String, Integer> scores   = new LinkedHashMap<>();

        for (int poll = 0; poll < TOTAL_POLLS; poll++) {
            PollResponse response = service.poll(REG_NO, poll);

            for (Event event : response.getEvents()) {
                String key = event.getRoundId() + "_" + event.getParticipant();
                if (seenKeys.add(key)) {
                    scores.merge(event.getParticipant(), event.getScore(), Integer::sum);
                }
            }

            if (poll < TOTAL_POLLS - 1) {
                Thread.sleep(DELAY_MS);
            }
        }

        List<LeaderboardEntry> leaderboard = scores.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> new LeaderboardEntry(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        SubmitResponse result = service.submit(REG_NO, leaderboard);
        System.out.println(result);
    }
}
