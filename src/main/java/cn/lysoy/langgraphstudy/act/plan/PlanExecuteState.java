package cn.lysoy.langgraphstudy.act.plan;

import cn.lysoy.langgraphstudy.common.model.AgentStateBase;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Plan-and-Execute 子图状态，包含用户输入、检索上下文及规划执行字段。
 */
public class PlanExecuteState extends AgentStateBase {

    public static final String K_USER_INPUT = "user_input";
    public static final String K_SEARCH_RESULT = "search_result";
    public static final String K_RAG_CONTEXT = "rag_context";

    public static final String K_PLAN = "plan";
    public static final String K_SUBTASKS = "subtasks";
    public static final String K_INDEX = "index";
    public static final String K_OUTPUTS = "outputs";
    public static final String K_LAST_BLOCK = "last_block";
    public static final String K_RESULT = "result";

    public static final Map<String, Channel<?>> SCHEMA;

    static {
        Map<String, Channel<?>> m = new HashMap<>();
        m.put(K_USER_INPUT, Channels.base(() -> ""));
        m.put(K_SEARCH_RESULT, Channels.base(() -> ""));
        m.put(K_RAG_CONTEXT, Channels.base(() -> ""));
        m.put(K_PLAN, Channels.base(() -> ""));
        m.put(K_SUBTASKS, Channels.base(ArrayList<String>::new));
        m.put(K_INDEX, Channels.base(() -> 0));
        m.put(K_OUTPUTS, Channels.base(ArrayList<String>::new));
        m.put(K_LAST_BLOCK, Channels.base(() -> ""));
        m.put(K_RESULT, Channels.base(() -> ""));
        SCHEMA = Collections.unmodifiableMap(m);
    }

    public PlanExecuteState() {
        super();
    }

    public PlanExecuteState(Map<String, Object> initData) {
        super(initData);
    }

    public String userInput() {
        return value(K_USER_INPUT).map(Object::toString).orElse("");
    }

    public String searchResult() {
        return value(K_SEARCH_RESULT).map(Object::toString).orElse(null);
    }

    public String ragContext() {
        return value(K_RAG_CONTEXT).map(Object::toString).orElse(null);
    }

    @SuppressWarnings("unchecked")
    public List<String> subtasks() {
        return value(K_SUBTASKS).map(o -> (List<String>) o).orElseGet(List::of);
    }

    public int idx() {
        return value(K_INDEX).map(o -> ((Number) o).intValue()).orElse(0);
    }

    @SuppressWarnings("unchecked")
    public List<String> outputs() {
        return value(K_OUTPUTS).map(o -> (List<String>) o).orElseGet(ArrayList::new);
    }

    public String plan() {
        return value(K_PLAN).map(Object::toString).orElse("");
    }

    public String result() {
        return value(K_RESULT).map(Object::toString).orElse("");
    }
}
