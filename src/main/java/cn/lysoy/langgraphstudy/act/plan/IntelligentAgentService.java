package cn.lysoy.langgraphstudy.act.plan;

@Service
public class IntelligentAgentService {

    private final IntentSceneService intentSceneService;
    private final SearchRouter searchRouter;
    private final ExecutionModeRouter executionModeRouter;
    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;
    private final ReActExecutionService reActExecutionService;
    private final PlanExecuteAgentBuilder planExecuteBuilder;

    public String process(String userInput) throws Exception {
        // 1. 意图与场景识别
        var classification = intentSceneService.classify(userInput);
        Intent intent = classification.intent();
        Scene scene = classification.scene();

        // 2. 决定搜索模式
        SearchMode searchMode = searchRouter.decideSearchMode(intent, scene);

        // 3. 执行搜索
        String searchResult = null;
        String ragContext = null;

        switch (searchMode) {
            case RAG -> ragContext = ragSearchService.search(userInput);
            case WEB -> searchResult = webSearchService.search(userInput);
            case BOTH -> {
                ragContext = ragSearchService.search(userInput);
                searchResult = webSearchService.search(userInput);
            }
        }

        // 4. 决定执行模式
        ExecutionMode execMode = executionModeRouter.decideExecutionMode(
                intent, scene, searchResult);

        // 5. 构建状态并执行
        AgentState state = AgentState.builder()
                .userInput(userInput)
                .intent(intent)
                .scene(scene)
                .searchMode(searchMode)
                .executionMode(execMode)
                .searchResult(searchResult)
                .ragContext(ragContext)
                .build();

        return switch (execMode) {
            case REACT -> reActExecutionService.execute(state);
            case PLAN_EXECUTE -> executePlanExecute(state);
        };
    }

    private String executePlanExecute(AgentState state) throws GraphStateException {
        CompiledGraph<PlanExecuteState> agent = planExecuteBuilder.buildPlanExecuteAgent();

        var result = agent.invoke(
                GraphInput.args(Map.of(
                        PlanExecuteState.K_USER_INPUT, state.userInput(),
                        PlanExecuteState.K_SEARCH_RESULT, state.searchResult(),
                        PlanExecuteState.K_RAG_CONTEXT, state.ragContext()
                )),
                RunnableConfig.builder().build()
        );

        return result.map(s -> ((PlanExecuteState) s).result())
                .orElse("无法生成回答");
    }
}