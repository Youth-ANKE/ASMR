package com.asmr.mapper;

import com.asmr.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 *
 * @author asmr-team
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
