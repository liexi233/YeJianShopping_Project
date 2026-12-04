package com.yejian.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {
    @Bean
    //这里是类
    public PasswordEncoder passwordEncoder(){
        //配置规则
        return new BCryptPasswordEncoder(10);
        //10=2^10轮
        /*
        cost=10 的 BCrypt 算一次约 50–100ms，也就是每秒 10–20 次；MD5 每秒 10¹⁰ 次。差 8 个数量级——这就是「慢」本身就是安全性的意思。
         */
    }

}
