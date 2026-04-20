package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recharge_rule")
public class RechargeRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;            // 规则名称
    private BigDecimal rechargeAmount; // 充值金额
    private BigDecimal giveAmount;  // 赠送金额
    private Integer giveScore;      // 赠送积分
    private Integer sortOrder;     // 排序
    private Integer status;         // 1启用 0禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
