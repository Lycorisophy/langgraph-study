package cn.lysoy.langgraphstudy.act.intent;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class IntentSceneService {

    private final IntentSceneClassifier classifier;
    private final ObjectMapper objectMapper;

    public IntentSceneService(IntentSceneClassifier classifier) {
        this.classifier = classifier;
        this.objectMapper = new ObjectMapper();
    }

    public ClassificationResult classify(String userInput) {
        String llmResponse = classifier.classify(userInput);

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
