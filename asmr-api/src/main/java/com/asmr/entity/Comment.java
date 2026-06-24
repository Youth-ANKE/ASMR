package com.asmr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论实体
 *
 * @author asmr-team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_comment")
public class Comment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 视频ID */
    private Long videoId;

    /** 评论者ID */
    private Long userId;

    /** 父评论ID(0=一级评论) */
    private Long parentId;

    /** 根评论ID(用于楼中楼) */
    private Long rootId;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likeCount;
}
