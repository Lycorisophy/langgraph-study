package cn.lysoy.langgraphstudy.common.model;

import org.bsc.langgraph4j.state.AgentState;

import java.util.HashMap;
import java.util.Map;

/**
 * 应用内 LangGraph 状态基类，继承 LangGraph4j 的 {@link AgentState}（map 型状态容器）。
 */
public abstract class AgentStateBase extends AgentState {

    protected AgentStateBase(Map<String, Object> initData) {
        super(initData != null ? initData : new HashMap<>());
    }

    protected AgentStateBase() {
        this(new HashMap<>());
    }
}
