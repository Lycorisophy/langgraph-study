package cn.lysoy.langgraphstudy.common.model;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * ReAct / 编排层使用的图状态：键与 {@link #SCHEMA} 一致。
 */
public class AgentState extends AgentStateBase {

    public static final String K_USER_INPUT = "user_input";
    public static final String K_INTENT = "intent";
    public static final String K_SCENE = "scene";
    public static final String K_SEARCH_MODE = "search_mode";
    public static final String K_EXECUTION_MODE = "execution_mode";
    public static final String K_SEARCH_RESULT = "search_result";
    public static final String K_RAG_CONTEXT = "rag_context";
    public static final String K_EXECUTION_RESULT = "execution_result";
    public static final String K_FINAL_ANSWER = "final_answer";

    public enum SearchMode { RAG, WEB, BOTH }

    public enum ExecutionMode { REACT, PLAN_EXECUTE }

    public static final Map<String, Channel<?>> SCHEMA;

    static {
        Map<String, Channel<?>> m = new HashMap<>();
        m.put(K_USER_INPUT, Channels.base(() -> ""));
        m.put(K_INTENT, Channels.base(() -> ""));
        m.put(K_SCENE, Channels.base(() -> ""));
        m.put(K_SEARCH_MODE, Channels.base(() -> SearchMode.RAG));
        m.put(K_EXECUTION_MODE, Channels.base(() -> ExecutionMode.REACT));
        m.put(K_SEARCH_RESULT, Channels.base(() -> ""));
        m.put(K_RAG_CONTEXT, Channels.base(() -> ""));
        m.put(K_EXECUTION_RESULT, Channels.base(() -> ""));
        m.put(K_FINAL_ANSWER, Channels.base(() -> ""));
        SCHEMA = Collections.unmodifiableMap(m);
    }

    public AgentState() {
        super();
    }

    public AgentState(Map<String, Object> initData) {
        super(initData);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String userInput() {
        return value(K_USER_INPUT).map(Object::toString).orElse("");
    }

    public Intent intent() {
        return value(K_INTENT).map(o -> Intent.valueOf(o.toString())).orElse(Intent.QUESTION_ANSWERING);
    }

    public Scene scene() {
        return value(K_SCENE).map(o -> Scene.valueOf(o.toString())).orElse(Scene.DAILY);
    }

    public String searchResult() {
        return value(K_SEARCH_RESULT).map(Object::toString).orElse(null);
    }

    public String ragContext() {
        return value(K_RAG_CONTEXT).map(Object::toString).orElse(null);
    }

    public String finalAnswer() {
        return value(K_FINAL_ANSWER).map(Object::toString).orElse("");
    }

    public static final class Builder {
        private final Map<String, Object> m = new HashMap<>();

        public Builder userInput(String v) {
            m.put(K_USER_INPUT, v);
            return this;
        }

        public Builder intent(Intent intent) {
            m.put(K_INTENT, intent.name());
            return this;
        }

        public Builder scene(Scene scene) {
            m.put(K_SCENE, scene.name());
            return this;
        }

        public Builder searchMode(SearchMode mode) {
            m.put(K_SEARCH_MODE, mode);
            return this;
        }

        public Builder executionMode(ExecutionMode mode) {
            m.put(K_EXECUTION_MODE, mode);
            return this;
        }

        public Builder searchResult(String v) {
            m.put(K_SEARCH_RESULT, v);
            return this;
        }

        public Builder ragContext(String v) {
            m.put(K_RAG_CONTEXT, v);
            return this;
        }

        public AgentState build() {
            return new AgentState(m);
        }
    }
}
