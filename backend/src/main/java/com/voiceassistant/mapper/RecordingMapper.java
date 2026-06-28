package com.voiceassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.voiceassistant.entity.Recording;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecordingMapper extends BaseMapper<Recording> {
}
