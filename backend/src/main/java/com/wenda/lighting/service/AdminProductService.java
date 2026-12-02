package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.dto.ProductCategoryDto;
import com.wenda.lighting.dto.ProductDto;
import com.wenda.lighting.entity.Product;
import com.wenda.lighting.entity.ProductCategory;
import com.wenda.lighting.mapper.ProductCategoryMapper;
import com.wenda.lighting.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminProductService {

    private final ProductCategoryMapper productCategoryMapper;
    private final ProductMapper productMapper;

    public List<ProductCategory> categoryList() {
        return productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .orderByAsc(ProductCategory::getSort).orderByAsc(ProductCategory::getId));
    }

    @Transactional
    public Long createCategory(ProductCategoryDto dto) {
        requireCategoryNameUnique(dto.getName(), null);
        ProductCategory c = new ProductCategory();
        c.setName(dto.getName());
        c.setSort(dto.getSort() == null ? 0 : dto.getSort());
        productCategoryMapper.insert(c);
        return c.getId();
    }

    @Transactional
    public void updateCategory(Long id, ProductCategoryDto dto) {
        ProductCategory c = requireCategory(id);
        requireCategoryNameUnique(dto.getName(), id);
        c.setName(dto.getName());
        if (dto.getSort() != null) {
            c.setSort(dto.getSort());
        }
        productCategoryMapper.updateById(c);
    }

    @Transactional
    public void deleteCategory(Long id) {
        requireCategory(id);
        long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, id));
        if (count > 0) {
            throw new BizException(2052, "该分类下仍有商品，无法删除");
        }
        productCategoryMapper.deleteById(id);
    }

    public List<Map<String, Object>> productList(Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .orderByAsc(Product::getId);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Product::getName, keyword).or().like(Product::getModel, keyword));
        }
        Map<Long, String> categoryNames = productCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName, (a, b) -> a));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Product p : productMapper.selectList(wrapper)) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("categoryId", p.getCategoryId());
            item.put("categoryName", categoryNames.get(p.getCategoryId()));
            item.put("name", p.getName());
            item.put("model", p.getModel());
            item.put("coverOssKey", p.getCoverOssKey());
            item.put("price", p.getPrice());
            item.put("status", p.getStatus());
            result.add(item);
        }
        return result;
    }

    @Transactional
    public Long createProduct(ProductDto dto) {
        requireCategory(dto.getCategoryId());
        Product p = new Product();
        p.setCategoryId(dto.getCategoryId());
        p.setName(dto.getName());
        p.setModel(dto.getModel());
        p.setCoverOssKey(dto.getCoverOssKey());
        p.setPrice(dto.getPrice() == null ? BigDecimal.ZERO : dto.getPrice());
        p.setStatus(dto.getStatus() == null ? 1 : (dto.getStatus() == 1 ? 1 : 0));
        productMapper.insert(p);
        return p.getId();
    }

    @Transactional
    public void updateProduct(Long id, ProductDto dto) {
        Product p = requireProduct(id);
        requireCategory(dto.getCategoryId());
        p.setCategoryId(dto.getCategoryId());
        p.setName(dto.getName());
        p.setModel(dto.getModel());
        p.setCoverOssKey(dto.getCoverOssKey());
        if (dto.getPrice() != null) {
            p.setPrice(dto.getPrice());
        }
        productMapper.updateById(p);
    }

    @Transactional
    public void setProductStatus(Long id, int status) {
        Product p = requireProduct(id);
        p.setStatus(status == 1 ? 1 : 0);
        productMapper.updateById(p);
    }

    @Transactional
    public void deleteProduct(Long id) {
        requireProduct(id);
        productMapper.deleteById(id);
    }

    private void requireCategoryNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getName, name);
        if (excludeId != null) {
            wrapper.ne(ProductCategory::getId, excludeId);
        }
        if (productCategoryMapper.selectCount(wrapper) > 0) {
            throw new BizException(2050, "分类名称已存在");
        }
    }

    private ProductCategory requireCategory(Long id) {
        ProductCategory c = productCategoryMapper.selectById(id);
        if (c == null) {
            throw new BizException(2051, "商品分类不存在");
        }
        return c;
    }

    private Product requireProduct(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) {
            throw new BizException(2053, "商品不存在");
        }
        return p;
    }
}