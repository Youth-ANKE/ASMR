package com.asmr.service;

import com.asmr.dto.LoginDTO;
import com.asmr.dto.RegisterDTO;
import com.asmr.dto.UserVO;

import java.util.Map;

/**
 * 用户服务接口
 *
 * @author asmr-team
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 注册成功的用户信息
     */
    UserVO register(RegisterDTO registerDTO);

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 包含 accessToken 和 refreshToken 的 Map
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户视图对象
     */
    UserVO getUserById(Long userId);

    /**
     * 刷新 Token
     *
     * @param refreshToken Refresh Token
     * @return 包含新 accessToken 的 Map
     */
    Map<String, Object> refreshToken(String refreshToken);
}
