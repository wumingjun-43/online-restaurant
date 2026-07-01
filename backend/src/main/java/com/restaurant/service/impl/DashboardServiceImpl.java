package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.mapper.MenuItemMapper;
import com.restaurant.mapper.OrderMapper;
import com.restaurant.mapper.UserMapper;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.entity.MenuItem;
import com.restaurant.model.vo.DashboardVO;
import com.restaurant.model.vo.MenuItemVO;
import com.restaurant.model.vo.MerchantVO;
import com.restaurant.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 首页推荐数据服务实现类
 * 聚合查询首页所需的各种推荐数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final MenuItemMapper menuItemMapper;
    private final OrderMapper orderMapper;

    /**
     * 获取首页推荐数据
     */
    @Override
    public DashboardVO getDashboardData() {
        DashboardVO vo = new DashboardVO();

        // 轮播图（从系统配置中获取，此处简化返回空列表）
        vo.setBanners(Collections.emptyList());

        // 热门商家（按销量排序，取前10个）
        List<Merchant> merchants = merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getApprovalStatus, 1)
                        .orderByDesc(Merchant::getTotalSales)
                        .last("LIMIT 10"));
        vo.setPopularMerchants(merchants.stream().map(m -> {
            MerchantVO merchantVO = new MerchantVO();
            merchantVO.setId(m.getId());
            merchantVO.setName(m.getName());
            merchantVO.setLogo(m.getLogo());
            merchantVO.setDescription(m.getDescription());
            merchantVO.setAverageRating(m.getAverageRating() != null ? m.getAverageRating().doubleValue() : 0.0);
            merchantVO.setTotalSales(m.getTotalSales() != null ? m.getTotalSales().longValue() : 0L);
            merchantVO.setDeliveryFee(m.getDeliveryFee() != null ? m.getDeliveryFee().doubleValue() : 0.0);
            merchantVO.setMinOrderAmount(m.getMinOrderAmount() != null ? m.getMinOrderAmount().doubleValue() : 0.0);
            merchantVO.setDeliveryRadius(m.getDeliveryRadius() != null ? m.getDeliveryRadius().doubleValue() : 0.0);
            merchantVO.setBusinessStatus(m.getBusinessStatus());
            merchantVO.setBusinessHoursStart(m.getBusinessHoursStart());
            merchantVO.setBusinessHoursEnd(m.getBusinessHoursEnd());
            merchantVO.setAddress(m.getAddress());
            return merchantVO;
        }).collect(Collectors.toList()));

        // 热门菜品（按销量排序，取前10个）
        List<MenuItem> items = menuItemMapper.selectList(
                new LambdaQueryWrapper<MenuItem>()
                        .eq(MenuItem::getStatus, 1)
                        .orderByDesc(MenuItem::getSales)
                        .last("LIMIT 10"));
        vo.setHotDishes(items.stream().map(item -> {
            MenuItemVO itemVO = new MenuItemVO();
            itemVO.setId(item.getId());
            itemVO.setName(item.getName());
            itemVO.setImage(item.getImage());
            itemVO.setPrice(item.getPrice() != null ? item.getPrice().doubleValue() : null);
            itemVO.setOriginalPrice(item.getOriginalPrice() != null ? item.getOriginalPrice().doubleValue() : null);
            itemVO.setSales(item.getSales() != null ? item.getSales().longValue() : 0L);
            itemVO.setTags(item.getTags());
            return itemVO;
        }).collect(Collectors.toList()));

        return vo;
    }
}
