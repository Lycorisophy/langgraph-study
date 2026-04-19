package cn.lysoy.langgraphstudy.knowledge;

@Component
public class SearchRouter {

    public SearchMode decideSearchMode(Intent intent, Scene scene) {
        // 技术问题优先使用 RAG（内部知识库）
        if (scene == Scene.TECHNICAL && intent == Intent.QUESTION_ANSWERING) {
            return SearchMode.RAG;
        }

        // 研究类问题需要联网搜索最新信息
        if (intent == Intent.RESEARCH) {
            return SearchMode.WEB;
        }

        // 复杂问题同时使用两种搜索
        if (scene == Scene.COMPLEX) {
            return SearchMode.BOTH;
        }

        // 默认使用 RAG
        return SearchMode.RAG;
    }
}