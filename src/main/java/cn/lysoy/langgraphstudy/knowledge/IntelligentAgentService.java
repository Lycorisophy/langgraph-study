package cn.lysoy.langgraphstudy.knowledge;

import cn.lysoy.langgraphstudy.act.intent.ClassificationResult;
import cn.lysoy.langgraphstudy.act.intent.IntentSceneService;
import cn.lysoy.langgraphstudy.act.plan.PlanExecuteAgentBuilder;
import cn.lysoy.langgraphstudy.act.plan.PlanExecuteState;
import cn.lysoy.langgraphstudy.act.react.ReActExecutionService;
import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import cn.lysoy.langgraphstudy.common.model.AgentState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.RunnableConfig;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class IntelligentAgentService {

    private final IntentSceneService intentSceneService;
    private final RAGSearchService ragSearchService;
    private final WebSearchService webSearchService;
    private final ReActExecutionService reActExecutionService;
    private final PlanExecuteAgentBuilder planExecuteBuilder;

    public String process(String userInput) throws Exception {
        ClassificationResult cr = intentSceneService.classify(userInput);
        log.info("Classification result: {}", cr);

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

        AgentState.ExecutionMode execMode = decideExecutionMode(cr.getIntent(), cr.getScene());

        AgentState state = AgentState.builder()
                .userInput(userInput)
                .intent(cr.getIntent())
                .scene(cr.getScene())
                .ragContext(memoryContext.toString())
                .searchResult(webContext.toString())
                .executionMode(execMode)
                .build();

        return switch (execMode) {
            case REACT -> reActExecutionService.execute(state);
            case PLAN_EXECUTE -> executePlanExecute(state);
        };
    }

    private AgentState.ExecutionMode decideExecutionMode(Intent intent, Scene scene) {
        if (intent == Intent.RESEARCH || scene == Scene.COMPLEX) {
            return AgentState.ExecutionMode.PLAN_EXECUTE;
        }
        return AgentState.ExecutionMode.REACT;
    }

    private String executePlanExecute(AgentState state) throws GraphStateException {
        var agent = planExecuteBuilder.buildPlanExecuteAgent();

        // LangGraph4j 1.5.x：invoke 首参为 Map，无 GraphInput 包装类
        var result = agent.invoke(
                Map.of(
                        PlanExecuteState.K_USER_INPUT, state.userInput(),
                        PlanExecuteState.K_SEARCH_RESULT, state.searchResult() != null ? state.searchResult() : "",
                        PlanExecuteState.K_RAG_CONTEXT, state.ragContext() != null ? state.ragContext() : ""
                ),
                RunnableConfig.builder().build()
        );

        return result.map(s -> ((PlanExecuteState) s).result())
                .orElse("无法生成回答");
    }
}
