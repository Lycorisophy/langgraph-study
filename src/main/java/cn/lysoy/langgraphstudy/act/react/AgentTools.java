package cn.lysoy.langgraphstudy.act.react;

public class AgentTools {

    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;

    @Tool("在内部知识库中检索相关信息")
    public String searchKnowledgeBase(String query) {
        return ragSearchService.search(query);
    }

    @Tool("联网搜索最新信息")
    public String searchWeb(String query) {
        try {
            return webSearchService.search(query);
        } catch (Exception e) {
            return "联网搜索失败: " + e.getMessage();
        }
    }

    @Tool("分析数据并生成摘要")
    public String analyzeData(String data) {
        // 数据分析逻辑
        return "数据分析结果: ...";
    }

    @Tool("总结搜索结果")
    public String summarizeResults(String results) {
        // 总结逻辑
        return "总结: ...";
    }
}