package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_detail")
public class OrderDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;          // 订单ID
    private String itemType;       // SERVICE/PRODUCT
    private Long itemId;           // 服务或商品ID
    private String itemName;       // 项目名称快照
    private BigDecimal itemPrice;  // 单价快照
    private Integer quantity;       // 数量
    private BigDecimal subtotal;   // 小计

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
