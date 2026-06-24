package com.asmr.controller;

import com.asmr.common.Result;
import com.asmr.dto.LoginDTO;
import com.asmr.dto.RegisterDTO;
import com.asmr.dto.UserVO;
import com.asmr.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户注册、登录、Token刷新、登出
 *
 * @author asmr-team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Api(tags = "认证管理")
public class AuthController {

    private final UserService userService;
    private final RedisTemplate<String, Object> redisTemplate;

    /** Redis Refresh Token 缓存 Key 前缀 */
    private static final String REDIS_REFRESH_TOKEN_KEY = "asmr:user:refresh:";

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<UserVO> register(@Validated @RequestBody RegisterDTO registerDTO) {
        UserVO userVO = userService.register(registerDTO);
        return Result.ok(userVO);
    }

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果(包含Token)
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO loginDTO) {
        Map<String, Object> result = userService.login(loginDTO);
        return Result.ok(result);
    }

    /**
     * 刷新 Token
     *
     * @param request HTTP请求
     * @return 新的 Access Token
     */
    @PostMapping("/refresh")
    @ApiOperation("刷新Token")
    public Result<Map<String, Object>> refresh(HttpServletRequest request) {
        String refreshToken = request.getHeader("Refresh-Token");
        if (refreshToken == null || refreshToken.isEmpty()) {
            refreshToken = request.getParameter("refreshToken");
        }
        Map<String, Object> result = userService.refreshToken(refreshToken);
        return Result.ok(result);
    }

    /**
     * 用户登出
     *
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    @ApiOperation("用户登出")
    public Result<Void> logout(HttpServletRequest request) {
        // 获取用户ID(由拦截器设置)
        Long userId = (Long) request.getAttribute("userId");
        if (userId != null) {
            // 清除 Redis 中的 Refresh Token
            redisTemplate.delete(REDIS_REFRESH_TOKEN_KEY + userId);
            log.info("用户登出成功: userId={}", userId);
        }
        return Result.ok();
    }
}
