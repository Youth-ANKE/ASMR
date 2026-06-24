package com.asmr.controller;

import com.asmr.common.Result;
import com.asmr.entity.Danmu;
import com.asmr.service.DanmuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 弹幕控制器
 *
 * @author asmr-team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/danmu")
@RequiredArgsConstructor
@Api(tags = "弹幕管理")
public class DanmuController {

    private final DanmuService danmuService;

    /**
     * 获取视频弹幕列表
     *
     * @param videoId 视频ID
     * @return 弹幕列表
     */
    @GetMapping("/{videoId}")
    @ApiOperation("获取视频弹幕")
    public Result<List<Danmu>> getDanmuList(
            @ApiParam("视频ID") @PathVariable Long videoId) {
        List<Danmu> danmuList = danmuService.getDanmuList(videoId);
        return Result.ok(danmuList);
    }
}
