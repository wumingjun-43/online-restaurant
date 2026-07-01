package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 骑手表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rider")
public class Rider extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 关联用户ID（骑手也是平台用户）
     */
    private Long userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 状态：0-禁用 1-正常
     */
    private Integer status;

    /**
     * 审核状态：0-待审核 1-已通过 2-已拒绝
     */
    private Integer approvalStatus;

    /**
     * 当前配送中的订单ID（0表示空闲）
     */
    private Long currentOrderId;

    /**
     * 当前位置纬度
     */
    private BigDecimal latitude;

    /**
     * 当前位置经度
     */
    private BigDecimal longitude;

    /**
     * 累计完成订单数
     */
    private Integer totalDelivered;

    /**
     * 骑手评分
     */
    private BigDecimal rating;
}