package cn.lysoy.langgraphstudy.act.intent;

import dev.langchain4j.service.UserMessage;

/**
 * LLM 结构化输出：意图 / 场景 / 搜索策略（由 {@link dev.langchain4j.service.AiServices} 创建实现）。
 */
public interface IntentSceneClassifier {

    @UserMessage("""
            你是一个智能分析助手。请分析以下用户输入，并返回一个严格的 JSON 对象（不要包含任何注释或额外文本）。

            用户输入: {{it}}

            你需要判断：
            1. 意图类型 (intent)：从 [QUESTION_ANSWERING, DATA_ANALYSIS, RESEARCH, SIMPLE_QUERY] 中选择一个。
            2. 场景类型 (scene)：从 [TECHNICAL, BUSINESS, DAILY, COMPLEX] 中选择一个。
            3. 是否需要查询内部知识库 (needMemorySearch)：true 或 false。
            4. 是否需要联网搜索 (needWebSearch)：true 或 false。
            5. 搜索条件 (searchQueries)：一个字符串数组，包含 1-3 个具体的搜索短语。如果不需要搜索，则为空数组。
            6. 推理理由 (reasoning)：一句话解释你的判断。

            输出格式示例：
            {
              "intent": "RESEARCH",
              "scene": "COMPLEX",
              "needMemorySearch": true,
              "needWebSearch": true,
              "searchQueries": ["2024年人工智能发展趋势", "AI Agent 技术架构"],
              "reasoning": "用户需要深度研究，涉及最新趋势，因此需要内外网结合搜索。"
            }

            现在请分析并返回 JSON。
            """)
    String classify(String it);
}
