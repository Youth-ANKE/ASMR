package com.asmr.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 弹幕 DTO
 *
 * @author asmr-team
 */
@Data
public class DanmuDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 视频ID */
    private Long videoId;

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
