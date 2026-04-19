package cn.lysoy.langgraphstudy.act.intent;

// IntentSceneService.java 内部类
@Data
@Builder
public class ClassificationResult {
    private Intent intent;                  // 意图
    private Scene scene;                    // 场景
    private boolean needMemorySearch;       // 是否需要RAG检索
    private boolean needWebSearch;          // 是否需要联网搜索
    private List<String> searchQueries;     // LLM生成的搜索关键词/句子
    private String reasoning;               // 推理过程（可选）
}