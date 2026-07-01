package com.restaurant.service;

import com.restaurant.model.vo.DashboardVO;

/**
 * 首页推荐数据服务接口
 * 处理首页推荐数据（轮播图、热门商家、热门菜品、分类）的聚合查询
 */
public interface DashboardService {

    /**
     * 获取首页推荐数据
     * @return 首页数据VO
     */
    DashboardVO getDashboardData();
}
