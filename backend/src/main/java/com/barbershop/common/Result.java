package com.barbershop.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果类
 * 用于API接口返回标准格式的数据
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应码：0表示成功，非0表示失败
     */
    private int code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 构造方法
     */
    public Result() {
    }

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应
     * @param data 响应数据
     * @return Result对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }
    
    /**
     * 成功响应（带自定义消息）
     * @param message 响应消息
     * @param data 响应数据
     * @return Result对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 成功响应（无数据）
     * @return Result对象
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 失败响应
     * @param code 错误码
     * @param message 错误信息
     * @return Result对象
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 失败响应（默认错误码）
     * @param message 错误信息
     * @return Result对象
     */
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    /**
     * 参数错误响应
     * @param message 错误信息
     * @return Result对象
     */
    public static <T> Result<T> badRequest(String message) {
        return error(400, message);
    }

    /**
     * 未授权响应
     * @return Result对象
     */
    public static <T> Result<T> unauthorized() {
        return error(401, "未授权访问");
    }

    /**
     * 禁止访问响应
     * @return Result对象
     */
    public static <T> Result<T> forbidden() {
        return error(403, "禁止访问");
    }

    /**
     * 资源不存在响应
     * @return Result对象
     */
    public static <T> Result<T> notFound() {
        return error(404, "资源不存在");
    }
}