package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("account_flow")
public class AccountFlow {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;            // 用户ID
    private Long cardId;            // 会员卡ID
    private String flowType;        // RECHARGE/CONSUME/GIVE/REFUND
    private BigDecimal amount;      // 变动金额
    private BigDecimal balanceBefore;// 变动前余额
    private BigDecimal balanceAfter; // 变动后余额
    private Long orderId;          // 关联订单
    private String remark;          // 备注
    private Long operatorId;        // 操作人

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
