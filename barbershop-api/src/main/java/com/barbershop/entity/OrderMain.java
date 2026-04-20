package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_main")
public class OrderMain {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;         // 订单号
    private Long userId;            // 用户ID
    private Long cardId;            // 使用会员卡
    private String orderType;       // BOOKING/PRODUCT/RECHARGE
    private BigDecimal totalAmount; // 订单总额
    private BigDecimal discountAmount; // 优惠金额
    private BigDecimal payAmount;   // 实付金额
    private String payWay;          // WECHAT/CARD/CASH/SCAN
    private Integer status;         // 1待支付 2已支付 3已取消 4已退款
    private Long bookingId;         // 关联预约
    private String remark;          // 备注
    private LocalDateTime payTime;  // 支付时间

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
