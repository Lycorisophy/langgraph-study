package cn.lysoy.langgraphstudy.act.intent;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import cn.lysoy.langgraphstudy.common.model.AgentState.ExecutionMode;
import org.springframework.stereotype.Component;

@Component
public class ExecutionModeRouter {

    public ExecutionMode decideExecutionMode(Intent intent, Scene scene,
                                             String searchResult) {
        if (intent == Intent.RESEARCH) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        if (scene == Scene.COMPLEX) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        if (intent == Intent.DATA_ANALYSIS) {
            return ExecutionMode.REACT;
        }

        if (searchResult != null && searchResult.length() > 5000) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        return ExecutionMode.REACT;
    }
}
