package com.asmr.service;

import com.asmr.dto.DanmuDTO;
import com.asmr.entity.Danmu;

import java.util.List;

/**
 * 弹幕服务接口
 *
 * @author asmr-team
 */
public interface DanmuService {

    /**
     * 获取视频弹幕列表
     *
     * @param videoId 视频ID
     * @return 弹幕列表
     */
    List<Danmu> getDanmuList(Long videoId);

    /**
     * 发送弹幕
     *
     * @param danmuDTO 弹幕信息
     * @param userId   用户ID
     * @return 保存后的弹幕信息
     */
    Danmu sendDanmu(DanmuDTO danmuDTO, Long userId);
}
