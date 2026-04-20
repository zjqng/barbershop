package com.barbershop.controller.mini;

import com.barbershop.common.result.Result;
import com.barbershop.entity.Product;
import com.barbershop.mapper.ProductMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "小程序-商品")
@RestController
@RequestMapping("/mini/product")
public class MiniProductController {

    @Autowired
    private ProductMapper productMapper;

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<List<Product>> list() {
        List<Product> list = productMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getCreateTime)
        );
        return Result.success(list);
    }

    @ApiOperation("商品详情")
    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        return Result.success(product);
    }
}
