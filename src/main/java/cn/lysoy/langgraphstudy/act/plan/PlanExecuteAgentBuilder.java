package cn.lysoy.langgraphstudy.act.plan;

import cn.lysoy.langgraphstudy.knowledge.RAGSearchService;
import cn.lysoy.langgraphstudy.knowledge.WebSearchService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.EdgeAction;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Component
public class PlanExecuteAgentBuilder {

    private final ChatModel chatModel;
    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;

    @Autowired
    public PlanExecuteAgentBuilder(ChatModel chatModel,
                                   RAGSearchService ragSearchService,
                                   WebSearchService webSearchService) {
        this.chatModel = chatModel;
        this.ragSearchService = ragSearchService;
        this.webSearchService = webSearchService;
    }

    public CompiledGraph<PlanExecuteState> buildPlanExecuteAgent()
            throws GraphStateException {

        NodeAction<PlanExecuteState> planNode = state -> {
            String userInput = state.userInput();
            String context = state.ragContext() != null && !state.ragContext().isEmpty()
                    ? state.ragContext()
                    : (state.searchResult() != null ? state.searchResult() : "");

            String prompt = String.format("""
                    基于以下信息和用户请求，制定一个分步执行计划。
                    请以 JSON 数组格式返回子任务列表，每个子任务应具体、可执行。

                    用户请求: %s
                    上下文信息: %s

                    返回格式: ["步骤1", "步骤2", ...]
                    """, userInput, context);

            String response = chatText(prompt);
            List<String> subtasks = parseSubtasks(response);

            return Map.of(
                    PlanExecuteState.K_SUBTASKS, subtasks,
                    PlanExecuteState.K_INDEX, 0,
                    PlanExecuteState.K_PLAN, response
            );
        };

        NodeAction<PlanExecuteState> execNode = state -> {
            List<String> subtasks = state.subtasks();
            int idx = state.idx();

            if (idx >= subtasks.size()) {
                return Map.of();
            }

            String task = subtasks.get(idx);

            String result = executeSubtask(task);

            List<String> outputs = new ArrayList<>(state.outputs());
            outputs.add(result);

            return Map.of(
                    PlanExecuteState.K_INDEX, idx + 1,
                    PlanExecuteState.K_OUTPUTS, outputs,
                    PlanExecuteState.K_LAST_BLOCK, result
            );
        };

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

            String finalAnswer = chatText(summaryPrompt);

            return Map.of(PlanExecuteState.K_RESULT, finalAnswer);
        };

        EdgeAction<PlanExecuteState> afterExec = state ->
                state.idx() < state.subtasks().size() ? "again" : "done";

        StateGraph<PlanExecuteState> graph = new StateGraph<>(PlanExecuteState.SCHEMA, PlanExecuteState::new)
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

    private String chatText(String prompt) {
        return chatModel.chat(prompt).aiMessage().text();
    }

    private String executeSubtask(String task) {
        if (task.contains("搜索") || task.contains("查找")) {
            try {
                return webSearchService.search(task);
            } catch (Exception e) {
                return ragSearchService.search(task);
            }
        }
        return chatText("请执行以下任务: " + task);
    }

    private List<String> parseSubtasks(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response, new TypeReference<>() {});
        } catch (Exception e) {
            return Arrays.stream(response.split("\n"))
                    .filter(line -> line.matches(".*\\d+\\..*"))
                    .collect(Collectors.toList());
        }
    }
}
