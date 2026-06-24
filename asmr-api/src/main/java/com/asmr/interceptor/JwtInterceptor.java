package com.asmr.interceptor;

import com.asmr.common.JwtUtils;
import com.asmr.common.Result;
import com.asmr.common.ResultCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 拦截器
 * 从请求头中提取 Token, 验证 JWT, 将 userId 存入 request attribute
 *
 * @author asmr-team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;

    /** Token 请求头名称 */
    @Value("${jwt.header}")
    private String header;

    /** Token 前缀 */
    @Value("${jwt.prefix}")
    private String prefix;

    /** Request Attribute Key: 用户ID */
    public static final String USER_ID_ATTR = "userId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从 Header 中获取 Token
        String authHeader = request.getHeader(header);
        if (authHeader == null || authHeader.isEmpty()) {
            sendUnauthorized(response, ResultCode.UNAUTHORIZED.getMessage());
            return false;
        }

        // 去除 Token 前缀
        String token = authHeader;
        if (authHeader.startsWith(prefix)) {
            token = authHeader.substring(prefix.length());
        }

        // 验证 Token
        if (!jwtUtils.validateToken(token)) {
            sendUnauthorized(response, ResultCode.TOKEN_EXPIRED.getMessage());
            return false;
        }

        // 检查 Token 类型(必须是 access token)
        String tokenType = jwtUtils.getTokenTypeFromToken(token);
        if (!"access".equals(tokenType)) {
            sendUnauthorized(response, "Token类型错误");
            return false;
        }

        // 获取用户ID并存入 request attribute
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            sendUnauthorized(response, "Token解析失败");
            return false;
        }

        request.setAttribute(USER_ID_ATTR, userId);
        log.debug("JWT验证通过: userId={}, uri={}", userId, request.getRequestURI());
        return true;
    }

    /**
     * 返回 401 未授权 JSON 响应
     *
     * @param response HTTP响应
     * @param message  错误消息
     */
    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED.getCode(), message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
