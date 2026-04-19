package cn.lysoy.langgraphstudy.act.intent;

@Component
public class ExecutionModeRouter {

    public ExecutionMode decideExecutionMode(Intent intent, Scene scene,
                                              String searchResult) {
        // 深度研究类任务适合 Plan-and-Execute
        if (intent == Intent.RESEARCH) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        // 复杂场景适合 Plan-and-Execute（多步骤拆解）
        if (scene == Scene.COMPLEX) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        // 数据分析类任务适合 ReAct（需要灵活调整）
        if (intent == Intent.DATA_ANALYSIS) {
            return ExecutionMode.REACT;
        }

        // 搜索结果信息量大时，适合用 Plan-and-Execute 拆解处理
        if (searchResult != null && searchResult.length() > 5000) {
            return ExecutionMode.PLAN_EXECUTE;
        }

        // 默认使用 ReAct
        return ExecutionMode.REACT;
    }
}