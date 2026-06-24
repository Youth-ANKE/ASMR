package com.asmr.controller;

import com.asmr.common.Result;
import com.asmr.dto.VideoUploadDTO;
import com.asmr.entity.Video;
import com.asmr.service.VideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 视频控制器
 *
 * @author asmr-team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/videos")
@RequiredArgsConstructor
@Api(tags = "视频管理")
public class VideoController {

    private final VideoService videoService;

    /**
     * 获取视频详情
     *
     * @param id 视频ID
     * @return 视频详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取视频详情")
    public Result<Video> getVideoDetail(
            @ApiParam("视频ID") @PathVariable Long id) {
        Video video = videoService.getVideoDetail(id);
        return Result.ok(video);
    }

    /**
     * 获取推荐视频列表
     *
     * @param page 页码(默认1)
     * @param size 每页数量(默认10)
     * @return 视频列表
     */
    @GetMapping("/recommend")
    @ApiOperation("获取推荐视频")
    public Result<List<Video>> getRecommendVideos(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") int size) {
        List<Video> videos = videoService.getRecommendVideos(page, size);
        return Result.ok(videos);
    }

    /**
     * 根据分类获取视频列表
     *
     * @param category 视频分类
     * @param page     页码(默认1)
     * @param size     每页数量(默认10)
     * @return 视频列表
     */
    @GetMapping("/category/{category}")
    @ApiOperation("按分类获取视频")
    public Result<List<Video>> getVideosByCategory(
            @ApiParam("视频分类") @PathVariable String category,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") int size) {
        List<Video> videos = videoService.getVideosByCategory(category, page, size);
        return Result.ok(videos);
    }

    /**
     * 上传视频
     *
     * @param videoUploadDTO 视频上传信息
     * @param request        HTTP请求
     * @return 上传结果
     */
    @PostMapping("/upload")
    @ApiOperation("上传视频")
    public Result<Video> uploadVideo(
            @RequestBody VideoUploadDTO videoUploadDTO,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Video video = videoService.uploadVideo(videoUploadDTO, userId);
        return Result.ok(video);
    }
}
