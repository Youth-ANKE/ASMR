package com.asmr.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体
 *
 * @author asmr-team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 用户名 */
    private String username;

    /**
     * BCrypt加密密码
     * 使用 @JsonIgnore 忽略序列化, 避免密码泄露到前端
     * 使用 @TableField(exist = false) 标记的字段不会被 MyBatis Plus 持久化
     */
    @JsonIgnore
    private String password;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 昵称 */
    private String nickname;

    /** 个性签名 */
    private String signature;

    /** 角色: 0=用户, 1=UP主, 2=管理员 */
    private Integer role;

    /** 状态: 0=禁用, 1=正常 */
    private Integer status;

    /** 硬币余额 */
    private Integer coinCount;

    /**
     * 非数据库字段, 用于前端回显密码占位(不持久化)
     */
    @TableField(exist = false)
    private String safePassword;
}
