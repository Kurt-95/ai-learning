package demo.day1212;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Minimal chat completion call: no framework, JDK HttpClient + Jackson only.
 * Config comes from environment variables; never hard-code the API key.
 *
 *   LLM_BASE_URL  e.g. https://api.deepseek.com/v1
 *   LLM_MODEL     e.g. deepseek-chat
 *   LLM_API_KEY   your own key, keep it out of the repo
 */
public class ChatCall {

    private static final String SYSTEM_PROMPT =
            "你是 Java 后端顾问。回答控制在三句话内，先给结论再说原因。";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        String baseUrl = env("LLM_BASE_URL");
        String apiKey = env("LLM_API_KEY");
        String model = env("LLM_MODEL");

        String question = "Spring 的 @Transactional 为什么在同类内部调用时失效？";

        // History keeps the model informed about what it already said.
        List<Map<String, String>> history = new ArrayList<>();

        System.out.println("=== Round 1 ===");
        String answer1 = chat(baseUrl, apiKey, model, history, question);
        System.out.println(answer1);

        // Put the previous turn back verbatim. Never rewrite your own answer.
        history.add(Map.of("role", "user", "content", question));
        history.add(Map.of("role", "assistant", "content", answer1));

        System.out.println();
        System.out.println("=== Round 2 (same process, history kept) ===");
        String answer2 = chat(baseUrl, apiKey, model, history, "那我用 AopContext 能解吗？");
        System.out.println(answer2);

        System.out.println();
        System.out.println("Restart the program and it forgets everything: the server is stateless.");
    }

    private static String chat(String baseUrl, String apiKey, String model,
                              List<Map<String, String>> history, String userInput) throws Exception {

        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", model);

        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM_PROMPT);
        for (Map<String, String> turn : history) {
            messages.addObject().put("role", turn.get("role")).put("content", turn.get("content"));
        }
        messages.addObject().put("role", "user").put("content", userInput);

        body.put("temperature", 0.8);
        body.put("max_tokens", 800);
        body.put("stream", false);

        String payload = MAPPER.writeValueAsString(body);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        for (int attempt = 1; attempt <= 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                    .build();

            long start = System.nanoTime();
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            long costMs = (System.nanoTime() - start) / 1_000_000;

            int code = response.statusCode();
            if (code == 200) {
                System.err.println("[raw] " + MAPPER.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(MAPPER.readTree(response.body())));
                JsonNode root = MAPPER.readTree(response.body());
                JsonNode usage = root.path("usage");
                JsonNode choice = root.path("choices").path(0);

                // finish_reason == "length" means the answer was cut off, not shortened.
                if ("length".equals(choice.path("finish_reason").asText())) {
                    System.err.println("[warn] output truncated by max_tokens");
                }
                System.err.printf("[info] %dms prompt=%d completion=%d%n",
                        costMs,
                        usage.path("prompt_tokens").asInt(),
                        usage.path("completion_tokens").asInt());

                return choice.path("message").path("content").asText();
            }

            // Retry only transient failures. 400/401 will not fix themselves.
            System.err.printf("[warn] HTTP %d on attempt %d: %s%n", code, attempt, response.body());
            if (code != 429 && code < 500) {
                throw new IllegalStateException("non-retryable status " + code);
            }
            Thread.sleep(1000L * (1L << (attempt - 1))); // 1s, 2s, 4s
        }
        throw new IllegalStateException("call failed after retries");
    }

    private static String env(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("missing env var: " + name);
        }
        return value;
    }
}