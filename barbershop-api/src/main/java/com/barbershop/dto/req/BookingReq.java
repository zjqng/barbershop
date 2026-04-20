package com.barbershop.dto.req;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 预约请求
 */
@Data
public class BookingReq {

    private Long userId;       // 用户ID
    private Long staffId;      // 理发师ID
    private Long serviceId;    // 服务项目ID
    private LocalDate bookDate; // 预约日期
    private LocalTime bookTime; // 预约时间
    private String remark;      // 备注
}
