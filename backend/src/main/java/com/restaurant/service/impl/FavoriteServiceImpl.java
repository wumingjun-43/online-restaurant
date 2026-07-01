package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.FavoriteMapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.model.entity.Favorite;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.vo.FavoriteVO;
import com.restaurant.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现类
 * 负责处理用户的收藏与取消收藏、收藏列表查询等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final MerchantMapper merchantMapper;

    /**
     * 添加收藏
     * 校验是否已经收藏过，如果已收藏则抛出重复操作异常，否则插入新的收藏记录
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @param menuItemId 菜品ID（0表示收藏商家）
     */
    @Override
    public void addFavorite(Long userId, Long merchantId, Long menuItemId) {
        log.info("用户 {} 尝试收藏商家/菜品，merchantId={}, menuItemId={}", userId, merchantId, menuItemId);

        // 使用 LambdaQueryWrapper 构建精确查询条件，检查是否已存在相同收藏记录
        LambdaQueryWrapper<Favorite> wrapper = Wrappers.lambdaQuery(Favorite.class);
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getMerchantId, merchantId);
        Long count = favoriteMapper.selectCount(wrapper);
        if (count > 0) {
            log.warn("用户 {} 已收藏该商家/菜品，拒绝重复收藏", userId);
            throw new BusinessException(ResultCode.DUPLICATE_OPERATION);
        }

        // 创建收藏实体并插入数据库
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setMerchantId(merchantId);
        favorite.setMenuItemId(menuItemId);
        favoriteMapper.insert(favorite);
        log.info("用户 {} 收藏成功，收藏ID={}", userId, favorite.getId());
    }

    /**
     * 取消收藏
     * 根据用户ID、商家ID和菜品ID查找对应的收藏记录并删除
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @param menuItemId 菜品ID（0表示收藏商家）
     */
    @Override
    public void removeFavorite(Long userId, Long merchantId, Long menuItemId) {
        log.info("用户 {} 尝试取消收藏，merchantId={}, menuItemId={}", userId, merchantId, menuItemId);

        // 使用 LambdaQueryWrapper 构建删除条件
        LambdaQueryWrapper<Favorite> wrapper = Wrappers.lambdaQuery(Favorite.class);
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getMerchantId, merchantId);
        int deleted = favoriteMapper.delete(wrapper);
        if (deleted == 0) {
            log.warn("用户 {} 未找到对应的收藏记录，取消收藏失败", userId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        log.info("用户 {} 取消收藏成功", userId);
    }

    /**
     * 获取用户的收藏列表
     * 查询用户的所有收藏记录，并通过 JOIN 商家表填充商家名称、Logo 和评分等信息
     *
     * @param userId 用户ID
     * @return 收藏列表（包含商家详细信息）
     */
    @Override
    public List<FavoriteVO> listFavorites(Long userId) {
        log.info("查询用户 {} 的收藏列表", userId);

        // 使用 LambdaQueryWrapper 查询该用户的所有收藏记录
        LambdaQueryWrapper<Favorite> wrapper = Wrappers.lambdaQuery(Favorite.class);
        wrapper.eq(Favorite::getUserId, userId)
               .orderByDesc(Favorite::getCreateTime);
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);

        if (favorites.isEmpty()) {
            log.info("用户 {} 暂无收藏记录", userId);
            return List.of();
        }

        // 遍历每条收藏记录，关联查询商家信息并组装 FavoriteVO
        List<FavoriteVO> result = favorites.stream().map(favorite -> {
            FavoriteVO vo = new FavoriteVO();
            vo.setId(favorite.getId());
            vo.setMerchantId(favorite.getMerchantId());

            // 通过商家ID查询商家详情
            LambdaQueryWrapper<Merchant> merchantWrapper = Wrappers.lambdaQuery(Merchant.class);
            merchantWrapper.eq(Merchant::getId, favorite.getMerchantId());
            Merchant merchant = merchantMapper.selectOne(merchantWrapper);

            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
                vo.setMerchantLogo(merchant.getLogo());
                vo.setAverageRating(merchant.getAverageRating() != null ? merchant.getAverageRating().doubleValue() : null);
                vo.setTotalSales(merchant.getTotalSales() != null ? merchant.getTotalSales().longValue() : 0L);
            }

            vo.setFollowTime(favorite.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        log.info("用户 {} 收藏列表查询完成，共 {} 条记录", userId, result.size());
        return result;
    }

    /**
     * 检查用户是否已收藏某商家
     * 根据用户ID和商家ID精确查询收藏记录，存在则返回 true
     *
     * @param userId     用户ID
     * @param merchantId 商家ID
     * @return 是否已收藏
     */
    @Override
    public boolean isFavorite(Long userId, Long merchantId) {
        log.debug("检查用户 {} 是否收藏商家 {}", userId, merchantId);

        // 使用 LambdaQueryWrapper 构建精确查询条件
        LambdaQueryWrapper<Favorite> wrapper = Wrappers.lambdaQuery(Favorite.class);
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getMerchantId, merchantId);
        Long count = favoriteMapper.selectCount(wrapper);
        return count > 0;
    }
}
