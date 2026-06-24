package com.asmr.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 * 定义系统中所有可能的响应码和对应消息
 *
 * @author asmr-team
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /** 成功 */
    SUCCESS(0, "成功"),

    /** 参数错误 */
    PARAM_ERROR(400, "参数错误"),

    /** 未授权(未登录或Token无效) */
    UNAUTHORIZED(401, "未授权"),

    /** 禁止访问 */
    FORBIDDEN(403, "禁止访问"),

    /** 资源不存在 */
    NOT_FOUND(404, "资源不存在"),

    /** 服务器内部错误 */
    SERVER_ERROR(500, "服务器内部错误"),

    /** 用户已存在 */
    USER_EXISTS(1001, "用户已存在"),

    /** 用户不存在 */
    USER_NOT_FOUND(1002, "用户不存在"),

    /** 密码错误 */
    PASSWORD_ERROR(1003, "密码错误"),

    /** Token 已过期 */
    TOKEN_EXPIRED(1004, "Token已过期"),

    /** 视频不存在 */
    VIDEO_NOT_FOUND(2001, "视频不存在"),

    /** 视频审核中 */
    VIDEO_AUDIT_PENDING(2002, "视频审核中");

    /** 响应码 */
    private final int code;

    /** 响应消息 */
    private final String message;
}
