package com.asmr.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户视图对象
 * 不包含密码等敏感信息
 *
 * @author asmr-team
 */
@Data
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 个性签名 */
    private String signature;

    /** 角色: 0=用户, 1=UP主, 2=管理员 */
    private Integer role;

    /** 硬币余额 */
    private Integer coinCount;
}
