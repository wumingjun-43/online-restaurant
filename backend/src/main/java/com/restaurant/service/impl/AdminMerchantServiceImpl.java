package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.vo.AdminMerchantVO;
import com.restaurant.service.AdminMerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理后台商家管理服务实现类
 * 负责平台管理员对商家的分页查询、审核等操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMerchantServiceImpl implements AdminMerchantService {

    private final MerchantMapper merchantMapper;

    /**
     * 获取商家列表（分页）
     * 支持按商家名称关键词模糊搜索，按创建时间倒序排列
     */
    @Override
    public PageResult<AdminMerchantVO> listMerchants(int currentPage, int pageSize, String keyword) {
        Page<Merchant> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        // 如果有关键词，则按商家名称进行模糊匹配
        wrapper.like(keyword != null && !keyword.isEmpty(), Merchant::getName, keyword)
               .orderByDesc(Merchant::getCreateTime);
        Page<Merchant> result = merchantMapper.selectPage(page, wrapper);

        // 将实体列表转换为VO列表
        List<AdminMerchantVO> voList = result.getRecords().stream().map(m -> {
            AdminMerchantVO vo = new AdminMerchantVO();
            vo.setId(m.getId());
            vo.setName(m.getName());
            vo.setPhone(m.getPhone());
            vo.setAddress(m.getAddress());
            vo.setApprovalStatus(m.getApprovalStatus());
            vo.setBusinessStatus(m.getBusinessStatus());
            vo.setAverageRating(m.getAverageRating() != null ? m.getAverageRating().doubleValue() : 0.0);
            vo.setTotalSales(m.getTotalSales() != null ? m.getTotalSales().longValue() : 0L);
            vo.setCreateTime(m.getCreateTime() != null ? m.getCreateTime().toString() : null);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), voList);
    }

    /**
     * 审核商家
     * approved=true时设置approvalStatus为1（已通过），false时为2（已拒绝）
     */
    @Override
    public void approveMerchant(Long merchantId, boolean approved, String reason) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            log.warn("审核商家失败: 商家不存在, merchantId={}", merchantId);
            throw new BusinessException(ResultCode.MERCHANT_NOT_FOUND);
        }
        // 更新审核状态：1=已通过，2=已拒绝
        merchant.setApprovalStatus(approved ? 1 : 2);
        merchantMapper.updateById(merchant);
        log.info("商家审核完成: merchantId={}, name={}, approved={}", merchantId, merchant.getName(), approved);
    }

    /**
     * 获取待审核商家列表
     */
    @Override
    public List<AdminMerchantVO> listPendingMerchants() {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getApprovalStatus, 0)
               .orderByDesc(Merchant::getCreateTime);
        List<Merchant> merchants = merchantMapper.selectList(wrapper);
        return merchants.stream().map(m -> {
            AdminMerchantVO vo = new AdminMerchantVO();
            vo.setId(m.getId());
            vo.setName(m.getName());
            vo.setPhone(m.getPhone());
            vo.setAddress(m.getAddress());
            vo.setApprovalStatus(m.getApprovalStatus());
            vo.setBusinessStatus(m.getBusinessStatus());
            vo.setTotalSales(m.getTotalSales() != null ? m.getTotalSales().longValue() : 0L);
            vo.setCreateTime(m.getCreateTime() != null ? m.getCreateTime().toString() : null);
            return vo;
        }).collect(Collectors.toList());
    }
}
