package cn.lysoy.langgraphstudy;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class LanggraphStudyApplicationTests {

    @MockBean
    private EmbeddingModel embeddingModel;

    @MockBean
    private MilvusEmbeddingStore milvusEmbeddingStore;

    @MockBean
    private ChatModel chatModel;

    @Test
    void contextLoads() {
    }
}
