package org.example.browseruse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * OpenAI 互換 API を直接呼び出して次アクションを決定するプランナーです。
 */
public final class OpenAiCompatibleBrowserPlanner implements BrowserPlanner {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient;
    private final URI endpoint;
    private final String apiKey;
    private final String modelName;

    /**
     * OpenAI 互換 API を直接呼び出して次アクションを決定するプランナーを生成します。
     * 
     * @param apiKey    OpenAI API キー
     * @param modelName 使用するモデル名
     */
    public OpenAiCompatibleBrowserPlanner(String apiKey, String modelName) {
        this(apiKey, modelName, URI.create(System.getenv().getOrDefault("OPENAI_BASE_URL", "https://api.openai.com")));
    }

    /**
     * OpenAI 互換 API を直接呼び出して次アクションを決定するプランナーを生成します。
     * 
     * @param apiKey    OpenAI API キー
     * @param modelName 使用するモデル名
     * @param baseUri   API のベース URI
     */
    public OpenAiCompatibleBrowserPlanner(String apiKey, String modelName, URI baseUri) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        this.endpoint = baseUri.resolve("/v1/chat/completions");
        this.apiKey = apiKey;
        this.modelName = modelName;
    }

    /**
     * 指定された目的とページスナップショットに基づいて次のブラウザ操作を決定します。
     * 
     * @param goal     ユーザーの目的
     * @param snapshot ページのスナップショット
     * @return 次のブラウザ操作
     */
    @Override
    public BrowserAction decide(String goal, PageSnapshot snapshot) {
        try {
            String requestBody = buildRequestBody(goal, snapshot);
            HttpRequest request = HttpRequest.newBuilder(endpoint)
                    .timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("LLM request failed with status " + response.statusCode());
            }

            JsonNode root = MAPPER.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            BrowserAction action = BrowserActionParser.parse(content);
            System.out.printf("LLM response: %s%n", content);
            if (action.type() == BrowserActionType.DONE) {
                throw new IllegalStateException("LLM returned invalid or non-actionable output.");
            }
            return action;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("LLM request interrupted.", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("LLM request failed.", ex);
        }
    }

    /**
     * 指定された目的とページスナップショットに基づいて LLM へのリクエストボディを構築します。
     * 
     * @param goal     ユーザーの目的
     * @param snapshot ページのスナップショット
     * @return リクエストボディの JSON 文字列
     * @throws IOException JSON 文字列の構築に失敗した場合
     */
    private String buildRequestBody(String goal, PageSnapshot snapshot) throws IOException {
        String prompt = PromptComposer.compose(goal, snapshot);
        String json = MAPPER.writeValueAsString(new Object() {
            public final String model = modelName;
            public final Object[] messages = new Object[] {
                    new Object() {
                        public final String role = "system";
                        public final String content = "Return only strict JSON with keys action, target, value, note.";
                    },
                    new Object() {
                        public final String role = "user";
                        public final Object[] content = new Object[] {
                                new Object() {
                                    public final String type = "text";
                                    public final String text = prompt;
                                },
                                new Object() {
                                    public final String type = "image_url";
                                    public final Object image_url = new Object() {
                                        public final String url = "data:image/png;base64,"
                                                + snapshot.screenshotBase64();
                                    };
                                }
                        };
                    }
            };
            public final double temperature = 0.0;
        });
        return json;
    }

}