package com.barbershop.controller.mini;

import com.barbershop.common.result.Result;
import com.barbershop.common.util.OrderNoUtil;
import com.barbershop.common.util.DateUtil;
import com.barbershop.entity.Booking;
import com.barbershop.entity.Staff;
import com.barbershop.entity.ServiceItem;
import com.barbershop.mapper.BookingMapper;
import com.barbershop.mapper.StaffMapper;
import com.barbershop.mapper.ServiceItemMapper;
import com.barbershop.common.constants.BookingStatus;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Api(tags = "小程序-预约")
@RestController
@RequestMapping("/mini/booking")
public class MiniBookingController {

    @Autowired
    private StaffMapper staffMapper;

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @ApiOperation("获取服务项目列表")
    @GetMapping("/services")
    public Result<List<ServiceItem>> getServices() {
        List<ServiceItem> list = serviceItemMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, 1)
                .orderByAsc(ServiceItem::getCategoryId)
                .orderByAsc(ServiceItem::getSortOrder)
        );
        return Result.success(list);
    }

    @ApiOperation("获取理发师列表")
    @GetMapping("/staffs")
    public Result<List<Staff>> getStaffs() {
        List<Staff> list = staffMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Staff>()
                .eq(Staff::getStatus, 1)
                .orderByDesc(Staff::getSkillLevel)
        );
        return Result.success(list);
    }

    @ApiOperation("获取理发师可服务时间(简化版)")
    @GetMapping("/slots")
    public Result<List<String>> getSlots(@RequestParam(required = false) Long staffId,
                                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<String> slots = Arrays.asList(
            "09:00", "10:00", "11:00", "13:00", "14:00", "15:00",
            "16:00", "17:00", "18:00", "19:00", "20:00"
        );
        return Result.success(slots);
    }

    @ApiOperation("创建预约")
    @PostMapping("/create")
    @Transactional
    public Result<Booking> createBooking(@RequestBody Booking booking) {
        ServiceItem service = serviceItemMapper.selectById(booking.getServiceId());
        if (service == null) {
            return Result.error("服务项目不存在");
        }

        java.time.LocalTime endTime = DateUtil.calcEndTime(booking.getBookTime(), service.getDuration());

        booking.setOrderNo(OrderNoUtil.generateBookingNo());
        booking.setBookEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setRemark(booking.getRemark() != null ? booking.getRemark() : "");
        bookingMapper.insert(booking);

        return Result.success(booking);
    }

    @ApiOperation("我的预约列表")
    @GetMapping("/myList")
    public Result<List<Booking>> myList(@RequestParam(required = false) Long userId) {
        List<Booking> list = bookingMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Booking>()
                .eq(userId != null, Booking::getUserId, userId)
                .orderByDesc(Booking::getCreateTime)
                .last("LIMIT 20")
        );
        return Result.success(list);
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel")
    public Result<?> cancelBooking(@RequestParam Long bookingId,
                                  @RequestParam(required = false) String reason) {
        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            return Result.error("预约不存在");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelReason(reason != null ? reason : "用户取消");
        bookingMapper.updateById(booking);
        return Result.success();
    }
}
