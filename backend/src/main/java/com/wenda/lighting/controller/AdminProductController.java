package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.ProductDto;
import com.wenda.lighting.service.AdminProductService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "管理端-商品管理")
@RestController
@RequestMapping("/api/admin/products")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService adminProductService;

    @Operation(summary = "商品列表(可按分类/关键字过滤)")
    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) Long categoryId,
                                                  @RequestParam(required = false) String keyword) {
        return Result.ok(adminProductService.productList(categoryId, keyword));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProductDto dto) {
        return Result.ok(adminProductService.createProduct(dto));
    }

    @Operation(summary = "编辑商品")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDto dto) {
        adminProductService.updateProduct(id, dto);
        return Result.ok();
    }

    @Operation(summary = "上架/下架商品")
    @PostMapping("/{id}/status")
    public Result<Void> setStatus(@PathVariable Long id, @RequestParam int status) {
        adminProductService.setProductStatus(id, status);
        return Result.ok();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminProductService.deleteProduct(id);
        return Result.ok();
    }
}