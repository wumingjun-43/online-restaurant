package com.restaurant.service;

import com.restaurant.model.dto.AddressDTO;
import com.restaurant.model.vo.AddressVO;

import java.util.List;

/**
 * 收货地址服务接口
 * 处理地址的新增、更新、删除、默认地址管理等业务
 */
public interface DeliveryAddressService {

    /**
     * 新增地址
     * @param userId 用户ID
     * @param dto 地址信息
     */
    void addAddress(Long userId, AddressDTO dto);

    /**
     * 更新地址
     * @param userId 用户ID（权限校验）
     * @param addressId 地址ID
     * @param dto 地址信息
     */
    void updateAddress(Long userId, Long addressId, AddressDTO dto);

    /**
     * 删除地址
     * @param addressId 地址ID
     * @param userId 用户ID（权限校验）
     */
    void deleteAddress(Long addressId, Long userId);

    /**
     * 获取地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<AddressVO> listAddresses(Long userId);

    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @param userId 用户ID
     */
    void setDefaultAddress(Long addressId, Long userId);

    /**
     * 获取默认地址
     * @param userId 用户ID
     * @return 默认地址VO
     */
    AddressVO getDefaultAddress(Long userId);
}
