package com.clouddrive.app.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class AuthConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

        //authorize requests
        http.authorizeHttpRequests(auth ->
                auth.requestMatchers("/", "/auth/**", "/register", "/files/**").permitAll()
                .anyRequest().authenticated());

        //login page
        http.formLogin(form ->
                form.loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                .defaultSuccessUrl("/files/dashboard", true)
                .failureUrl("/auth/login?error=true").permitAll());

        //logout page
        http.logout(logout -> logout.logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true").permitAll());

        return http.build();

    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }





}
