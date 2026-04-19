package cn.lysoy.langgraphstudy.config;

import cn.lysoy.langgraphstudy.act.intent.IntentSceneClassifier;
import cn.lysoy.langgraphstudy.llm.ChatModelFactory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmBeansConfiguration {

    @Bean
    public ChatModel chatModel(ChatModelFactory chatModelFactory) {
        return chatModelFactory.getModel("default");
    }

    @Bean
    public IntentSceneClassifier intentSceneClassifier(ChatModel chatModel) {
        return AiServices.create(IntentSceneClassifier.class, chatModel);
    }
}
