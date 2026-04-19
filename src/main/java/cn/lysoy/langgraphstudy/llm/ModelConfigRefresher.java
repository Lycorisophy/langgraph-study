package cn.lysoy.langgraphstudy.llm;

@Component
public class ModelConfigRefresher {

    @Autowired
    private ChatModelFactory modelFactory;

    @EventListener(RefreshScopeRefreshedEvent.class)
    public void onRefresh(RefreshScopeRefreshedEvent event) {
        // 配置刷新后清空所有模型缓存，下次调用时重新创建
        modelFactory.refreshAll();
        log.info("Model config refreshed, all caches cleared");
    }
}