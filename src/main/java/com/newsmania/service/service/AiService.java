package com.newsmania.service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();


    public Map<String, String> generateSummaryAndSentiment(String articleContent) {
        Map<String, String> result = new HashMap<>();
        result.put("summary", "Summary not available.");
        result.put("sentiment", "NEUTRAL");
        result.put("examRelevance", "General Knowledge");
        result.put("keyVocabulary", "No difficult words found.");

        if (articleContent == null || articleContent.length() < 100) {
            return result;
        }

        try {
            // 1. THE UPGRADED EDUCATIONAL PROMPT
            String prompt = "You are an expert news editor and a UPSC/MPSC exam tutor. Analyze the following article and provide exactly four things:\n" +
                    "1. A crisp, 3-bullet point summary.\n" +
                    "2. The sentiment of the article (Exactly one word: POSITIVE, NEGATIVE, or NEUTRAL).\n" +
                    "3. Exam Relevance (Is this useful for UPSC, MPSC, Banking, NDA, or General? Name up to 2 exams).\n" +
                    "4. Vocabulary: Extract 2 difficult words from the text and give their simple English meaning.\n\n" +
                    "Format your response EXACTLY like this:\n" +
                    "SUMMARY:\n- point 1\n- point 2\n- point 3\n" +
                    "SENTIMENT: [Your Word]\n" +
                    "EXAM RELEVANCE: [Exams]\n" +
                    "VOCABULARY:\n1. [Word] - [Meaning]\n2. [Word] - [Meaning]\n\n" +
                    "Article Text:\n" + articleContent;

            Map<String, Object> textPart = Map.of("text", prompt);
            Map<String, Object> parts = Map.of("parts", List.of(textPart));
            Map<String, Object> requestBody = Map.of("contents", List.of(parts));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            String requestUrl = apiUrl + "?key=" + apiKey;

            String responseStr = restTemplate.postForObject(requestUrl, request, String.class);
            JsonNode rootNode = objectMapper.readTree(responseStr);
            String aiText = rootNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();

            // 2. PARSE THE NEW UPGRADED RESPONSE
            if (aiText.contains("SUMMARY:") && aiText.contains("SENTIMENT:")) {
                String summary = aiText.substring(aiText.indexOf("SUMMARY:") + 8, aiText.indexOf("SENTIMENT:")).trim();
                String sentiment = aiText.substring(aiText.indexOf("SENTIMENT:") + 10, aiText.indexOf("EXAM RELEVANCE:")).trim().toUpperCase().replaceAll("[^A-Z]", "");
                String exam = aiText.substring(aiText.indexOf("EXAM RELEVANCE:") + 15, aiText.indexOf("VOCABULARY:")).trim();
                String vocab = aiText.substring(aiText.indexOf("VOCABULARY:") + 11).trim();

                result.put("summary", summary);
                result.put("sentiment", sentiment);
                result.put("examRelevance", exam);
                result.put("keyVocabulary", vocab);
            } else {
                result.put("summary", aiText); // Fallback
            }

            log.info("AI Generation Complete. Sentiment: {}, Exam: {}", result.get("sentiment"), result.get("examRelevance"));

        } catch (Exception e) {
            log.error("AI Generation failed due to API limits. Aborting this request.");
            return null; // Return null instead of fake fallback data!
        }

        return result;
    }
}