package com.barbershop.dto.req;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 扫码收款请求
 */
@Data
public class ScanPayReq {

    private Long userId;       // 付款用户(可选)
    private BigDecimal amount;  // 收款金额
    private String payWay;      // WECHAT/ZHIFUBAO/CASH
    private String scanCode;   // 扫码枪扫描的付款码
    private String remark;     // 备注
}
