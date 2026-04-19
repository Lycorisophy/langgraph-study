package cn.lysoy.langgraphstudy.act.react;

import cn.lysoy.langgraphstudy.common.model.AgentState;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.RunnableConfig;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReActExecutionService {

    private final ReActAgentBuilder agentBuilder;

    public ReActExecutionService(ReActAgentBuilder agentBuilder) {
        this.agentBuilder = agentBuilder;
    }

    public String execute(AgentState state) throws GraphStateException {
        var graph = agentBuilder.buildReActAgent(state.scene(), state.intent());

        String prompt = buildPrompt(state);

        var result = graph.invoke(
                Map.of("messages", UserMessage.from(prompt)),
                RunnableConfig.builder().build()
        );

        return result.map(this::extractAnswer).orElse("无法生成回答");
    }

    private String extractAnswer(org.bsc.langgraph4j.state.AgentState s) {
        return s.value("agent_response")
                .map(Object::toString)
                .filter(t -> !t.isBlank())
                .orElseGet(() -> lastAiText(s));
    }

    @SuppressWarnings("unchecked")
    private String lastAiText(org.bsc.langgraph4j.state.AgentState s) {
        return s.value("messages")
                .filter(List.class::isInstance)
                .map(m -> (List<ChatMessage>) m)
                .map(msgs -> {
                    for (int i = msgs.size() - 1; i >= 0; i--) {
                        ChatMessage msg = msgs.get(i);
                        if (msg instanceof AiMessage am) {
                            String t = am.text();
                            if (t != null && !t.isBlank()) {
                                return t;
                            }
                        }
                    }
                    return "";
                })
                .orElse("");
    }

    private String buildPrompt(AgentState state) {
        StringBuilder sb = new StringBuilder();
        if (state.searchResult() != null && !state.searchResult().isEmpty()) {
            sb.append("【搜索结果】\n").append(state.searchResult()).append("\n\n");
        }
        if (state.ragContext() != null && !state.ragContext().isEmpty()) {
            sb.append("【知识库内容】\n").append(state.ragContext()).append("\n\n");
        }
        sb.append("用户问题: ").append(state.userInput());
        return sb.toString();
    }
}
