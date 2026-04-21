package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.common.util.JwtUtil;
import com.barbershop.dto.req.LoginReq;
import com.barbershop.dto.resp.LoginResp;
import com.barbershop.entity.AdminUser;
import com.barbershop.mapper.AdminUserMapper;
import com.barbershop.security.LoginUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Api(tags = "管理员登录")
@RestController
@RequestMapping("/admin")
public class LoginController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @ApiOperation("管理员登录")
    @PostMapping("/login")
    public Result<LoginResp> login(@RequestBody LoginReq req) {
        // 认证
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 查询用户
        AdminUser admin = adminUserMapper.selectOne(
            new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, req.getUsername())
        );

        // 生成 Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), admin.getRole());

        return Result.success(new LoginResp(token, admin.getId(), admin.getUsername(), null, null, admin.getRole()));
    }

    @ApiOperation("获取当前登录用户信息")
    @GetMapping("/info")
    public Result<AdminUser> getAdminInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) auth.getPrincipal();
            AdminUser admin = adminUserMapper.selectById(loginUser.getUserId());
            admin.setPassword(null); // 不返回密码
            return Result.success(admin);
        }
        return Result.error("未登录");
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<?> logout() {
        SecurityContextHolder.clearContext();
        return Result.success();
    }

    // 临时接口：用于测试，修改密码
    @ApiOperation("修改密码(临时测试用)")
    @PutMapping("/password")
    public Result<?> changePassword(@RequestParam String oldPwd, @RequestParam String newPwd) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) auth.getPrincipal();
            AdminUser admin = adminUserMapper.selectById(loginUser.getUserId());
            if (passwordEncoder.matches(oldPwd, admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode(newPwd));
                adminUserMapper.updateById(admin);
                return Result.success();
            }
            return Result.error("原密码错误");
        }
        return Result.error("未登录");
    }
}
