package com.asmr.service.impl;

import com.asmr.dto.DanmuDTO;
import com.asmr.entity.Danmu;
import com.asmr.entity.Video;
import com.asmr.mapper.DanmuMapper;
import com.asmr.mapper.VideoMapper;
import com.asmr.service.DanmuService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 弹幕服务实现类
 *
 * @author asmr-team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DanmuServiceImpl implements DanmuService {

    private final DanmuMapper danmuMapper;
    private final VideoMapper videoMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /** Redis 弹幕列表缓存 Key 前缀 */
    private static final String REDIS_DANMU_KEY = "asmr:danmu:list:";

    /** Redis 弹幕队列 Key 前缀(用于异步写入) */
    private static final String REDIS_DANMU_QUEUE_KEY = "asmr:danmu:queue";

    /** 缓存过期时间: 10 分钟 */
    private static final long CACHE_TTL_MINUTES = 10L;

    @SuppressWarnings("unchecked")
    @Override
    public List<Danmu> getDanmuList(Long videoId) {
        // 先从 Redis 缓存中获取
        String cacheKey = REDIS_DANMU_KEY + videoId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List) {
            log.debug("从缓存获取弹幕列表: videoId={}", videoId);
            return (List<Danmu>) cached;
        }

        // 缓存未命中, 查询数据库
        List<Danmu> danmuList = danmuMapper.selectList(
                new LambdaQueryWrapper<Danmu>()
                        .eq(Danmu::getVideoId, videoId)
                        .orderByAsc(Danmu::getTimeOffset));

        // 缓存弹幕列表
        redisTemplate.opsForValue().set(cacheKey, danmuList, CACHE_TTL_MINUTES, TimeUnit.MINUTES);

        return danmuList;
    }

    @Override
    public Danmu sendDanmu(DanmuDTO danmuDTO, Long userId) {
        // 创建弹幕实体
        Danmu danmu = new Danmu();
        danmu.setVideoId(danmuDTO.getVideoId());
        danmu.setUserId(userId);
        danmu.setContent(danmuDTO.getContent());
        danmu.setTimeOffset(danmuDTO.getTimeOffset());
        danmu.setMode(danmuDTO.getMode() != null ? danmuDTO.getMode() : 0);
        danmu.setColor(danmuDTO.getColor() != null ? danmuDTO.getColor() : "#FFFFFF");
        danmu.setFontSize(danmuDTO.getFontSize() != null ? danmuDTO.getFontSize() : 25);
        danmu.setCreatedAt(LocalDateTime.now());

        // 保存弹幕到数据库
        danmuMapper.insert(danmu);

        // 写入 Redis 队列(用于异步处理/广播)
        redisTemplate.opsForList().rightPush(REDIS_DANMU_QUEUE_KEY, danmu);

        // 清除该视频的弹幕缓存
        redisTemplate.delete(REDIS_DANMU_KEY + danmuDTO.getVideoId());

        // 更新视频弹幕数
        Video video = videoMapper.selectById(danmuDTO.getVideoId());
        if (video != null) {
            videoMapper.update(null,
                    new LambdaUpdateWrapper<Video>()
                            .eq(Video::getId, danmuDTO.getVideoId())
                            .set(Video::getDanmuCount, video.getDanmuCount() + 1));
        }

        log.info("弹幕发送成功: videoId={}, userId={}", danmuDTO.getVideoId(), userId);
        return danmu;
    }
}
