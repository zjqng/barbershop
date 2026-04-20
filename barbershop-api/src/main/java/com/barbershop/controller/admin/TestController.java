package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import org.springframework.web.bind.annotation.*;

/**
 * 测试接口(无需认证)
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("Hello! 后端服务运行正常!");
    }

    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("pong");
    }
}
