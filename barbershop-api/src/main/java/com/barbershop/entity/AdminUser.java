package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("admin_user")
public class AdminUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;       // 用户名
    private String password;       // 密码(加密)
    private String nickname;       // 昵称
    private String avatarUrl;      // 头像
    private String phone;          // 手机号
    private String role;           // 角色 ADMIN/MANAGER
    private Integer status;        // 1正常 0禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
