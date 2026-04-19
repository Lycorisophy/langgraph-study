package cn.lysoy.langgraphstudy.act.react;

@Service
public class ReActExecutionService {

    private final ReActAgentBuilder agentBuilder;

    public String execute(AgentState state) throws GraphStateException {
        CompiledGraph<AgentState> agent = agentBuilder.buildReActAgent();

        // 构建输入
        String userInput = state.userInput();
        String context = buildContext(state);

        Map<String, Object> inputs = Map.of(
                AgentState.K_USER_INPUT, userInput,
                AgentState.K_SEARCH_RESULT, state.searchResult(),
                AgentState.K_RAG_CONTEXT, state.ragContext()
        );

        // 执行并获取结果
        var result = agent.invoke(
                GraphInput.args(inputs),
                RunnableConfig.builder().build()
        );

        return result.map(s -> ((AgentState) s).finalAnswer())
                .orElse("无法生成回答");
    }

    private String buildContext(AgentState state) {
        StringBuilder ctx = new StringBuilder();
        if (state.searchResult() != null) {
            ctx.append("【搜索结果】\n").append(state.searchResult()).append("\n\n");
        }
        if (state.ragContext() != null) {
            ctx.append("【知识库内容】\n").append(state.ragContext());
        }
        return ctx.toString();
    }
}