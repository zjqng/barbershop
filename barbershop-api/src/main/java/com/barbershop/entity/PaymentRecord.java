package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tradeNo;        // 支付流水号
    private String orderNo;         // 关联订单号
    private Long userId;           // 付款用户
    private BigDecimal amount;      // 金额
    private String payWay;          // WECHAT/ZHIFUBAO/CASH
    private String scanDevice;     // 扫码设备编号
    private Long operatorId;       // 操作员
    private Integer status;        // 1成功 0失败
    private String remark;         // 备注

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
