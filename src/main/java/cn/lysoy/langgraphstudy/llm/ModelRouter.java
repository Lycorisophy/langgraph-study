package cn.lysoy.langgraphstudy.llm;

@Component
public class ModelRouter {

    private final ChatModelFactory modelFactory;

    /**
     * 根据任务复杂度选择合适模型
     */
    public ChatLanguageModel routeByScene(Scene scene, Intent intent) {
        // 复杂任务用强模型，简单任务用快速模型
        if (scene == Scene.COMPLEX || intent == Intent.RESEARCH) {
            return modelFactory.getModel("default");
        }
        return modelFactory.getModel("fast");
    }

    /**
     * 按指定模型名获取
     */
    public ChatLanguageModel getByName(String modelName) {
        return modelFactory.getModel(modelName);
    }
}