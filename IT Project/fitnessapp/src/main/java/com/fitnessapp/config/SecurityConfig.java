package com.fitnessapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

//配置类
@Configuration
public class SecurityConfig {

    //定义安全过滤器
    @Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf().disable()//禁用CSRF保护
        .authorizeHttpRequests()//授权HTTP请求
            .requestMatchers(
                "/", 
                "/register-login.html",
                "/main.html",
                "/workout-log.html",
                "/workout-history.html",
                "/profile.html",
                "/static/**",
                "/img/**",
                "/api/auth/**", 
                "/api/exercises/**",
                "/api/workouts/**",
                "/api/users/**"
            ).permitAll()
            .anyRequest().authenticated();
    return http.build();
}

}
