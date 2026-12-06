package com.quizmaster.app.data;

import android.content.Context;

import com.quizmaster.app.model.Question;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and parses the structured JSON question bank from assets/questions.json.
 */
public final class QuestionBankLoader {
    private static final String ASSET_FILE = "questions.json";

    private QuestionBankLoader() {
    }

    public static List<Question> loadFromAssets(Context context) {
        try (InputStream is = context.getAssets().open(ASSET_FILE);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return parseQuestionsJson(sb.toString());
        } catch (IOException | JSONException e) {
            throw new IllegalStateException("Failed to load question bank from assets", e);
        }
    }

    public static List<Question> parseQuestionsJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<Question> questions = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            long id = obj.getLong("id");
            String category = obj.getString("category");
            String difficulty = obj.getString("difficulty");
            String questionText = obj.getString("question");
            JSONArray optionsArr = obj.getJSONArray("options");
            List<String> options = new ArrayList<>(4);
            for (int j = 0; j < optionsArr.length(); j++) {
                options.add(optionsArr.getString(j));
            }
            int correctIndex = obj.getInt("correctIndex");
            String explanation = obj.optString("explanation", "");
            questions.add(new Question(id, category, difficulty, questionText, options, correctIndex, explanation));
        }
        return questions;
    }
}
