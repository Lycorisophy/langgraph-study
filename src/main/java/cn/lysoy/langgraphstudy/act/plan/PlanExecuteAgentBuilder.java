package cn.lysoy.langgraphstudy.act.plan;

@Component
public class PlanExecuteAgentBuilder {

    private final ChatLanguageModel chatModel;
    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;

    public CompiledGraph<PlanExecuteState> buildPlanExecuteAgent()
            throws GraphStateException {

        // 规划节点：调用 LLM 将任务分解为子任务列表
        NodeAction<PlanExecuteState> planNode = state -> {
            String userInput = state.userInput();
            String context = state.ragContext() != null ?
                    state.ragContext() : state.searchResult();

            String prompt = String.format("""
                    基于以下信息和用户请求，制定一个分步执行计划。
                    请以 JSON 数组格式返回子任务列表，每个子任务应具体、可执行。

                    用户请求: %s
                    上下文信息: %s

                    返回格式: ["步骤1", "步骤2", ...]
                    """, userInput, context);

            String response = chatModel.generate(prompt);
            List<String> subtasks = parseSubtasks(response);

            return Map.of(
                    PlanExecuteState.K_SUBTASKS, subtasks,
                    PlanExecuteState.K_INDEX, 0,
                    PlanExecuteState.K_PLAN, response
            );
        };

        // 执行节点：执行单个子任务
        NodeAction<PlanExecuteState> execNode = state -> {
            List<String> subtasks = state.subtasks();
            int idx = state.idx();

            if (idx >= subtasks.size()) {
                return Map.of();
            }

            String task = subtasks.get(idx);

            // 根据任务内容选择合适的工具执行
            String result = executeSubtask(task);

            List<String> outputs = new ArrayList<>(state.outputs());
            outputs.add(result);

            return Map.of(
                    PlanExecuteState.K_INDEX, idx + 1,
                    PlanExecuteState.K_OUTPUTS, outputs,
                    PlanExecuteState.K_LAST_BLOCK, result
            );
        };

        // 汇总节点：聚合所有子任务结果，生成最终回答
        NodeAction<PlanExecuteState> finalizeNode = state -> {
            String plan = state.plan();
            List<String> outputs = state.outputs();

            String summaryPrompt = String.format("""
                    基于以下执行计划和各步骤的结果，生成最终回答。

                    执行计划: %s

                    各步骤结果:
                    %s

                    请给出完整、清晰的回答。
                    """, plan, String.join("\n\n", outputs));

            String finalAnswer = chatModel.generate(summaryPrompt);

            return Map.of(PlanExecuteState.K_RESULT, finalAnswer);
        };

        // 条件边：判断是否还有子任务待执行
        EdgeAction afterExec = state ->
                state.idx() < state.subtasks().size() ? "again" : "done";

        // 构建图
        StateGraph<PlanExecuteState> graph = new StateGraph<>(
                PlanExecuteState.SCHEMA, PlanExecuteState::new)
                .addNode("plan", node_async(planNode))
                .addNode("exec_step", node_async(execNode))
                .addNode("finalize", node_async(finalizeNode))
                .addEdge(START, "plan")
                .addEdge("plan", "exec_step")
                .addConditionalEdges("exec_step", edge_async(afterExec),
                        Map.of("again", "exec_step", "done", "finalize"))
                .addEdge("finalize", END);

        return graph.compile(CompileConfig.builder()
                .recursionLimit(64)
                .build());
    }

    private String executeSubtask(String task) {
        // 根据任务内容智能选择执行方式
        if (task.contains("搜索") || task.contains("查找")) {
            try {
                return webSearchService.search(task);
            } catch (Exception e) {
                return ragSearchService.search(task);
            }
        }
        // 默认使用 LLM 处理
        return chatModel.generate("请执行以下任务: " + task);
    }

    private List<String> parseSubtasks(String response) {
        // 解析 LLM 返回的 JSON 数组
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            // 降级：按行分割
            return Arrays.stream(response.split("\n"))
                    .filter(s -> s.matches(".*\\d+\\..*"))
                    .collect(Collectors.toList());
        }
    }
}