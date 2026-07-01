package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.dto.RiderIncomeQueryDTO;
import com.restaurant.model.dto.RiderLoginDTO;
import com.restaurant.model.vo.IncomeStatisticsVO;
import com.restaurant.model.vo.LoginResponseVO;
import com.restaurant.model.vo.RiderOrderVO;
import com.restaurant.model.vo.RiderVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 骑手服务接口
 * 处理骑手注册、审核、列表查询、配送订单管理、收入统计等业务
 */
public interface RiderService {

    /**
     * 骑手注册
     * @param dto 注册信息
     */
    void register(com.restaurant.model.dto.RiderRegistrationDTO dto);

    /**
     * 获取骑手列表（管理后台用，分页）
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<RiderVO> listRiders(int currentPage, int pageSize);

    /**
     * 审核骑手
     * @param riderId 骑手ID
     * @param approved 是否通过
     * @param reason 审核意见
     */
    void approveRider(Long riderId, boolean approved, String reason);

    // ==================== 新增：骑手配送业务方法 ====================

    /**
     * 骑手登录
     * @param dto 登录信息（手机号+密码）
     * @return JWT令牌和用户信息
     */
    LoginResponseVO riderLogin(RiderLoginDTO dto);

    /**
     * 获取待配送订单列表（商家已确认待取餐的订单）
     * @param riderId 骑手ID
     * @return 待配送订单列表
     */
    List<RiderOrderVO> listPendingOrders(Long riderId);

    /**
     * 获取进行中的配送订单列表
     * @param riderId 骑手ID
     * @return 进行中订单列表
     */
    List<RiderOrderVO> listOngoingOrders(Long riderId);

    /**
     * 骑手接单
     * @param riderId 骑手ID
     * @param orderNo 订单编号
     */
    void acceptOrder(Long riderId, String orderNo);

    /**
     * 骑手到达商家（取餐确认）
     * @param riderId 骑手ID
     * @param orderNo 订单编号
     */
    void arriveAtMerchant(Long riderId, String orderNo);

    /**
     * 骑手完成配送（送达确认）
     * @param riderId 骑手ID
     * @param orderNo 订单编号
     */
    void completeDelivery(Long riderId, String orderNo);

    /**
     * 更新骑手位置
     * @param riderId 骑手ID
     * @param latitude 纬度
     * @param longitude 经度
     */
    void updateLocation(Long riderId, BigDecimal latitude, BigDecimal longitude);

    /**
     * 切换骑手在线状态
     * @param riderId 骑手ID
     * @param online 是否上线
     */
    void toggleOnlineStatus(Long riderId, boolean online);

    /**
     * 获取骑手收入统计
     * @param riderId 骑手ID
     * @param dto 查询条件
     * @return 收入统计数据
     */
    IncomeStatisticsVO getIncomeStatistics(Long riderId, RiderIncomeQueryDTO dto);
}
