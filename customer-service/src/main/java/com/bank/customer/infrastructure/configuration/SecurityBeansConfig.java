package com.bank.customer.infrastructure.configuration;

@org.springframework.context.annotation.Configuration
public class SecurityBeansConfig {

    @org.springframework.context.annotation.Bean
    public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
    }
}
