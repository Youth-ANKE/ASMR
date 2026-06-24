package com.asmr.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 视频上传 DTO
 *
 * @author asmr-team
 */
@Data
public class VideoUploadDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 标题 */
    private String title;

    /** 简介 */
    private String description;

    /** 分区 */
    private String category;

    /** 标签(JSON数组) */
    private String tags;

    /** 封面URL */
    private String coverUrl;

    /** 视频地址 */
    private String videoUrl;
}
