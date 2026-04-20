package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("service_item")
public class ServiceItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId = 1L;  // 分类ID，默认1
    private String name;           // 项目名称
    private String description;    // 描述
    private BigDecimal price;      // 原价
    private Integer duration;      // 服务时长(分钟)
    private String coverImg;       // 封面图
    private String staffIds;       // 可服务员工ID列表
    private Integer status;        // 1上架 0下架
    private Integer sortOrder;    // 排序，越小越靠前

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
