package cn.lysoy.langgraphstudy.knowledge;

@Component
public class WebSearchService {

    private final String tavilyApiKey;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public WebSearchService() {
        this.tavilyApiKey = System.getenv("TAVILY_API_KEY");
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClient.newHttpClient();
    }

    public String search(String query) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.tavily.com/search"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        String.format("""
                                {"api_key": "%s", "query": "%s", "max_results": 5}
                                """, tavilyApiKey, query)))
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        JsonNode results = objectMapper.readTree(response.body());
        StringBuilder context = new StringBuilder();
        for (JsonNode result : results.get("results")) {
            context.append("标题: ").append(result.get("title").asText()).append("\n");
            context.append("内容: ").append(result.get("content").asText()).append("\n\n");
        }
        return context.toString();
    }
}