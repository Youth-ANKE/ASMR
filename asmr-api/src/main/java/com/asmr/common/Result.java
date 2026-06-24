package com.asmr.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果类
 * 用于封装所有 API 接口的返回数据
 *
 * @param <T> 数据类型
 * @author asmr-team
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 响应码 */
    private int code;

    /** 响应消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /**
     * 默认构造方法
     */
    public Result() {
    }

    /**
     * 全参数构造方法
     *
     * @param code    响应码
     * @param message 响应消息
     * @param data    响应数据
     */
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应(无数据)
     *
     * @param <T> 数据类型
     * @return Result
     */
    public static <T> Result<T> ok() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 成功响应(带数据)
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return Result
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 失败响应(指定错误码和消息)
     *
     * @param code    错误码
     * @param message 错误消息
     * @param <T>     数据类型
     * @return Result
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 失败响应(根据 ResultCode)
     *
     * @param resultCode 结果码枚举
     * @param <T>        数据类型
     * @return Result
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 失败响应(仅消息, 默认服务器错误)
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return Result
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(ResultCode.SERVER_ERROR.getCode(), message, null);
    }

    /**
     * 链式设置 code
     *
     * @param code 响应码
     * @return this
     */
    public Result<T> setCode(int code) {
        this.code = code;
        return this;
    }

    /**
     * 链式设置 message
     *
     * @param message 响应消息
     * @return this
     */
    public Result<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    /**
     * 链式设置 data
     *
     * @param data 响应数据
     * @return this
     */
    public Result<T> setData(T data) {
        this.data = data;
        return this;
    }
}
