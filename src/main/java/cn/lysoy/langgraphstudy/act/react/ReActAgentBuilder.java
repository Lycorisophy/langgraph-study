package cn.lysoy.langgraphstudy.act.react;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import cn.lysoy.langgraphstudy.llm.ModelRouter;
import dev.langchain4j.model.chat.ChatModel;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.agentexecutor.AgentExecutor;
import org.bsc.langgraph4j.state.AgentState;
import org.springframework.stereotype.Component;

@Component
public class ReActAgentBuilder {

    private final ModelRouter modelRouter;
    private final AgentTools agentTools;

    public ReActAgentBuilder(ModelRouter modelRouter, AgentTools agentTools) {
        this.modelRouter = modelRouter;
        this.agentTools = agentTools;
    }

    public CompiledGraph<AgentState> buildReActAgent(Scene scene, Intent intent)
            throws GraphStateException {
        ChatModel model = modelRouter.routeByScene(scene, intent);
        return AgentExecutor.builder()
                .chatModel(model)
                .toolsFromObject(agentTools)
                .build()
                .compile(CompileConfig.builder().recursionLimit(50).build());
    }
}
