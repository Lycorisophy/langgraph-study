package cn.lysoy.langgraphstudy.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "ai.models")
@Data
public class ModelConfigProperties {

    private Map<String, ModelConfig> instances = new HashMap<>();

    @Data
    public static class ModelConfig {
        private String provider;
        private String apiKey;
        private String baseUrl;
        private String modelName;
        private Double temperature = 0.0;
        private Integer maxTokens;
        private Map<String, Object> extra = new HashMap<>();
    }
}
