package com.barbershop.config;

import com.barbershop.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Resource
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF
            .csrf().disable()
            // 禁用 Session
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 配置放行路径
            .authorizeHttpRequests(auth -> auth
                // 放行静态资源
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 放行静态资源
                .antMatchers("/css/**", "/js/**", "/images/**").permitAll()
                // 放行 Swagger
                .antMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // 放行登录接口
                .antMatchers("/admin/login", "/mini/login", "/mini/login/wx", "/test/**").permitAll()
                // 放行小程序公开接口
                .antMatchers("/mini/home/**").permitAll()
                .antMatchers("/mini/booking/services").permitAll()
                .antMatchers("/mini/booking/staffs").permitAll()
                .antMatchers("/mini/member/rechargeRules").permitAll()
                .antMatchers("/mini/product/list").permitAll()
                .antMatchers("/mini/product/detail/**").permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            // 添加 JWT 过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
