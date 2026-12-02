package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.AddressDto;
import com.wenda.lighting.entity.Address;
import com.wenda.lighting.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "客户端-地址簿")
@RestController
@RequestMapping("/api/addresses")
@SaCheckRole("customer")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "我的地址列表")
    @GetMapping
    public Result<List<Address>> list() {
        return Result.ok(addressService.list(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "新增地址")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody AddressDto dto) {
        return Result.ok(addressService.create(StpUtil.getLoginIdAsLong(), dto));
    }

    @Operation(summary = "编辑地址")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AddressDto dto) {
        addressService.update(StpUtil.getLoginIdAsLong(), id, dto);
        return Result.ok();
    }

    @Operation(summary = "设为默认地址")
    @PostMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(StpUtil.getLoginIdAsLong(), id);
        return Result.ok();
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(StpUtil.getLoginIdAsLong(), id);
        return Result.ok();
    }
}