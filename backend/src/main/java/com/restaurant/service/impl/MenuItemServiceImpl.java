package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.MenuItemMapper;
import com.restaurant.mapper.MenuCategoryMapper;
import com.restaurant.model.entity.MenuCategory;
import com.restaurant.model.entity.MenuItem;
import com.restaurant.model.vo.MenuWithCategoriesVO;
import com.restaurant.model.vo.MenuWithCategoriesVO.CategoryWithItems;
import com.restaurant.model.vo.MenuItemVO;
import com.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品服务实现类
 * 负责处理菜品的新增、更新、删除、上下架、分类查询、搜索等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemMapper menuItemMapper;
    private final MenuCategoryMapper menuCategoryMapper;

    /**
     * 新增菜品
     * 根据商家ID和DTO信息创建菜品实体，设置默认值后插入数据库
     *
     * @param merchantId 商家ID
     * @param dto        菜品信息DTO
     */
    @Override
    public void addMenuItem(Long merchantId, com.restaurant.model.dto.MenuItemDTO dto) {
        log.info("商家 {} 尝试新增菜品：{}", merchantId, dto.getName());

        // 创建菜品实体并填充字段
        MenuItem menuItem = new MenuItem();
        menuItem.setMerchantId(merchantId);
        menuItem.setCategoryId(dto.getCategoryId());
        menuItem.setName(dto.getName());
        menuItem.setDescription(dto.getDescription());
        menuItem.setImage(dto.getImage());
        menuItem.setImages(dto.getImages());
        menuItem.setPrice(BigDecimal.valueOf(dto.getPrice()));
        menuItem.setOriginalPrice(dto.getOriginalPrice() != null ? BigDecimal.valueOf(dto.getOriginalPrice()) : null);
        menuItem.setStock(dto.getStock());
        menuItem.setTags(dto.getTags());
        menuItem.setSales(0);
        menuItem.setRating(BigDecimal.ZERO);
        // 新增菜品默认不推荐
        menuItem.setIsRecommended(dto.getIsRecommended() != null && dto.getIsRecommended() ? 1 : 0);
        // 新增菜品默认下架状态
        menuItem.setStatus(0);

        menuItemMapper.insert(menuItem);
        log.info("菜品新增成功，菜品ID={}", menuItem.getId());
    }

    /**
     * 更新菜品
     * 根据菜品ID查询原有记录，校验商家所有权后更新可编辑字段
     *
     * @param menuItemId 菜品ID
     * @param dto        菜品信息DTO
     */
    @Override
    public void updateMenuItem(Long menuItemId, com.restaurant.model.dto.MenuItemDTO dto) {
        log.info("尝试更新菜品 {}，新名称：{}", menuItemId, dto.getName());

        // 使用 LambdaQueryWrapper 查询菜品是否存在
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);
        wrapper.eq(MenuItem::getId, menuItemId);
        MenuItem menuItem = menuItemMapper.selectOne(wrapper);

        if (menuItem == null) {
            log.warn("菜品 {} 不存在", menuItemId);
            throw new BusinessException(ResultCode.MENU_ITEM_NOT_FOUND);
        }

        // 校验商家所有权，防止越权修改
        if (!menuItem.getMerchantId().equals(dto.getMerchantId())) {
            log.warn("菜品 {} 不属于商家 {}，更新被拒绝", menuItemId, dto.getMerchantId());
            throw new BusinessException(ResultCode.ACCESS_DENIED, "无权修改该菜品");
        }

        // 更新菜品字段
        menuItem.setCategoryId(dto.getCategoryId());
        menuItem.setName(dto.getName());
        menuItem.setDescription(dto.getDescription());
        menuItem.setImage(dto.getImage());
        menuItem.setImages(dto.getImages());
        menuItem.setPrice(BigDecimal.valueOf(dto.getPrice()));
        menuItem.setOriginalPrice(dto.getOriginalPrice() != null ? BigDecimal.valueOf(dto.getOriginalPrice()) : null);
        menuItem.setStock(dto.getStock());
        menuItem.setTags(dto.getTags());
        menuItem.setIsRecommended(dto.getIsRecommended() != null && dto.getIsRecommended() ? 1 : 0);

        menuItemMapper.updateById(menuItem);
        log.info("菜品 {} 更新成功", menuItemId);
    }

    /**
     * 删除菜品
     * 根据菜品ID删除对应的菜品记录（逻辑删除）
     *
     * @param menuItemId 菜品ID
     */
    @Override
    public void deleteMenuItem(Long menuItemId) {
        log.info("尝试删除菜品 {}", menuItemId);

        // 使用 LambdaQueryWrapper 查询菜品是否存在
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);
        wrapper.eq(MenuItem::getId, menuItemId);
        MenuItem menuItem = menuItemMapper.selectOne(wrapper);

        if (menuItem == null) {
            log.warn("菜品 {} 不存在，删除失败", menuItemId);
            throw new BusinessException(ResultCode.MENU_ITEM_NOT_FOUND);
        }

        menuItemMapper.deleteById(menuItemId);
        log.info("菜品 {} 删除成功", menuItemId);
    }

    /**
     * 上下架菜品
     * 根据菜品ID查询菜品，校验商家所有权后翻转状态字段（0-下架，1-上架）
     *
     * @param menuItemId 菜品ID
     * @param status     目标状态（true-上架，false-下架）
     */
    @Override
    public void toggleMenuItemStatus(Long menuItemId, boolean status) {
        log.info("尝试切换菜品 {} 的状态为：{}", menuItemId, status ? "上架" : "下架");

        // 使用 LambdaQueryWrapper 查询菜品是否存在
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);
        wrapper.eq(MenuItem::getId, menuItemId);
        MenuItem menuItem = menuItemMapper.selectOne(wrapper);

        if (menuItem == null) {
            log.warn("菜品 {} 不存在，状态切换失败", menuItemId);
            throw new BusinessException(ResultCode.MENU_ITEM_NOT_FOUND);
        }

        // 翻转状态字段
        menuItem.setStatus(status ? 1 : 0);
        menuItemMapper.updateById(menuItem);
        log.info("菜品 {} 状态切换为：{}", menuItemId, status ? "上架" : "下架");
    }

    /**
     * 获取商家的分类及菜品列表
     * 查询商家所有分类，对每个分类查询其下的菜品，组装成 MenuWithCategoriesVO 返回
     *
     * @param merchantId 商家ID
     * @return 分类及菜品 VO
     */
    @Override
    public MenuWithCategoriesVO getMenuWithCategories(Long merchantId) {
        log.info("查询商家 {} 的分类及菜品列表", merchantId);

        MenuWithCategoriesVO result = new MenuWithCategoriesVO();

        // 使用 LambdaQueryWrapper 查询该商家的所有分类，按排序权重升序排列
        LambdaQueryWrapper<MenuCategory> categoryWrapper = Wrappers.lambdaQuery(MenuCategory.class);
        categoryWrapper.eq(MenuCategory::getMerchantId, merchantId)
                       .orderByAsc(MenuCategory::getSortOrder);
        List<MenuCategory> categories = menuCategoryMapper.selectList(categoryWrapper);

        List<CategoryWithItems> categoryWithItemsList = new ArrayList<>();

        // 遍历每个分类，查询其下的菜品
        for (MenuCategory category : categories) {
            CategoryWithItems categoryWithItems = new CategoryWithItems();
            categoryWithItems.setId(category.getId());
            categoryWithItems.setName(category.getName());
            categoryWithItems.setSortOrder(category.getSortOrder());

            // 使用 LambdaQueryWrapper 查询该分类下的所有上架菜品
            LambdaQueryWrapper<MenuItem> itemWrapper = Wrappers.lambdaQuery(MenuItem.class);
            itemWrapper.eq(MenuItem::getCategoryId, category.getId())
                       .eq(MenuItem::getStatus, 1)
                       .orderByAsc(MenuItem::getId);
            List<MenuItem> menuItems = menuItemMapper.selectList(itemWrapper);

            // 将 MenuItem 实体转换为 MenuItemVO
            List<MenuItemVO> itemVOs = menuItems.stream().map(item -> {
                MenuItemVO vo = new MenuItemVO();
                BeanUtils.copyProperties(item, vo);
                // BigDecimal 转 Double
                if (item.getPrice() != null) {
                    vo.setPrice(item.getPrice().doubleValue());
                }
                if (item.getOriginalPrice() != null) {
                    vo.setOriginalPrice(item.getOriginalPrice().doubleValue());
                }
                if (item.getRating() != null) {
                    vo.setRating(item.getRating().doubleValue());
                }
                // Integer 转 Boolean
                vo.setIsRecommended(item.getIsRecommended() != null && item.getIsRecommended() == 1);
                // Integer 转 Long
                vo.setSales(item.getSales() != null ? item.getSales().longValue() : 0L);
                return vo;
            }).collect(Collectors.toList());

            categoryWithItems.setItems(itemVOs);
            categoryWithItemsList.add(categoryWithItems);
        }

        result.setCategories(categoryWithItemsList);
        log.info("商家 {} 的分类及菜品列表查询完成，共 {} 个分类", merchantId, categoryWithItemsList.size());
        return result;
    }

    /**
     * 搜索菜品
     * 根据关键词、分类ID、价格区间等条件动态构建查询，返回分页结果
     *
     * @param keyword      搜索关键词
     * @param categoryId   分类ID（可选）
     * @param minPrice     最低价格（可选）
     * @param maxPrice     最高价格（可选）
     * @param currentPage  当前页码
     * @param pageSize     每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<MenuItemVO> searchItems(String keyword, Integer categoryId,
                                               BigDecimal minPrice, BigDecimal maxPrice,
                                               Integer currentPage, int pageSize) {
        log.info("搜索菜品：keyword={}, categoryId={}, minPrice={}, maxPrice={}",
                keyword, categoryId, minPrice, maxPrice);

        // 使用 LambdaQueryWrapper 构建动态查询条件
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);

        // 关键词模糊匹配菜品名称
        if (StringUtils.hasText(keyword)) {
            wrapper.like(MenuItem::getName, keyword);
        }

        // 分类ID精确匹配
        if (categoryId != null) {
            wrapper.eq(MenuItem::getCategoryId, categoryId);
        }

        // 价格区间过滤
        if (minPrice != null) {
            wrapper.ge(MenuItem::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(MenuItem::getPrice, maxPrice);
        }

        // 只查询上架的菜品，按销量降序排列
        wrapper.eq(MenuItem::getStatus, 1)
               .orderByDesc(MenuItem::getSales);

        // 执行分页查询
        Page<MenuItem> page = new Page<>(currentPage, pageSize);
        Page<MenuItem> resultPage = menuItemMapper.selectPage(page, wrapper);

        // 将 MenuItem 实体列表转换为 MenuItemVO 列表
        List<MenuItemVO> voList = resultPage.getRecords().stream().map(item -> {
            MenuItemVO vo = new MenuItemVO();
            BeanUtils.copyProperties(item, vo);
            if (item.getPrice() != null) {
                vo.setPrice(item.getPrice().doubleValue());
            }
            if (item.getOriginalPrice() != null) {
                vo.setOriginalPrice(item.getOriginalPrice().doubleValue());
            }
            if (item.getRating() != null) {
                vo.setRating(item.getRating().doubleValue());
            }
            vo.setIsRecommended(item.getIsRecommended() != null && item.getIsRecommended() == 1);
            vo.setSales(item.getSales() != null ? item.getSales().longValue() : 0L);
            return vo;
        }).collect(Collectors.toList());

        PageResult<MenuItemVO> pageResult = PageResult.of(
                resultPage.getTotal(),
                currentPage,
                pageSize,
                voList
        );

        log.info("菜品搜索完成，共 {} 条结果", pageResult.getTotal());
        return pageResult;
    }

    /**
     * 获取推荐菜品
     * 查询所有标记为推荐且已上架的菜品，限制返回最多10条
     *
     * @return 推荐菜品列表
     */
    @Override
    public List<MenuItemVO> getRecommendedItems() {
        log.info("查询推荐菜品列表");

        // 使用 LambdaQueryWrapper 查询推荐且上架的菜品
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);
        wrapper.eq(MenuItem::getIsRecommended, 1)
               .eq(MenuItem::getStatus, 1)
               .orderByDesc(MenuItem::getCreateTime)
               .last("LIMIT 10");
        List<MenuItem> menuItems = menuItemMapper.selectList(wrapper);

        // 转换为 MenuItemVO 列表
        List<MenuItemVO> voList = menuItems.stream().map(item -> {
            MenuItemVO vo = new MenuItemVO();
            BeanUtils.copyProperties(item, vo);
            if (item.getPrice() != null) {
                vo.setPrice(item.getPrice().doubleValue());
            }
            if (item.getOriginalPrice() != null) {
                vo.setOriginalPrice(item.getOriginalPrice().doubleValue());
            }
            if (item.getRating() != null) {
                vo.setRating(item.getRating().doubleValue());
            }
            vo.setIsRecommended(true);
            vo.setSales(item.getSales() != null ? item.getSales().longValue() : 0L);
            return vo;
        }).collect(Collectors.toList());

        log.info("推荐菜品查询完成，共 {} 条", voList.size());
        return voList;
    }

    /**
     * 获取热门菜品
     * 查询所有已上架的菜品，按销量降序排列，返回销量最高的前N条
     *
     * @param limit 返回数量限制
     * @return 热门菜品列表
     */
    @Override
    public List<MenuItemVO> getHotItems(int limit) {
        log.info("查询热门菜品，限制数量：{}", limit);

        // 使用 LambdaQueryWrapper 按销量降序查询上架菜品
        LambdaQueryWrapper<MenuItem> wrapper = Wrappers.lambdaQuery(MenuItem.class);
        wrapper.eq(MenuItem::getStatus, 1)
               .orderByDesc(MenuItem::getSales)
               .last("LIMIT " + limit);
        List<MenuItem> menuItems = menuItemMapper.selectList(wrapper);

        // 转换为 MenuItemVO 列表
        List<MenuItemVO> voList = menuItems.stream().map(item -> {
            MenuItemVO vo = new MenuItemVO();
            BeanUtils.copyProperties(item, vo);
            if (item.getPrice() != null) {
                vo.setPrice(item.getPrice().doubleValue());
            }
            if (item.getOriginalPrice() != null) {
                vo.setOriginalPrice(item.getOriginalPrice().doubleValue());
            }
            if (item.getRating() != null) {
                vo.setRating(item.getRating().doubleValue());
            }
            vo.setIsRecommended(item.getIsRecommended() != null && item.getIsRecommended() == 1);
            vo.setSales(item.getSales() != null ? item.getSales().longValue() : 0L);
            return vo;
        }).collect(Collectors.toList());

        log.info("热门菜品查询完成，共 {} 条", voList.size());
        return voList;
    }
}
