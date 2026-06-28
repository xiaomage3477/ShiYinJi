package com.voiceassistant.controller;

import com.voiceassistant.dto.ModelConfigDTO;
import com.voiceassistant.entity.ModelConfig;
import com.voiceassistant.entity.User;
import com.voiceassistant.service.ModelConfigService;
import com.voiceassistant.service.UserService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/model-config")
public class ModelConfigController {

    @Autowired
    private ModelConfigService modelConfigService;
    @Autowired
    private UserService userService;

    private Long getUserId(Authentication auth) {
        return userService.getUserByUsername(auth.getName()).getId();
    }

    @PostMapping
    public Result<ModelConfig> create(Authentication auth, @Valid @RequestBody ModelConfigDTO dto) {
        return modelConfigService.create(getUserId(auth), dto);
    }

    @PutMapping("/{id}")
    public Result<ModelConfig> update(Authentication auth, @PathVariable Long id, @Valid @RequestBody ModelConfigDTO dto) {
        return modelConfigService.update(getUserId(auth), id, dto);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(Authentication auth, @PathVariable Long id) {
        return modelConfigService.delete(getUserId(auth), id);
    }

    @GetMapping("/list")
    public Result<List<ModelConfig>> list(Authentication auth,
            @RequestParam(required = false) String modelType) {
        return modelConfigService.list(getUserId(auth), modelType);
    }

    @GetMapping("/default")
    public Result<ModelConfig> getDefault(Authentication auth,
            @RequestParam String modelType) {
        return modelConfigService.getDefault(getUserId(auth), modelType);
    }
}
