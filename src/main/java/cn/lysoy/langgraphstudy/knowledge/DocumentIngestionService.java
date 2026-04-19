package cn.lysoy.langgraphstudy.knowledge;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.net.URL;

@Service
public class DocumentIngestionService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    public DocumentIngestionService(MilvusEmbeddingStore embeddingStore, EmbeddingModel embeddingModel) {
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
    }

    public void ingestDocument(URL documentUrl) {
        // 1. 加载文档
        DocumentParser parser = new TextDocumentParser();
        InputStream inputStream = documentUrl.openStream();
        Document document = parser.parse(inputStream);
        
        // 2. 将文档分割成较小的文本片段 (chunks)
        DocumentSplitter splitter = DocumentSplitters.recursive(300, 0);
        
        // 3. 创建摄入器 (ingestor)，负责将文本块向量化并存入数据库
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .documentSplitter(splitter)
                .build();
        
        // 4. 执行摄入
        ingestor.ingest(document);
    }
}