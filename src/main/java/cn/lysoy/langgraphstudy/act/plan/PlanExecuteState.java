package cn.lysoy.langgraphstudy.act.plan;

public class PlanExecuteState extends AgentStateBase {

    public static final String K_PLAN = "plan";
    public static final String K_SUBTASKS = "subtasks";
    public static final String K_INDEX = "index";
    public static final String K_OUTPUTS = "outputs";
    public static final String K_LAST_BLOCK = "last_block";
    public static final String K_RESULT = "result";

    public static final StateSchema SCHEMA = StateSchema.builder()
            .channel(K_PLAN, Channel.LastValue.of(String.class))
            .channel(K_SUBTASKS, Channel.LastValue.of(List.class))
            .channel(K_INDEX, Channel.LastValue.of(Integer.class))
            .channel(K_OUTPUTS, Channel.LastValue.of(List.class))
            .channel(K_LAST_BLOCK, Channel.LastValue.of(String.class))
            .channel(K_RESULT, Channel.LastValue.of(String.class))
            .build();
}