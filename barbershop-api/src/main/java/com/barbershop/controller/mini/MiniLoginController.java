package com.barbershop.controller.mini;

import com.barbershop.common.result.Result;
import com.barbershop.common.util.JwtUtil;
import com.barbershop.dto.req.MiniLoginReq;
import com.barbershop.dto.resp.LoginResp;
import com.barbershop.entity.SysUser;
import com.barbershop.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@Api(tags = "小程序登录")
@RestController
@RequestMapping("/mini")
public class MiniLoginController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${wechat.appid}")
    private String appId;

    @Value("${wechat.secret}")
    private String appSecret;

    @ApiOperation("小程序登录")
    @PostMapping("/login")
    public Result<LoginResp> login(@RequestBody MiniLoginReq req) {
        String openid = getOpenidFromWechat(req.getCode());
        if (openid == null) {
            return Result.error("微信登录失败，请重试");
        }

        SysUser user = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getOpenid, openid)
        );

        if (user == null) {
            user = new SysUser();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setMemberLevel(1);
            user.setTotalRecharge(java.math.BigDecimal.ZERO);
            user.setTotalConsume(java.math.BigDecimal.ZERO);
            user.setStatus(1);
            sysUserMapper.insert(user);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getNickname(), "USER");
        return Result.success(new LoginResp(token, user.getId(), user.getNickname(), user.getAvatarUrl(), user.getPhone(), "USER"));
    }

    @ApiOperation("微信登录并完善信息")
    @PostMapping("/login/wx")
    public Result<LoginResp> loginWithWx(@RequestBody MiniLoginReq req) {
        String openid = getOpenidFromWechat(req.getCode());
        if (openid == null) {
            return Result.error("微信登录失败，请重试");
        }

        SysUser user = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getOpenid, openid)
        );

        boolean isNew = false;
        if (user == null) {
            user = new SysUser();
            user.setOpenid(openid);
            isNew = true;
        }

        // 同步昵称
        if (req.getNickname() != null && !req.getNickname().isEmpty()) {
            user.setNickname(req.getNickname());
        }
        // 同步头像
        if (req.getAvatarUrl() != null && !req.getAvatarUrl().isEmpty()) {
            user.setAvatarUrl(req.getAvatarUrl());
        }
        // 保存手机号
        if (req.getPhone() != null && !req.getPhone().isEmpty()) {
            user.setPhone(req.getPhone());
        }

        if (isNew) {
            user.setMemberLevel(1);
            user.setTotalRecharge(java.math.BigDecimal.ZERO);
            user.setTotalConsume(java.math.BigDecimal.ZERO);
            user.setStatus(1);
            sysUserMapper.insert(user);
        } else {
            sysUserMapper.updateById(user);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getNickname(), "USER");
        return Result.success(new LoginResp(token, user.getId(), user.getNickname(), user.getAvatarUrl(), user.getPhone(), "USER"));
    }

    private String getOpenidFromWechat(String code) {
        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
            );
            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);
            com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(response);
            if (json.containsKey("openid")) {
                return json.getString("openid");
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
