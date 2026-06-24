package com.asmr.controller;

import com.asmr.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查控制器
 *
 * @author asmr-team
 */
@RestController
@Api(tags = "健康检查")
public class HealthController {

    /**
     * 健康检查接口
     *
     * @return 健康状态
     */
    @GetMapping("/api/health")
    @ApiOperation("健康检查")
    public Result<String> health() {
        return Result.ok("ASMR Platform is running");
    }
}
