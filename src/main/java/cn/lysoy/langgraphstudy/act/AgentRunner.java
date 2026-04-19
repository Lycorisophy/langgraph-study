package cn.lysoy.langgraphstudy.act;

import cn.lysoy.langgraphstudy.knowledge.IntelligentAgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class AgentRunner implements CommandLineRunner {

    @Autowired
    private IntelligentAgentService agentService;

    @Override
    public void run(String... args) throws Exception {
        String answer1 = agentService.process("Java 中的 Stream API 如何使用？");
        System.out.println("回答1: " + answer1);

        String answer2 = agentService.process("分析 2026 年 AI Agent 技术发展趋势");
        System.out.println("回答2: " + answer2);
    }
}
