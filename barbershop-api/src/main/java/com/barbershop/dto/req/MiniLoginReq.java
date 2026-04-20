package com.barbershop.dto.req;

import lombok.Data;

/**
 * 小程序登录请求
 */
@Data
public class MiniLoginReq {

    private String code;      // 微信登录授权码
    private String phoneCode; // 微信手机号授权码
    private String nickname;  // 微信昵称
    private String avatarUrl; // 微信头像
}
