package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.entity.Product;
import com.barbershop.entity.ServiceItem;
import com.barbershop.mapper.ProductMapper;
import com.barbershop.mapper.ServiceItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "商品管理")
@RestController
@RequestMapping("/admin/product")
public class ProductController {

    @Autowired
    private ProductMapper productMapper;

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<IPage<Product>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String keyword) {

        Page<Product> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        wrapper.orderByDesc(Product::getCreateTime);

        IPage<Product> result = productMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @ApiOperation("新增/编辑商品")
    @PostMapping("/save")
    public Result<?> save(@RequestBody Product product) {
        if (product.getId() != null) {
            productMapper.updateById(product);
        } else {
            productMapper.insert(product);
        }
        return Result.success();
    }

    @ApiOperation("删除商品")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.success();
    }

    @ApiOperation("上下架商品")
    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        productMapper.updateById(product);
        return Result.success();
    }
}
