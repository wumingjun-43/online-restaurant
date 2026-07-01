package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.DeliveryAddressMapper;
import com.restaurant.model.dto.AddressDTO;
import com.restaurant.model.entity.DeliveryAddress;
import com.restaurant.model.vo.AddressVO;
import com.restaurant.service.DeliveryAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 收货地址服务实现类
 * 负责处理地址的新增、更新、删除、默认地址管理等业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryAddressServiceImpl implements DeliveryAddressService {

    private final DeliveryAddressMapper deliveryAddressMapper;

    /**
     * 新增收货地址
     * 校验地址数据，若设为默认地址则先将该用户其他地址取消默认，然后插入新地址记录
     *
     * @param userId 用户ID
     * @param dto    地址信息DTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(Long userId, AddressDTO dto) {
        log.info("用户 {} 尝试新增收货地址", userId);

        // 构建收货地址实体
        DeliveryAddress address = new DeliveryAddress();
        address.setUserId(userId);
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());

        // 经纬度转换（DTO中使用Double，实体中使用BigDecimal）
        if (dto.getLatitude() != null) {
            address.setLatitude(java.math.BigDecimal.valueOf(dto.getLatitude()));
        }
        if (dto.getLongitude() != null) {
            address.setLongitude(java.math.BigDecimal.valueOf(dto.getLongitude()));
        }

        // 如果设为默认地址，先将该用户其他地址取消默认
        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            unsetAllDefaultAddresses(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        // 插入新地址记录
        deliveryAddressMapper.insert(address);
        log.info("用户 {} 新增地址成功，地址ID: {}", userId, address.getId());
    }

    /**
     * 更新收货地址
     * 根据地址ID和用户ID查询原记录，验证所有权后更新地址信息
     *
     * @param addressId 地址ID
     * @param dto       地址信息DTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Long addressId, AddressDTO dto) {
        log.info("尝试更新地址，地址ID: {}, 用户ID: {}", addressId, userId);

        // 根据地址ID和用户ID查询原记录
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getId, addressId)
               .eq(DeliveryAddress::getUserId, userId);
        DeliveryAddress existingAddress = deliveryAddressMapper.selectOne(wrapper);
        if (existingAddress == null) {
            log.warn("地址不存在或无权操作，地址ID: {}", addressId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 更新地址信息
        existingAddress.setReceiverName(dto.getReceiverName());
        existingAddress.setReceiverPhone(dto.getReceiverPhone());
        existingAddress.setProvince(dto.getProvince());
        existingAddress.setCity(dto.getCity());
        existingAddress.setDistrict(dto.getDistrict());
        existingAddress.setDetailAddress(dto.getDetailAddress());

        // 经纬度转换
        if (dto.getLatitude() != null) {
            existingAddress.setLatitude(java.math.BigDecimal.valueOf(dto.getLatitude()));
        }
        if (dto.getLongitude() != null) {
            existingAddress.setLongitude(java.math.BigDecimal.valueOf(dto.getLongitude()));
        }

        // 处理默认地址状态变更
        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            // 如果改为默认地址，先取消其他地址的默认状态
            unsetAllDefaultAddresses(existingAddress.getUserId());
            existingAddress.setIsDefault(1);
        }

        // 保存更新
        deliveryAddressMapper.updateById(existingAddress);
        log.info("地址更新成功，地址ID: {}", addressId);
    }

    /**
     * 删除收货地址
     * 根据地址ID和用户ID查询原记录，验证所有权后删除地址
     *
     * @param addressId 地址ID
     * @param userId    用户ID（权限校验）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long addressId, Long userId) {
        log.info("用户 {} 尝试删除地址，地址ID: {}", userId, addressId);

        // 根据地址ID查询原记录
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getId, addressId)
               .eq(DeliveryAddress::getUserId, userId);
        DeliveryAddress address = deliveryAddressMapper.selectOne(wrapper);
        if (address == null) {
            log.warn("地址不存在或无权删除，地址ID: {}", addressId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 删除地址记录
        deliveryAddressMapper.deleteById(addressId);
        log.info("用户 {} 删除地址成功，地址ID: {}", userId, addressId);
    }

    /**
     * 获取用户的收货地址列表
     * 查询该用户的所有地址记录，转换为 AddressVO 返回，按默认地址优先排序
     *
     * @param userId 用户ID
     * @return 地址列表
     */
    @Override
    public List<AddressVO> listAddresses(Long userId) {
        log.info("查询用户 {} 的地址列表", userId);

        // 使用 LambdaQueryWrapper 查询该用户的所有地址，按是否默认降序排列
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getUserId, userId)
               .orderByDesc(DeliveryAddress::getIsDefault)
               .orderByAsc(DeliveryAddress::getCreateTime);
        List<DeliveryAddress> addresses = deliveryAddressMapper.selectList(wrapper);

        // 转换为 AddressVO 列表
        List<AddressVO> result = addresses.stream().map(this::convertToVO).collect(Collectors.toList());

        log.info("用户 {} 地址列表查询完成，共 {} 条记录", userId, result.size());
        return result;
    }

    /**
     * 设置默认收货地址
     * 将指定地址设为用户的默认地址，同时取消该用户其他地址的默认状态
     *
     * @param addressId 地址ID
     * @param userId    用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long addressId, Long userId) {
        log.info("用户 {} 尝试设置默认地址，地址ID: {}", userId, addressId);

        // 根据地址ID查询原记录
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getId, addressId)
               .eq(DeliveryAddress::getUserId, userId);
        DeliveryAddress address = deliveryAddressMapper.selectOne(wrapper);
        if (address == null) {
            log.warn("地址不存在或无权操作，地址ID: {}", addressId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 取消该用户所有地址的默认状态
        unsetAllDefaultAddresses(userId);

        // 将指定地址设为默认
        address.setIsDefault(1);
        deliveryAddressMapper.updateById(address);

        log.info("用户 {} 设置默认地址成功，地址ID: {}", userId, addressId);
    }

    /**
     * 获取用户的默认收货地址
     * 查询该用户默认地址（isDefault=1），不存在则返回 null
     *
     * @param userId 用户ID
     * @return 默认地址VO，不存在则返回 null
     */
    @Override
    public AddressVO getDefaultAddress(Long userId) {
        log.info("查询用户 {} 的默认地址", userId);

        // 使用 LambdaQueryWrapper 查询默认地址
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getUserId, userId)
               .eq(DeliveryAddress::getIsDefault, 1);
        DeliveryAddress address = deliveryAddressMapper.selectOne(wrapper);

        if (address == null) {
            log.info("用户 {} 暂无默认地址", userId);
            return null;
        }

        AddressVO vo = convertToVO(address);
        log.info("用户 {} 默认地址查询完成，地址ID: {}", userId, address.getId());
        return vo;
    }

    /**
     * 将 DeliveryAddress 实体转换为 AddressVO 视图对象
     *
     * @param address 地址实体
     * @return 地址VO
     */
    private AddressVO convertToVO(DeliveryAddress address) {
        AddressVO vo = new AddressVO();
        vo.setId(address.getId());
        vo.setReceiverName(address.getReceiverName());
        vo.setReceiverPhone(address.getReceiverPhone());
        vo.setProvince(address.getProvince());
        vo.setCity(address.getCity());
        vo.setDistrict(address.getDistrict());
        vo.setDetailAddress(address.getDetailAddress());
        vo.setIsDefault(address.getIsDefault() != null && address.getIsDefault() == 1);
        return vo;
    }

    /**
     * 取消指定用户所有地址的默认状态
     * 将所有 isDefault=1 的地址更新为 isDefault=0
     *
     * @param userId 用户ID
     */
    private void unsetAllDefaultAddresses(Long userId) {
        LambdaQueryWrapper<DeliveryAddress> wrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        wrapper.eq(DeliveryAddress::getUserId, userId)
               .eq(DeliveryAddress::getIsDefault, 1);
        List<DeliveryAddress> addresses = deliveryAddressMapper.selectList(wrapper);

        if (!addresses.isEmpty()) {
            for (DeliveryAddress address : addresses) {
                address.setIsDefault(0);
                deliveryAddressMapper.updateById(address);
            }
            log.debug("用户 {} 的 {} 个地址已取消默认状态", userId, addresses.size());
        }
    }
}
