package cn.lysoy.langgraphstudy.act;

@Component
public class AgentRunner implements CommandLineRunner {

    @Autowired
    private IntelligentAgentService agentService;

    @Override
    public void run(String... args) throws Exception {
        // 示例1：简单问答 → RAG → ReAct
        String answer1 = agentService.process("Java 中的 Stream API 如何使用？");
        System.out.println("回答1: " + answer1);

        // 示例2：深度研究 → Web → Plan-and-Execute
        String answer2 = agentService.process("分析 2026 年 AI Agent 技术发展趋势");
        System.out.println("回答2: " + answer2);
    }
}