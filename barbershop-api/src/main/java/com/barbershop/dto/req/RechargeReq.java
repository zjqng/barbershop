package com.barbershop.dto.req;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 充值请求
 */
@Data
public class RechargeReq {

    private Long userId;                // 用户ID
    private Long cardId;               // 会员卡ID
    private Long ruleId;               // 充值规则ID(可选)
    private BigDecimal rechargeAmount;  // 充值金额
}
