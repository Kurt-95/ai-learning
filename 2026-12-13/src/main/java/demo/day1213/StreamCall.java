package demo.day1213;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.stream.Stream;

/**
 * Streaming chat completion over SSE: read frame by frame, assemble deltas.
 * Config comes from environment variables; never hard-code the API key.
 *
 *   LLM_BASE_URL  e.g. https://api.deepseek.com/v1
 *   LLM_MODEL     e.g. deepseek-chat
 *   LLM_API_KEY   your own key, keep it out of the repo
 */
public class StreamCall {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        String baseUrl = env("LLM_BASE_URL");
        String apiKey = env("LLM_API_KEY");
        String model = env("LLM_MODEL");

        String question = "用三句话说明 SSE 为什么适合大模型流式输出。";

        StringBuilder answer = new StringBuilder();
        StringBuilder reasoning = new StringBuilder();
        // Lambdas cannot capture mutable locals, so keep one-element holders.
        String[] finishReason = {null};
        long[] firstFrameAt = {-1};
        long start = System.nanoTime();

        try (Stream<String> lines = stream(baseUrl, apiKey, model, question)) {
            lines.filter(l -> l.startsWith("data:"))
                 .map(l -> l.substring(5).trim())
                 .takeWhile(p -> !p.equals("[DONE]"))
                 .forEach(payload -> {
                     try {
                         if (firstFrameAt[0] < 0) {
                             firstFrameAt[0] = (System.nanoTime() - start) / 1_000_000;
                         }
                         JsonNode root = MAPPER.readTree(payload);
                         JsonNode choice = root.path("choices").path(0);
                         JsonNode delta = choice.path("delta");

                         String piece = delta.path("content").asText("");
                         String think = delta.path("reasoning_content").asText("");
                         if (!think.isEmpty()) reasoning.append(think);
                         if (!piece.isEmpty()) {
                             answer.append(piece);          // never trim: spaces belong to the text
                             System.out.print(piece);
                             System.out.flush();           // flush is what makes it look live
                         }
                         String fr = choice.path("finish_reason").asText("");
                         if (!fr.isEmpty()) finishReason[0] = fr;
                     } catch (Exception e) {
                         // A single bad frame must not kill the whole stream.
                         System.err.println("[warn] bad frame: " + payload);
                     }
                 });
        }

        long total = (System.nanoTime() - start) / 1_000_000;

        System.out.println();
        System.out.printf("%nTTFT=%dms total=%dms finish_reason=%s%n",
                firstFrameAt[0], total, finishReason[0] == null ? "unknown" : finishReason[0]);
        if ("length".equals(finishReason[0])) {
            System.err.println("[warn] output truncated by max_tokens, do not treat it as complete");
        }
        if (!reasoning.isEmpty()) {
            System.out.println("[info] reasoning chars: " + reasoning.length());
        }
        System.out.println("[info] assembled chars: " + answer.length());
    }

    private static Stream<String> stream(String baseUrl, String apiKey, String model, String question)
            throws Exception {

        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", model);
        body.put("stream", true);
        body.put("temperature", 0.3);
        body.put("max_tokens", 600);

        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system")
                .put("content", "你是 Java 后端顾问，回答简洁，先结论后原因。");
        messages.addObject().put("role", "user").put("content", question);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                // No whole-request timeout here: a long answer would be cut in half.
                // Guard instead by an idle timeout or a heartbeat frame from upstream.
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(
                        MAPPER.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        // One request only. ofLines() decodes UTF-8 per line, so Chinese never splits badly.
        HttpResponse<Stream<String>> response =
                client.send(request, HttpResponse.BodyHandlers.ofLines());

        if (response.statusCode() != 200) {
            String error = response.body().reduce("", (a, b) -> a + b);
            throw new IllegalStateException("HTTP " + response.statusCode() + ": " + error);
        }
        return response.body();
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("missing env var: " + name);
        }
        return value;
    }
}
