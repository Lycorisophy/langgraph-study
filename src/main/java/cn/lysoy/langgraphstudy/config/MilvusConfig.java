package cn.lysoy.langgraphstudy.config;

import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MilvusConfig {

    @Value("${langchain4j.milvus.host}")
    private String host;

    @Value("${langchain4j.milvus.port}")
    private int port;

    // 向量维度，请根据你选择的 Embedding 模型调整
    private static final int EMBEDDING_DIMENSION = 1536;

    @Bean
    public MilvusEmbeddingStore milvusEmbeddingStore() {
        return MilvusEmbeddingStore.builder()
                .host(host)
                .port(port)
                .collectionName("my_knowledge_base") // 集合名称
                .dimension(EMBEDDING_DIMENSION)       // 向量维度
                .build();
    }
}