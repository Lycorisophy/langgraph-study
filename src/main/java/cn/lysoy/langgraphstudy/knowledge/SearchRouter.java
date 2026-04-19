package cn.lysoy.langgraphstudy.knowledge;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import cn.lysoy.langgraphstudy.common.model.AgentState.SearchMode;
import org.springframework.stereotype.Component;

@Component
public class SearchRouter {

    public SearchMode decideSearchMode(Intent intent, Scene scene) {
        if (scene == Scene.TECHNICAL && intent == Intent.QUESTION_ANSWERING) {
            return SearchMode.RAG;
        }

        if (intent == Intent.RESEARCH) {
            return SearchMode.WEB;
        }

        if (scene == Scene.COMPLEX) {
            return SearchMode.BOTH;
        }

        return SearchMode.RAG;
    }
}
