package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Klien HTTP untuk API OpenAI-compatible (POST {endpoint}/chat/completions). */
public class OpenAiChatClient implements ChatTransport {
    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public OpenAiChatClient(String endpoint, String apiKey, String model) {
        String e = endpoint == null ? "" : endpoint.trim();
        this.endpoint = e.endsWith("/") ? e.substring(0, e.length() - 1) : e;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String complete(String systemPrompt, String userPrompt) {
        String body = "{\"model\":" + Json.quote(model) + ",\"temperature\":0.4,\"messages\":["
                + "{\"role\":\"system\",\"content\":" + Json.quote(systemPrompt) + "},"
                + "{\"role\":\"user\",\"content\":" + Json.quote(userPrompt) + "}]}";
        HttpRequest req;
        try {
            req = HttpRequest.newBuilder(URI.create(endpoint + "/chat/completions"))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        } catch (IllegalArgumentException e) {
            throw new DomainException("Endpoint AI tidak valid: " + endpoint, e);
        }
        HttpResponse<String> res;
        try {
            res = http.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new DomainException("Tidak dapat menghubungi layanan AI: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan", e);
        }
        if (res.statusCode() / 100 != 2) {
            throw new DomainException("Layanan AI menjawab status " + res.statusCode());
        }
        try {
            Map<String, Object> root = (Map<String, Object>) Json.parse(res.body());
            List<Object> choices = (List<Object>) root.get("choices");
            Map<String, Object> first = (Map<String, Object>) choices.get(0);
            Map<String, Object> message = (Map<String, Object>) first.get("message");
            return String.valueOf(message.get("content"));
        } catch (DomainException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new DomainException("Format balasan layanan AI tidak dikenali", e);
        }
    }
}
