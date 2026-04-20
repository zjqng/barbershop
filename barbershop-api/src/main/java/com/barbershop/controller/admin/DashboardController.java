package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.dto.resp.DashboardResp;
import com.barbershop.entity.Booking;
import com.barbershop.entity.OrderMain;
import com.barbershop.mapper.BookingMapper;
import com.barbershop.mapper.OrderMainMapper;
import com.barbershop.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Api(tags = "仪表盘")
@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

    @Autowired
    private OrderMainMapper orderMainMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @ApiOperation("获取统计数据")
    @GetMapping("/stats")
    public Result<DashboardResp> getStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        // 今日营收
        BigDecimal todayRevenue = orderMainMapper.selectList(
            new LambdaQueryWrapper<OrderMain>()
                .eq(OrderMain::getStatus, 2)
                .between(OrderMain::getCreateTime, todayStart, todayEnd)
        ).stream()
        .map(OrderMain::getPayAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 今日预约数
        Long todayBookings = Long.valueOf(bookingMapper.selectCount(
            new LambdaQueryWrapper<Booking>()
                .between(Booking::getBookDate, LocalDate.now(), LocalDate.now())
        ));

        // 今日订单数
        Long todayOrders = Long.valueOf(orderMainMapper.selectCount(
            new LambdaQueryWrapper<OrderMain>()
                .between(OrderMain::getCreateTime, todayStart, todayEnd)
        ));

        // 会员总数
        Long totalMembers = Long.valueOf(sysUserMapper.selectCount(null));

        DashboardResp resp = new DashboardResp();
        resp.setTodayRevenue(todayRevenue);
        resp.setTodayBookings(todayBookings);
        resp.setTodayOrders(todayOrders);
        resp.setTotalMembers(totalMembers);
        resp.setMonthRevenue(BigDecimal.ZERO);
        resp.setWeekRevenue(BigDecimal.ZERO);

        return Result.success(resp);
    }
}
