package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.AddressDTO;
import com.restaurant.model.vo.AddressVO;
import com.restaurant.service.DeliveryAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器（用户端）
 * API路径: /api/user/address/**
 */
@Slf4j
@RestController
@RequestMapping("/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final DeliveryAddressService addressService;

    /**
     * 新增收货地址
     * POST /api/user/address
     */
    @PostMapping
    public Result<Void> addAddress(@RequestHeader("X-User-Id") Long userId,
                                    @Valid @RequestBody AddressDTO dto) {
        log.info("新增收货地址: userId={}", userId);
        addressService.addAddress(userId, dto);
        return Result.success();
    }

    /**
     * 更新收货地址
     * PUT /api/user/address/{id}
     */
    @PutMapping("/{id}")
    public Result<Void> updateAddress(@RequestHeader("X-User-Id") Long userId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody AddressDTO dto) {
        log.info("更新收货地址: userId={}, id={}", userId, id);
        addressService.updateAddress(userId, id, dto);
        return Result.success();
    }

    /**
     * 删除收货地址
     * DELETE /api/user/address/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id,
                                       @RequestHeader("X-User-Id") Long userId) {
        log.info("删除收货地址: id={}", id);
        addressService.deleteAddress(id, userId);
        return Result.success();
    }

    /**
     * 获取收货地址列表
     * GET /api/user/address
     */
    @GetMapping
    public Result<List<AddressVO>> listAddresses(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取收货地址列表: userId={}", userId);
        return Result.success(addressService.listAddresses(userId));
    }

    /**
     * 设置默认收货地址
     * PUT /api/user/address/{id}/default
     */
    @PutMapping("/{id}/default")
    public Result<Void> setDefaultAddress(@PathVariable Long id,
                                           @RequestHeader("X-User-Id") Long userId) {
        log.info("设置默认收货地址: id={}", id);
        addressService.setDefaultAddress(id, userId);
        return Result.success();
    }

    /**
     * 获取默认收货地址
     * GET /api/user/address/default
     */
    @GetMapping("/default")
    public Result<AddressVO> getDefaultAddress(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取默认收货地址: userId={}", userId);
        return Result.success(addressService.getDefaultAddress(userId));
    }
}
