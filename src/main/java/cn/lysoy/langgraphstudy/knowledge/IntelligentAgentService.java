package cn.lysoy.langgraphstudy.knowledge;

@Service
public class IntelligentAgentService {

    private final IntentSceneService intentSceneService;
    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;
    private final ReActExecutionService reActExecutionService;
    private final PlanExecuteAgentBuilder planExecuteBuilder;
    private final ModelRouter modelRouter;

    public String process(String userInput) throws Exception {
        // 1. LLM 分析用户意图、场景，并给出搜索指令
        IntentSceneService.ClassificationResult cr = intentSceneService.classify(userInput);
        log.info("Classification result: {}", cr);

        // 2. 根据 LLM 指令执行搜索（可能是多关键词搜索，这里拼接结果）
        StringBuilder memoryContext = new StringBuilder();
        StringBuilder webContext = new StringBuilder();

        if (cr.isNeedMemorySearch()) {
            for (String query : cr.getSearchQueries()) {
                String result = ragSearchService.search(query);
                memoryContext.append("【知识库搜索结果】").append(result).append("\n\n");
            }
        }

        if (cr.isNeedWebSearch()) {
            for (String query : cr.getSearchQueries()) {
                String result = webSearchService.search(query);
                webContext.append("【联网搜索结果】").append(result).append("\n\n");
            }
        }

        // 3. 将搜索结果与用户原始问题一起构建状态
        AgentState state = AgentState.builder()
                .userInput(userInput)
                .intent(cr.getIntent())
                .scene(cr.getScene())
                .ragContext(memoryContext.toString())
                .searchResult(webContext.toString())
                .build();

        // 4. 根据 LLM 判定的场景/意图选择合适的执行模式 (这里可以继续用简单的 Router，或也交给 LLM)
        ExecutionMode execMode = decideExecutionMode(cr.getIntent(), cr.getScene());

        return switch (execMode) {
            case REACT -> reActExecutionService.execute(state);
            case PLAN_EXECUTE -> executePlanExecute(state);
        };
    }

    private ExecutionMode decideExecutionMode(Intent intent, Scene scene) {
        // 简单的决策逻辑，你也可以把这一步也交给 LLM 来判断
        if (intent == Intent.RESEARCH || scene == Scene.COMPLEX) {
            return ExecutionMode.PLAN_EXECUTE;
        }
        return ExecutionMode.REACT;
    }

    // ... executePlanExecute 方法不变
}