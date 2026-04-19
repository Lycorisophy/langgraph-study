package cn.lysoy.langgraphstudy.act.controller;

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