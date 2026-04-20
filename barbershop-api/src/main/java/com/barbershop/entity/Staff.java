package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("staff")
public class Staff {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;           // 姓名
    private String phone;          // 手机号
    private String avatarUrl;      // 头像
    private String jobNo;          // 工号
    private String position;       // 职位
    private Integer skillLevel;    // 技术等级 1初级 2中级 3高级
    private Integer status;        // 1在职 0离职

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
