package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_card")
public class MemberCard {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;             // 用户ID
    private String cardNo;           // 卡号
    private String cardType;         // 卡类型 GOLDEN/SILVER/NORMAL
    private String cardName;         // 卡名称
    private BigDecimal balance;      // 余额
    private BigDecimal giveBalance;  // 赠送余额
    private BigDecimal discountRate; // 折扣率
    private BigDecimal totalRecharge;// 累计充值
    private LocalDateTime expireTime;// 到期时间
    private Integer status;          // 1正常 0冻结

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
