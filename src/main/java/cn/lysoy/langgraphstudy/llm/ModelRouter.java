package cn.lysoy.langgraphstudy.llm;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class ModelRouter {

    private final ChatModelFactory modelFactory;

    public ModelRouter(ChatModelFactory modelFactory) {
        this.modelFactory = modelFactory;
    }

    public ChatModel routeByScene(Scene scene, Intent intent) {
        if (scene == Scene.COMPLEX || intent == Intent.RESEARCH) {
            return modelFactory.getModel("default");
        }
        return modelFactory.getModel("fast");
    }

    public ChatModel getByName(String modelName) {
        return modelFactory.getModel(modelName);
    }
}
