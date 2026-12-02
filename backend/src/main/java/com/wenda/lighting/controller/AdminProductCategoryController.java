package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.ProductCategoryDto;
import com.wenda.lighting.entity.ProductCategory;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "管理端-商品分类")
@RestController
@RequestMapping("/api/admin/product-categories")
@SaCheckRole("admin")
@RequiredArgsConstructor
public class AdminProductCategoryController {

    private final AdminProductService adminProductService;

    @Operation(summary = "商品分类列表")
    @GetMapping
    public Result<List<ProductCategory>> list() {
        return Result.ok(adminProductService.categoryList());
    }

    @Operation(summary = "新增商品分类")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ProductCategoryDto dto) {
        return Result.ok(adminProductService.createCategory(dto));
    }

    @Operation(summary = "编辑商品分类")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductCategoryDto dto) {
        adminProductService.updateCategory(id, dto);
        return Result.ok();
    }

    @Operation(summary = "删除商品分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminProductService.deleteCategory(id);
        return Result.ok();
    }
}