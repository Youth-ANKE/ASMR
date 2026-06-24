package com.asmr.service.impl;

import com.asmr.common.BusinessException;
import com.asmr.common.ResultCode;
import com.asmr.dto.VideoUploadDTO;
import com.asmr.entity.Video;
import com.asmr.mapper.VideoMapper;
import com.asmr.service.VideoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 视频服务实现类
 *
 * @author asmr-team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {

    private final VideoMapper videoMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /** Redis 视频详情缓存 Key 前缀 */
    private static final String REDIS_VIDEO_KEY = "asmr:video:detail:";

    /** Redis 视频播放量 Key 前缀 */
    private static final String REDIS_PLAY_COUNT_KEY = "asmr:video:play:";

    /** 缓存过期时间: 1 小时 */
    private static final long CACHE_TTL_HOURS = 1L;

    @Override
    public Video getVideoDetail(Long id) {
        // 先从 Redis 缓存中获取
        String cacheKey = REDIS_VIDEO_KEY + id;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Video) {
            log.debug("从缓存获取视频详情: videoId={}", id);
            return (Video) cached;
        }

        // 缓存未命中, 查询数据库
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new BusinessException(ResultCode.VIDEO_NOT_FOUND);
        }

        // 检查视频状态
        if (video.getStatus() != null && video.getStatus() == 0) {
            throw new BusinessException(ResultCode.VIDEO_AUDIT_PENDING);
        }

        // 缓存视频详情
        redisTemplate.opsForValue().set(cacheKey, video, CACHE_TTL_HOURS, TimeUnit.HOURS);

        // 使用 Redis incr 增加播放量
        incrementPlayCount(id);

        return video;
    }

    @Override
    public List<Video> getRecommendVideos(int page, int size) {
        // 调用 Mapper 自定义查询获取推荐视频
        List<Video> videos = videoMapper.selectRecommendVideos(null, null);
        // 简单分页处理
        int start = (page - 1) * size;
        int end = Math.min(start + size, videos.size());
        if (start >= videos.size()) {
            return List.of();
        }
        return videos.subList(start, end);
    }

    @Override
    public List<Video> getVideosByCategory(String category, int page, int size) {
        // 使用 MyBatis Plus 分页查询
        Page<Video> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<Video>()
                .eq(Video::getCategory, category)
                .eq(Video::getStatus, 1)
                .orderByDesc(Video::getCreatedAt);
        return videoMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    public Video uploadVideo(VideoUploadDTO videoUploadDTO, Long userId) {
        // 创建视频实体
        Video video = new Video();
        video.setUserId(userId);
        video.setTitle(videoUploadDTO.getTitle());
        video.setDescription(videoUploadDTO.getDescription());
        video.setCategory(videoUploadDTO.getCategory());
        video.setTags(videoUploadDTO.getTags());
        video.setCoverUrl(videoUploadDTO.getCoverUrl());
        video.setVideoUrl(videoUploadDTO.getVideoUrl());
        // 初始化统计数据
        video.setPlayCount(0L);
        video.setLikeCount(0L);
        video.setCoinCount(0L);
        video.setDanmuCount(0L);
        video.setCommentCount(0L);
        // 状态设为待审核
        video.setStatus(0);
        video.setCreatedAt(LocalDateTime.now());
        video.setUpdatedAt(LocalDateTime.now());

        // 插入数据库
        videoMapper.insert(video);
        log.info("视频上传成功, 等待审核: videoId={}, userId={}", video.getId(), userId);

        return video;
    }

    /**
     * 使用 Redis incr 增加视频播放量
     *
     * @param videoId 视频ID
     */
    private void incrementPlayCount(Long videoId) {
        try {
            String key = REDIS_PLAY_COUNT_KEY + videoId;
            redisTemplate.opsForValue().increment(key);
        } catch (Exception e) {
            log.warn("增加播放量失败, 忽略: videoId={}, error={}", videoId, e.getMessage());
        }
    }
}
