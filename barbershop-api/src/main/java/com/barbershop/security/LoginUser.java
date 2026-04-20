package com.barbershop.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录用户信息
 */
@Data
@AllArgsConstructor
public class LoginUser {

    private Long userId;      // 用户ID
    private String username;   // 用户名
    private String role;      // 角色
}
