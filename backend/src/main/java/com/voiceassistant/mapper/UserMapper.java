package com.voiceassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.voiceassistant.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
