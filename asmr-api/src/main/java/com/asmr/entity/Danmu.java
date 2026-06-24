package com.asmr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 弹幕实体
 *
 * @author asmr-team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_danmu")
public class Danmu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 视频ID */
    private Long videoId;

    /** 发送者ID */
    private Long userId;

    /** 弹幕内容 */
    private String content;

    /** 视频内时间(秒) */
    private BigDecimal timeOffset;

    /** 模式: 0=滚动, 1=顶部, 2=底部 */
    private Integer mode;

    /** 颜色 */
    private String color;

    /** 字号 */
    private Integer fontSize;
}
