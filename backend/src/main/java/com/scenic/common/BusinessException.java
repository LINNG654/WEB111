package com.scenic.common;

/**
 * 业务异常（携带 HTTP 状态码与提示信息）
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
