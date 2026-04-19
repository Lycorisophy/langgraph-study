package cn.lysoy.langgraphstudy.knowledge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class WebSearchService {

    private final String tavilyApiKey;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public WebSearchService(@Value("${tavily.api-key:}") String tavilyApiKey) {
        this.tavilyApiKey = tavilyApiKey != null && !tavilyApiKey.isEmpty()
                ? tavilyApiKey
                : System.getenv().getOrDefault("TAVILY_API_KEY", "");
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClient.newHttpClient();
    }

    public String search(String query) throws Exception {
        if (tavilyApiKey == null || tavilyApiKey.isEmpty()) {
            return "未配置 Tavily API Key（tavily.api-key 或环境变量 TAVILY_API_KEY），跳过联网搜索。";
        }

        ObjectNode body = objectMapper.createObjectNode();
        body.put("api_key", tavilyApiKey);
        body.put("query", query);
        body.put("max_results", 5);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.tavily.com/search"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        JsonNode results = objectMapper.readTree(response.body());
        if (!results.has("results") || !results.get("results").isArray()) {
            return response.body();
        }

        StringBuilder context = new StringBuilder();
        for (JsonNode result : results.get("results")) {
            if (result.has("title")) {
                context.append("标题: ").append(result.get("title").asText()).append("\n");
            }
            if (result.has("content")) {
                context.append("内容: ").append(result.get("content").asText()).append("\n\n");
            }
        }
        return context.toString();
    }
}
