package com.barbershop.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResp {

    private String token;       // JWT Token
    private Long userId;       // 用户ID
    private String nickname;    // 昵称
    private String avatarUrl;   // 头像
    private String phone;       // 手机号
    private String role;       // 角色
}
