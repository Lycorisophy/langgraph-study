-- 测试数据（可按需修改 user_id / session_id）
SET NAMES utf8mb4;

INSERT INTO user_conversation_history (user_id, session_id, role, content, tokens_used) VALUES
(10001, 'demo-thread-001', 'user', '你好，演示一条用户消息', 10),
(10001, 'demo-thread-001', 'assistant', '演示助手回复（不含工具细节）', 20);

INSERT INTO langgraph_checkpoints (checkpoint_id, thread_id, checkpoint_ns, parent_checkpoint_id, state_data, metadata) VALUES
('ckpt-demo-1', 'demo-thread-001', '', NULL,
 JSON_OBJECT(
   'messages', JSON_ARRAY(),
   'intent', 'QUESTION_ANSWERING',
   'system_prompt_version', 'v1.0.0'
 ),
 JSON_OBJECT('source', 'seed'));

INSERT INTO system_prompt_registry (version, template, description, is_active, created_by) VALUES
('v1.0.0',
 '你是一个专业的 AI 助手。\n当前会话版本: {{version}}。\n用户问题: {{user_input}}',
 '演示用系统提示模板',
 1,
 'seed');
