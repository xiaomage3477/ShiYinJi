package com.voiceassistant.service;

import com.voiceassistant.dto.ModelConfigDTO;
import com.voiceassistant.entity.ModelConfig;
import com.voiceassistant.util.Result;
import java.util.List;

public interface ModelConfigService {
    Result<ModelConfig> create(Long userId, ModelConfigDTO dto);
    Result<ModelConfig> update(Long userId, Long id, ModelConfigDTO dto);
    Result<Void> delete(Long userId, Long id);
    Result<List<ModelConfig>> list(Long userId, String modelType);
    Result<ModelConfig> getDefault(Long userId, String modelType);
}
