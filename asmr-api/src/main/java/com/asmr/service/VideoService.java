package com.asmr.service;

import com.asmr.dto.VideoUploadDTO;
import com.asmr.entity.Video;

import java.util.List;

/**
 * 视频服务接口
 *
 * @author asmr-team
 */
public interface VideoService {

    /**
     * 获取视频详情
     *
     * @param id 视频ID
     * @return 视频信息
     */
    Video getVideoDetail(Long id);

    /**
     * 获取推荐视频列表
     *
     * @param page 页码
     * @param size 每页数量
     * @return 视频列表
     */
    List<Video> getRecommendVideos(int page, int size);

    /**
     * 根据分类获取视频列表
     *
     * @param category 视频分类
     * @param page     页码
     * @param size     每页数量
     * @return 视频列表
     */
    List<Video> getVideosByCategory(String category, int page, int size);

    /**
     * 上传视频
     *
     * @param videoUploadDTO 视频上传信息
     * @param userId         用户ID
     * @return 视频信息
     */
    Video uploadVideo(VideoUploadDTO videoUploadDTO, Long userId);
}
