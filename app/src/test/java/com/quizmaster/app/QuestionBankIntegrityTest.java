package com.quizmaster.app;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Validates the bundled 150-question assets/questions.json database integrity on JVM.
 */
public class QuestionBankIntegrityTest {

    @Test
    public void bundledQuestionBankHas150ValidQuestionsAcrossAllCategoriesAndDifficulties() throws Exception {
        File jsonFile = new File("src/main/assets/questions.json");
        if (!jsonFile.exists()) {
            jsonFile = new File("app/src/main/assets/questions.json");
        }
        assertTrue("questions.json must exist at " + jsonFile.getAbsolutePath(), jsonFile.exists());

        String content = new String(Files.readAllBytes(jsonFile.toPath()), StandardCharsets.UTF_8);

        Pattern itemPattern = Pattern.compile(
                "\\{\"id\":(\\d+),\"category\":\"([^\"]+)\",\"difficulty\":\"([^\"]+)\","
                        + "\"question\":\"(.*?)\",\"options\":\\[(.*?)\\],\"correctIndex\":(\\d),"
                        + "\"explanation\":\"(.*?)\"\\}");

        Matcher matcher = itemPattern.matcher(content);
        int totalCount = 0;
        Set<Integer> uniqueIds = new HashSet<>();
        Map<String, Integer> bucketCounts = new HashMap<>();

        while (matcher.find()) {
            totalCount++;
            int id = Integer.parseInt(matcher.group(1));
            String category = matcher.group(2);
            String difficulty = matcher.group(3);
            String question = matcher.group(4);
            String optionsRaw = matcher.group(5);
            int correctIndex = Integer.parseInt(matcher.group(6));
            String explanation = matcher.group(7);

            assertTrue("Duplicate id: " + id, uniqueIds.add(id));
            assertTrue("Empty question for id " + id, !question.trim().isEmpty());
            assertTrue("Empty explanation for id " + id, !explanation.trim().isEmpty());
            assertTrue("correctIndex out of bounds for id " + id, correctIndex >= 0 && correctIndex <= 3);

            // Count 4 quoted options
            Matcher optMatcher = Pattern.compile("\"((?:\\\\\"|[^\"])*)\"").matcher(optionsRaw);
            int optCount = 0;
            while (optMatcher.find()) {
                assertTrue("Empty option for id " + id, !optMatcher.group(1).trim().isEmpty());
                optCount++;
            }
            assertEquals("Question " + id + " must have 4 options", 4, optCount);

            String key = category + "_" + difficulty;
            bucketCounts.put(key, bucketCounts.getOrDefault(key, 0) + 1);
        }

        assertEquals(150, totalCount);

        String[] categories = {"science", "history", "tech", "math", "arts"};
        String[] difficulties = {"easy", "medium", "hard"};
        for (String cat : categories) {
            for (String diff : difficulties) {
                String key = cat + "_" + diff;
                assertEquals("Bucket " + key + " must have 10 questions",
                        Integer.valueOf(10), bucketCounts.get(key));
            }
        }
    }
}
