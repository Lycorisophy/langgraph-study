package cn.lysoy.langgraphstudy.act.react;

import cn.lysoy.langgraphstudy.act.react.AgentTools;
import org.springframework.stereotype.Component;

@Component
public class ReActAgentBuilder {

    private final ModelRouter modelRouter;
    private final AgentTools agentTools;

    public CompiledGraph<AgentState> buildReActAgent(Scene scene, Intent intent)
            throws GraphStateException {
        ChatLanguageModel model = modelRouter.routeByScene(scene, intent);
        return AgentExecutor.builder()
                .chatModel(model)
                .toolsFromObject(agentTools)
                .build()
                .compile(CompileConfig.builder().recursionLimit(50).build());
    }
}