package com.restaurant.common.exception;

import com.restaurant.common.enums.ResultCode;
import lombok.Getter;

/**
 * 自定义业务异常类
 * 当业务逻辑出现错误时抛出，携带错误码和错误信息
 * 由全局异常处理器统一捕获并转换为标准响应格式
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 错误码 */
    private final int code;

    /**
     * 使用预定义的错误码枚举构造异常
     * @param resultCode 错误码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    /**
     * 使用自定义错误码和信息构造异常
     * @param code 错误码
     * @param message 错误信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 使用预定义的错误码枚举和自定义消息构造异常
     * @param resultCode 错误码枚举
     * @param message 自定义错误信息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }
}