package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String openid;           // 微信openid
    private String nickname;         // 昵称
    private String avatarUrl;        // 头像
    private String phone;            // 手机号
    private Integer gender;          // 0未知 1男 2女
    private LocalDate birthday;      // 生日
    private Integer memberLevel;     // 会员等级 1普通 2银卡 3金卡
    private BigDecimal totalRecharge;// 累计充值
    private BigDecimal totalConsume; // 累计消费

    // 以下为非数据库字段，用于列表展示会员卡信息
    @TableField(exist = false)
    private String cardNo;           // 会员卡号

    @TableField(exist = false)
    private BigDecimal cardBalance;  // 会员卡余额
    private Integer status;          // 1正常 0禁用
    private java.math.BigDecimal annualConsume;     // 当年累计消费
    private java.time.LocalDate lastLevelEvalDate; // 上次等级评估日期

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
