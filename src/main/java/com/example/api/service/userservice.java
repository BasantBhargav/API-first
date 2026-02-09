package com.example.api.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.api.models.usermodel;
import com.example.api.repository.userrepository;

@Service
public class userservice {
    @Autowired(required = false)
    private userrepository repository;

    @Value("${gemini.api.url:}")
    private String geminiApiUrl;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    // in-memory fallback
    private final Map<String, usermodel> store = new ConcurrentHashMap<>();

    public userservice() {
    }

    public usermodel addrequest(usermodel user) {
        if (repository != null) {
            return repository.save(user);
        }
        if (user.getId() == null || user.getId().isEmpty()) {
            user.setId(UUID.randomUUID().toString());
        }
        store.put(user.getId(), user);
        return user;
    }

    public List<usermodel> getAll() {
        if (repository != null) {
            return repository.findAll();
        }
        return new ArrayList<>(store.values());
    }

    public Optional<usermodel> getById(String id) {
        if (repository != null) {
            return repository.findById(id);
        }
        return Optional.ofNullable(store.get(id));
    }

    public usermodel update(String id, usermodel user) {
        if (repository != null) {
            user.setId(id);
            return repository.save(user);
        }
        user.setId(id);
        store.put(id, user);
        return user;
    }

    public void deleteById(String id) {
        if (repository != null) {
            repository.deleteById(id);
            return;
        }
        store.remove(id);
    }

    public usermodel processAndSave(String requestText, String apiKey) {
        String responseText = callGemini(requestText, apiKey);
        usermodel user = new usermodel();
        user.setRequest(requestText);
        user.setResponse(responseText);
        return addrequest(user);
    }

    private String callGemini(String requestText, String apiKey) {
        try {
            if (geminiApiUrl == null || geminiApiUrl.isBlank()) {
                return "[error] gemini.api.url not configured";
            }

            // Use provided apiKey if available, otherwise use configured key
            String key = (apiKey != null && !apiKey.isBlank()) ? apiKey : geminiApiKey;
            if (key == null || key.isBlank()) {
                return "[error] no API key provided";
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            // Correct Gemini API v1 payload format
            String payload = "{\n" +
                    "  \"contents\": [\n" +
                    "    {\n" +
                    "      \"parts\": [\n" +
                    "        {\n" +
                    "          \"text\": \"" + escapeJson(requestText) + "\"\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";

            String url = geminiApiUrl.contains("?") ? geminiApiUrl + "&key=" + key : geminiApiUrl + "?key=" + key;

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return resp.body();
            }
            return "[error] status=" + resp.statusCode() + " body=" + resp.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "[exception] " + e.getMessage();
        }
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
