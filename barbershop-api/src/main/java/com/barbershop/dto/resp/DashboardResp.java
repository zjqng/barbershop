package com.barbershop.dto.resp;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 仪表盘统计响应
 */
@Data
public class DashboardResp {

    private BigDecimal todayRevenue;     // 今日营收
    private Long todayBookings;          // 今日预约数
    private Long todayOrders;            // 今日订单数
    private Long totalMembers;           // 会员总数
    private BigDecimal monthRevenue;     // 本月营收
    private BigDecimal weekRevenue;      // 本周营收
}
