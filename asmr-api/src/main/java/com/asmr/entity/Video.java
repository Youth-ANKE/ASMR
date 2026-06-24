package com.asmr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 视频实体
 *
 * @author asmr-team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_video")
public class Video extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** UP主ID */
    private Long userId;

    /** 标题 */
    private String title;

    /** 简介 */
    private String description;

    /** 封面URL */
    private String coverUrl;

    /** 视频m3u8地址 */
    private String videoUrl;

    /** 原始视频地址 */
    private String originalUrl;

    /** 时长(秒) */
    private Integer duration;

    /** 分区: nature/trigger/roleplay/meditation/whisper/tap */
    private String category;

    /** 标签(JSON数组) */
    private String tags;

    /** 播放量 */
    private Long playCount;

    /** 点赞数 */
    private Long likeCount;

    /** 投币数 */
    private Long coinCount;

    /** 弹幕数 */
    private Long danmuCount;

    /** 评论数 */
    private Long commentCount;

    /** 状态: 0=待审核, 1=已通过, 2=已驳回, 3=已下架 */
    private Integer status;
}
