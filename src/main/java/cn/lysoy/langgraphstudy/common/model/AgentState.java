package cn.lysoy.langgraphstudy.common.model;

public class AgentState extends AgentStateBase {

    // 状态常量
    public static final String K_USER_INPUT = "user_input";
    public static final String K_INTENT = "intent";
    public static final String K_SCENE = "scene";
    public static final String K_SEARCH_MODE = "search_mode";
    public static final String K_EXECUTION_MODE = "execution_mode";
    public static final String K_SEARCH_RESULT = "search_result";
    public static final String K_RAG_CONTEXT = "rag_context";
    public static final String K_EXECUTION_RESULT = "execution_result";
    public static final String K_FINAL_ANSWER = "final_answer";

    // 定义状态 Schema
    public static final StateSchema SCHEMA = StateSchema.builder()
            .channel(K_USER_INPUT, Channel.LastValue.of(String.class))
            .channel(K_INTENT, Channel.LastValue.of(String.class))
            .channel(K_SCENE, Channel.LastValue.of(String.class))
            .channel(K_SEARCH_MODE, Channel.LastValue.of(SearchMode.class))
            .channel(K_EXECUTION_MODE, Channel.LastValue.of(ExecutionMode.class))
            .channel(K_SEARCH_RESULT, Channel.LastValue.of(String.class))
            .channel(K_RAG_CONTEXT, Channel.LastValue.of(String.class))
            .channel(K_EXECUTION_RESULT, Channel.LastValue.of(String.class))
            .channel(K_FINAL_ANSWER, Channel.LastValue.of(String.class))
            .build();

    // 枚举定义
    public enum SearchMode { RAG, WEB, BOTH }
    public enum ExecutionMode { REACT, PLAN_EXECUTE }

    // Getter / Setter 方法...
}