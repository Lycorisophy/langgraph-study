package cn.lysoy.langgraphstudy.act.controller;

import cn.lysoy.langgraphstudy.llm.ChatModelFactory;
import cn.lysoy.langgraphstudy.llm.ModelConfigProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/model")
public class ModelAdminController {

    @Autowired
    private ChatModelFactory modelFactory;
    @Autowired
    private ModelConfigProperties properties;

    @PostMapping("/refresh/{name}")
    public ResponseEntity<String> refreshModel(@PathVariable String name) {
        if (!properties.getInstances().containsKey(name)) {
            return ResponseEntity.badRequest().body("Model not found: " + name);
        }
        modelFactory.refreshModel(name);
        return ResponseEntity.ok("Model refreshed: " + name);
    }

    @PostMapping("/refresh-all")
    public ResponseEntity<String> refreshAll() {
        modelFactory.refreshAll();
        return ResponseEntity.ok("All models refreshed");
    }
}
