package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer categoryId;    // 商品分类
    private String name;           // 商品名称
    private String subtitle;       // 副标题
    private BigDecimal price;      // 售价
    private BigDecimal originalPrice; // 原价
    private Integer stock;         // 库存
    private String unit;           // 单位
    private String coverImg;       // 封面图
    private String detailImgs;     // 详情图片JSON
    private Integer status;        // 1上架 0下架

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
