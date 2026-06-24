package com.asmr.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.asmr.common.BusinessException;
import com.asmr.common.JwtUtils;
import com.asmr.common.ResultCode;
import com.asmr.dto.LoginDTO;
import com.asmr.dto.RegisterDTO;
import com.asmr.dto.UserVO;
import com.asmr.entity.User;
import com.asmr.mapper.UserMapper;
import com.asmr.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 *
 * @author asmr-team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;

    /** Redis 用户信息缓存 Key 前缀 */
    private static final String REDIS_USER_KEY = "asmr:user:info:";

    /** Redis Refresh Token 缓存 Key 前缀 */
    private static final String REDIS_REFRESH_TOKEN_KEY = "asmr:user:refresh:";

    /** 缓存过期时间: 30 分钟 */
    private static final long CACHE_TTL_MINUTES = 30L;

    @Override
    public UserVO register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        Long usernameCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, registerDTO.getUsername()));
        if (usernameCount > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS, "用户名已存在");
        }

        // 检查邮箱是否已存在
        Long emailCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEmail, registerDTO.getEmail()));
        if (emailCount > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS, "邮箱已被注册");
        }

        // 创建用户实体
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        // BCrypt 加密密码
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setNickname(registerDTO.getUsername());
        user.setRole(0);
        user.setStatus(1);
        user.setCoinCount(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        // 插入数据库
        userMapper.insert(user);
        log.info("用户注册成功: username={}", registerDTO.getUsername());

        // 转换为 VO 并返回
        return convertToVO(user);
    }

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 根据用户名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, loginDTO.getUsername()));
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 检查用户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        // BCrypt 验证密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 生成 Access Token 和 Refresh Token
        String accessToken = jwtUtils.generateAccessToken(user.getId());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());

        // 将 Refresh Token 缓存到 Redis (7天过期)
        redisTemplate.opsForValue().set(
                REDIS_REFRESH_TOKEN_KEY + user.getId(),
                refreshToken,
                7,
                TimeUnit.DAYS);

        // 缓存用户信息到 Redis
        cacheUser(user);

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("user", convertToVO(user));

        log.info("用户登录成功: username={}", loginDTO.getUsername());
        return result;
    }

    @Override
    public UserVO getUserById(Long userId) {
        // 先从 Redis 缓存中获取
        String cacheKey = REDIS_USER_KEY + userId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof UserVO) {
            log.debug("从缓存获取用户信息: userId={}", userId);
            return (UserVO) cached;
        }

        // 缓存未命中, 查询数据库
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 转换为 VO 并缓存
        UserVO vo = convertToVO(user);
        cacheUser(user);
        return vo;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        // 验证 Refresh Token 是否有效
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_EXPIRED, "Refresh Token无效或已过期");
        }

        // 检查 Token 类型
        String tokenType = jwtUtils.getTokenTypeFromToken(refreshToken);
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token类型错误");
        }

        // 获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(refreshToken);
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token解析失败");
        }

        // 校验 Redis 中缓存的 Refresh Token 是否一致
        Object cachedToken = redisTemplate.opsForValue().get(REDIS_REFRESH_TOKEN_KEY + userId);
        if (cachedToken == null || !refreshToken.equals(cachedToken.toString())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Refresh Token已失效");
        }

        // 生成新的 Access Token
        String newAccessToken = jwtUtils.generateAccessToken(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", newAccessToken);

        log.info("Token刷新成功: userId={}", userId);
        return result;
    }

    /**
     * 将 User 实体转换为 UserVO
     *
     * @param user 用户实体
     * @return 用户视图对象
     */
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setSignature(user.getSignature());
        vo.setRole(user.getRole());
        vo.setCoinCount(user.getCoinCount());
        return vo;
    }

    /**
     * 缓存用户信息到 Redis
     *
     * @param user 用户实体
     */
    private void cacheUser(User user) {
        UserVO vo = convertToVO(user);
        redisTemplate.opsForValue().set(
                REDIS_USER_KEY + user.getId(),
                vo,
                CACHE_TTL_MINUTES,
                TimeUnit.MINUTES);
    }
}
