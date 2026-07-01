package com.restaurant.model.vo;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 管理后台商家列表VO
 */
@Data
public class AdminMerchantVO {
    /** 商家ID */
    private Long id;
    /** 商家名称 */
    private String name;
    /** 联系电话 */
    private String phone;
    /** 店铺地址 */
    private String address;
    /** 审核状态：0-待审核 1-已通过 2-已拒绝 */
    private Integer approvalStatus;
    /** 营业状态：0-打烊 1-营业中 */
    private Integer businessStatus;
    /** 平均评分 */
    private Double averageRating;
    /** 总销量 */
    private Long totalSales;
    /** 注册时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;
}
