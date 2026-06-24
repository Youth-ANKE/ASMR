package com.asmr.mapper;

import com.asmr.entity.Comment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论 Mapper 接口
 *
 * @author asmr-team
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
