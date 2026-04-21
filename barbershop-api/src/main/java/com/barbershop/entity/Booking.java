package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("booking")
public class Booking {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;         // 预约单号
    private Long userId;           // 用户ID
    private Long staffId;          // 理发师ID
    private Long serviceId;        // 服务项目ID
    private LocalDate bookDate;    // 预约日期
    private LocalTime bookTime;    // 预约时间
    private LocalTime bookEndTime; // 预计结束时间
    private Integer status;        // 1待确认 2已确认 3已完成 4已取消 5超时
    private String cancelReason;   // 取消原因
    private String remark;         // 备注

    @TableField(exist = false)
    private String serviceName;    // 服务名称（关联查询）

    @TableField(exist = false)
    private java.math.BigDecimal servicePrice; // 服务价格（关联查询）

    @TableField(exist = false)
    private String userNickname;   // 用户昵称（关联查询）

    @TableField(exist = false)
    private String userPhone;      // 用户手机号（关联查询）

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
