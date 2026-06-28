package com.voiceassistant.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class ModelConfigDTO {
    private Long id;
    @NotBlank(message = "模型名称不能为空")
    private String modelName;
    @NotBlank(message = "模型类型不能为空")
    private String modelType;
    @NotBlank(message = "提供商不能为空")
    private String provider;
    private String apiUrl;
    private String apiKey;
    private String modelId;
    private String extraConfig;
    private Integer isDefault;
    private Integer status;
}
