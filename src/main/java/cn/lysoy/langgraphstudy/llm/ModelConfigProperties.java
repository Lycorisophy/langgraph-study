package cn.lysoy.langgraphstudy.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "ai.models")
@RefreshScope  // 支持配置刷新
@Data
public class ModelConfigProperties {

    private Map<String, ModelConfig> instances = new HashMap<>();

    @Data
    public static class ModelConfig {
        private String provider;      // openai / azure / ollama / local
        private String apiKey;
        private String baseUrl;
        private String modelName;
        private Double temperature = 0.0;
        private Integer maxTokens;
        private Map<String, Object> extra = new HashMap<>();
    }
}