package com.barbershop.controller.admin;

import com.barbershop.common.constants.BookingStatus;
import com.barbershop.common.result.Result;
import com.barbershop.entity.Booking;
import com.barbershop.entity.ServiceItem;
import com.barbershop.entity.SysUser;
import com.barbershop.mapper.BookingMapper;
import com.barbershop.mapper.ServiceItemMapper;
import com.barbershop.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "预约管理")
@RestController
@RequestMapping("/admin/booking")
public class BookingController {

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @ApiOperation("预约列表")
    @GetMapping("/list")
    public Result<IPage<Booking>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {

        Page<Booking> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Booking::getStatus, status);
        }
        if (startDate != null) {
            wrapper.ge(Booking::getBookDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Booking::getBookDate, endDate);
        }
        wrapper.orderByDesc(Booking::getCreateTime);

        IPage<Booking> result = bookingMapper.selectPage(pageParam, wrapper);

        // 填充服务名称、价格、用户手机号和昵称
        List<Booking> records = result.getRecords();
        if (!records.isEmpty()) {
            // 服务信息
            List<Long> serviceIds = records.stream()
                    .map(Booking::getServiceId)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, ServiceItem> serviceMap = serviceItemMapper.selectBatchIds(serviceIds).stream()
                    .collect(Collectors.toMap(ServiceItem::getId, s -> s));

            // 用户信息
            List<Long> userIds = records.stream()
                    .map(Booking::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, u -> u));

            for (Booking b : records) {
                ServiceItem s = serviceMap.get(b.getServiceId());
                if (s != null) {
                    b.setServiceName(s.getName());
                    b.setServicePrice(s.getPrice());
                }
                SysUser u = userMap.get(b.getUserId());
                if (u != null) {
                    b.setUserNickname(u.getNickname());
                    b.setUserPhone(u.getPhone());
                }
            }
        }

        return Result.success(result);
    }

    @ApiOperation("确认预约")
    @PutMapping("/{id}/confirm")
    public Result<?> confirm(@PathVariable Long id) {
        Booking booking = bookingMapper.selectById(id);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingMapper.updateById(booking);
        return Result.success();
    }

    @ApiOperation("完成预约")
    @PutMapping("/{id}/complete")
    public Result<?> complete(@PathVariable Long id) {
        Booking booking = bookingMapper.selectById(id);
        booking.setStatus(BookingStatus.COMPLETED);
        bookingMapper.updateById(booking);
        return Result.success();
    }

    @ApiOperation("取消预约")
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Booking booking = bookingMapper.selectById(id);
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelReason(reason != null ? reason : "管理员取消");
        bookingMapper.updateById(booking);
        return Result.success();
    }
}
