package com.voiceassistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voiceassistant.dto.ModelConfigDTO;
import com.voiceassistant.entity.ModelConfig;
import com.voiceassistant.mapper.ModelConfigMapper;
import com.voiceassistant.service.ModelConfigService;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ModelConfigServiceImpl implements ModelConfigService {

    @Autowired
    private ModelConfigMapper modelConfigMapper;

    @Override
    public Result<ModelConfig> create(Long userId, ModelConfigDTO dto) {
        ModelConfig config = new ModelConfig();
        config.setUserId(userId);
        config.setModelName(dto.getModelName());
        config.setModelType(dto.getModelType());
        config.setProvider(dto.getProvider());
        config.setApiUrl(dto.getApiUrl());
        config.setApiKey(dto.getApiKey());
        config.setModelId(dto.getModelId());
        config.setExtraConfig(dto.getExtraConfig());
        config.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        config.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        modelConfigMapper.insert(config);
        return Result.success(config);
    }

    @Override
    public Result<ModelConfig> update(Long userId, Long id, ModelConfigDTO dto) {
        ModelConfig config = modelConfigMapper.selectOne(
            new LambdaQueryWrapper<ModelConfig>().eq(ModelConfig::getId, id).eq(ModelConfig::getUserId, userId));
        if (config == null) return Result.error("配置不存在");
        config.setModelName(dto.getModelName());
        config.setModelType(dto.getModelType());
        config.setProvider(dto.getProvider());
        if (dto.getApiUrl() != null) config.setApiUrl(dto.getApiUrl());
        if (dto.getApiKey() != null) config.setApiKey(dto.getApiKey());
        if (dto.getModelId() != null) config.setModelId(dto.getModelId());
        if (dto.getExtraConfig() != null) config.setExtraConfig(dto.getExtraConfig());
        if (dto.getIsDefault() != null) config.setIsDefault(dto.getIsDefault());
        if (dto.getStatus() != null) config.setStatus(dto.getStatus());
        modelConfigMapper.updateById(config);
        return Result.success(config);
    }

    @Override
    public Result<Void> delete(Long userId, Long id) {
        ModelConfig config = modelConfigMapper.selectOne(
            new LambdaQueryWrapper<ModelConfig>().eq(ModelConfig::getId, id).eq(ModelConfig::getUserId, userId));
        if (config == null) return Result.error("配置不存在");
        modelConfigMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<ModelConfig>> list(Long userId, String modelType) {
        LambdaQueryWrapper<ModelConfig> wrapper = new LambdaQueryWrapper<ModelConfig>()
            .eq(ModelConfig::getUserId, userId);
        if (modelType != null && !modelType.isEmpty()) {
            wrapper.eq(ModelConfig::getModelType, modelType);
        }
        wrapper.orderByDesc(ModelConfig::getIsDefault);
        return Result.success(modelConfigMapper.selectList(wrapper));
    }

    @Override
    public Result<ModelConfig> getDefault(Long userId, String modelType) {
        ModelConfig config = modelConfigMapper.selectOne(
            new LambdaQueryWrapper<ModelConfig>()
                .eq(ModelConfig::getUserId, userId)
                .eq(ModelConfig::getModelType, modelType)
                .eq(ModelConfig::getIsDefault, 1)
                .eq(ModelConfig::getStatus, 1));
        return config != null ? Result.success(config) : Result.error("未配置默认模型");
    }
}
