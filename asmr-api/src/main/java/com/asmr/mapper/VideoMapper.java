package com.asmr.mapper;

import com.asmr.entity.Video;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 视频 Mapper 接口
 *
 * @author asmr-team
 */
@Mapper
public interface VideoMapper extends BaseMapper<Video> {

    /**
     * 查询推荐视频
     * 按分类和热度(播放量+点赞数+投币数)排序
     *
     * @param userId   用户ID(用于个性化推荐, 可为null)
     * @param category 视频分类(可为null, 表示不限制分类)
     * @return 推荐视频列表
     */
    List<Video> selectRecommendVideos(@Param("userId") Long userId, @Param("category") String category);
}
