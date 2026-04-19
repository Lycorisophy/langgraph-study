package cn.lysoy.langgraphstudy.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.AzureOpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatModelFactory {

    private final ModelConfigProperties properties;
    private final Map<String, ChatModel> cache = new ConcurrentHashMap<>();

    public ChatModelFactory(ModelConfigProperties properties) {
        this.properties = properties;
    }

    public ChatModel getModel(String name) {
        return cache.computeIfAbsent(name, this::createModel);
    }

    public void refreshModel(String name) {
        cache.remove(name);
    }

    public void refreshAll() {
        cache.clear();
    }

    private ChatModel createModel(String name) {
        ModelConfigProperties.ModelConfig config = properties.getInstances().get(name);
        if (config == null) {
            throw new IllegalArgumentException("Unknown model: " + name);
        }

        return switch (config.getProvider().toLowerCase()) {
            case "openai" -> buildOpenAi(config);
            case "azure" -> buildAzureOpenAi(config);
            case "ollama" -> buildOllama(config);
            default -> throw new UnsupportedOperationException("Unsupported provider: " + config.getProvider());
        };
    }

    private ChatModel buildOpenAi(ModelConfigProperties.ModelConfig cfg) {
        return OpenAiChatModel.builder()
                .apiKey(cfg.getApiKey())
                .baseUrl(cfg.getBaseUrl())
                .modelName(cfg.getModelName())
                .temperature(cfg.getTemperature())
                .maxTokens(cfg.getMaxTokens())
                .build();
    }

    private ChatModel buildAzureOpenAi(ModelConfigProperties.ModelConfig cfg) {
        return AzureOpenAiChatModel.builder()
                .apiKey(cfg.getApiKey())
                .endpoint(cfg.getBaseUrl())
                .deploymentName((String) cfg.getExtra().get("deployment-name"))
                .temperature(cfg.getTemperature())
                .maxTokens(cfg.getMaxTokens())
                .build();
    }

    private ChatModel buildOllama(ModelConfigProperties.ModelConfig cfg) {
        return OllamaChatModel.builder()
                .baseUrl(cfg.getBaseUrl())
                .modelName(cfg.getModelName())
                .temperature(cfg.getTemperature())
                .build();
    }
}
