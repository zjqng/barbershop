package com.barbershop.dto.req;

import lombok.Data;

/**
 * 小程序登录请求
 */
@Data
public class MiniLoginReq {

    private String code;      // 微信登录授权码
    private String phoneCode; // 微信手机号授权码（已废弃，用 phone 代替）
    private String phone;     // 手机号
    private String nickname;  // 微信昵称
    private String avatarUrl; // 微信头像
}
