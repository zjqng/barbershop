package com.barbershop.common.result;

import lombok.Data;

/**
 * 统一响应结果
 */
@Data
public class Result<T> {

    private int code;       // 状态码 200成功 400业务错误 401未授权 500服务器错误
    private String msg;     // 消息
    private T data;         // 数据

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMsg("success");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }

    public static <T> Result<T> error(int code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }

    public static <T> Result<T> error(String msg) {
        return error(500, msg);
    }

    public static <T> Result<T> error() {
        return error(500, "服务器内部错误");
    }
}
