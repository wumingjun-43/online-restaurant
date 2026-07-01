package com.restaurant.common.enums;

import lombok.Getter;

/**
 * 业务错误码枚举
 * 统一管理系统中所有的错误码和对应提示信息
 * 格式：2位模块码 + 3位序号码
 * 例如：10001 = 通用模块第001号错误
 */
@Getter
public enum ResultCode {

    // ==================== 通用错误码（01 模块）====================
    SUCCESS(200, "操作成功"),
    INVALID_PARAM(10001, "参数校验失败"),
    BUSINESS_ERROR(10002, "业务处理异常"),
    RESOURCE_NOT_FOUND(10003, "资源不存在"),
    DUPLICATE_OPERATION(10004, "重复操作"),

    // ==================== 认证授权错误码（02 模块）====================
    UNAUTHORIZED(20001, "未登录或登录已过期"),
    ACCESS_DENIED(20002, "权限不足"),
    ACCOUNT_DISABLED(20003, "账号已被禁用"),
    ACCOUNT_NOT_FOUND(20004, "账号不存在"),
    PASSWORD_INCORRECT(20005, "密码错误"),
    TOKEN_EXPIRED(20006, "Token 已过期"),
    TOKEN_INVALID(20007, "Token 无效"),

    // ==================== 用户相关错误码（03 模块）====================
    USER_REGISTER_FAILED(30001, "用户注册失败"),
    USER_ALREADY_EXISTS(30002, "用户已存在"),
    USER_PROFILE_UPDATE_FAILED(30003, "用户信息更新失败"),
    ADDRESS_NOT_FOUND(30004, "收货地址不存在"),

    // ==================== 商家相关错误码（04 模块）====================
    MERCHANT_NOT_FOUND(40001, "商家不存在"),
    MERCHANT_NOT_APPROVED(40002, "商家审核未通过"),
    MERCHANT_CLOSED(40003, "商家已打烊"),
    MENU_ITEM_NOT_FOUND(40004, "菜品不存在"),
    MENU_ITEM_SOLD_OUT(40005, "菜品已售罄"),
    MENU_ITEM_UPDATE_FAILED(40006, "菜品更新失败"),
    COMBO_NOT_FOUND(40007, "套餐不存在"),

    // ==================== 订单相关错误码（05 模块）====================
    ORDER_NOT_FOUND(50001, "订单不存在"),
    ORDER_STATUS_ERROR(50002, "订单状态不正确"),
    ORDER_CREATE_FAILED(50003, "订单创建失败"),
    ORDER_CANCEL_FAILED(50004, "订单取消失败"),
    ORDER_TIMEOUT(50005, "订单已超时未支付"),
    CART_EMPTY(50006, "购物车为空"),
    MIN_ORDER_AMOUNT_NOT_MET(50007, "未达到起送金额"),
    ORDER_MODIFY_TIME_EXPIRED(50008, "订单已超出修改时间"),

    // ==================== 支付相关错误码（06 模块）====================
    PAYMENT_FAILED(60001, "支付失败"),
    PAYMENT_QUERY_FAILED(60002, "支付查询失败"),
    PAYMENT_NOTIFY_FAILED(60003, "支付回调处理失败"),
    REFUND_FAILED(60004, "退款失败"),

    // ==================== 配送相关错误码（07 模块）====================
    RIDER_NOT_AVAILABLE(70001, "暂无可用骑手"),
    DELIVERY_ADDRESS_OUT_OF_RANGE(70002, "配送地址超出配送范围"),
    DELIVERY_INFO_UPDATE_FAILED(70003, "配送信息更新失败"),
    RIDER_ORDER_NOT_AVAILABLE(70004, "订单不可接受"),
    RIDER_NOT_ONLINE(70005, "骑手未上线"),
    ORDER_NOT_ASSIGNED_TO_RIDER(70006, "订单未分配给该骑手"),

    // ==================== 系统错误码（99 模块）====================
    SYSTEM_ERROR(99001, "系统繁忙，请稍后重试"),
    FILE_UPLOAD_FAILED(99002, "文件上传失败"),
    THIRD_PARTY_SERVICE_ERROR(99003, "第三方服务调用失败"),
    RATE_LIMIT_EXCEEDED(99004, "请求过于频繁，请稍后重试");

    /** 错误码数值 */
    private final int code;

    /** 错误码描述信息 */
    private final String message;

    /**
     * 构造函数
     * @param code 错误码
     * @param message 错误描述
     */
    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}