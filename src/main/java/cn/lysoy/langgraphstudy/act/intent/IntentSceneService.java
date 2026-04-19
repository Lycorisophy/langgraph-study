package cn.lysoy.langgraphstudy.act.intent;

import org.springframework.stereotype.Service;

@Service
public class IntentSceneService {

    private final IntentSceneClassifier classifier;
    private final ObjectMapper objectMapper;

    public IntentSceneService(IntentSceneClassifier classifier) {
        this.classifier = classifier;
        this.objectMapper = new ObjectMapper();
    }

    public ClassificationResult classify(String userInput) {
        // 1. 调用 LLM 获取原始字符串
        String llmResponse = classifier.classify(userInput);

        // 2. 解析 LLM 返回的 JSON
        try {
            JsonNode root = objectMapper.readTree(llmResponse);

            Intent intent = Intent.valueOf(root.get("intent").asText());
            Scene scene = Scene.valueOf(root.get("scene").asText());
            boolean needMemorySearch = root.get("needMemorySearch").asBoolean();
            boolean needWebSearch = root.get("needWebSearch").asBoolean();
            String reasoning = root.has("reasoning") ? root.get("reasoning").asText() : "";

            List<String> queries = new ArrayList<>();
            JsonNode queriesNode = root.get("searchQueries");
            if (queriesNode != null && queriesNode.isArray()) {
                for (JsonNode q : queriesNode) {
                    queries.add(q.asText());
                }
            }

            return ClassificationResult.builder()
                    .intent(intent)
                    .scene(scene)
                    .needMemorySearch(needMemorySearch)
                    .needWebSearch(needWebSearch)
                    .searchQueries(queries)
                    .reasoning(reasoning)
                    .build();
        } catch (Exception e) {
            // 降级处理：如果解析失败，返回一个默认的兜底结果
            log.error("Failed to parse LLM classification response, using fallback. Response: {}", llmResponse, e);
            return ClassificationResult.builder()
                    .intent(Intent.QUESTION_ANSWERING)
                    .scene(Scene.DAILY)
                    .needMemorySearch(true)
                    .needWebSearch(false)
                    .searchQueries(List.of(userInput))
                    .reasoning("解析失败，降级为默认问答模式")
                    .build();
        }
    }
}