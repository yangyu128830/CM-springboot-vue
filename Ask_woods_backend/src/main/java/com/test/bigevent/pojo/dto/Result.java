package com.test.bigevent.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;    //状态码 0-成功 1-失败
    private String message;    //提示信息
    private T data;    //数据

    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data);
    }

    public static <E> Result<E> success(String message, E data) {
        return new Result<>(0, message, data);
    }

    public static <E> Result<E> success() {
        return new Result<>(0, "操作成功", null);
    }

    public static <E> Result<E> error(String message) {
        return new Result<>(1, message, null);
    }

    public static <E> Result<E> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
