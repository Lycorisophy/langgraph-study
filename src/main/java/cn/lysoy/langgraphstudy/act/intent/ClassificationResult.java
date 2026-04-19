package cn.lysoy.langgraphstudy.act.intent;

import cn.lysoy.langgraphstudy.common.enums.Intent;
import cn.lysoy.langgraphstudy.common.enums.Scene;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ClassificationResult {
    private Intent intent;
    private Scene scene;
    private boolean needMemorySearch;
    private boolean needWebSearch;
    private List<String> searchQueries;
    private String reasoning;
}
