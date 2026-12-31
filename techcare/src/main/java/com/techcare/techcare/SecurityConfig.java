package com.techcare.techcare;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        String email = System.getenv("TECHCARE_ADMIN_EMAIL");
        String password = System.getenv("TECHCARE_ADMIN_PASSWORD");

        if (email == null || password == null ||
                email.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                "Super Admin environment variables are missing."
            );
        }

        var admin = User.withUsername(email)
                .password(passwordEncoder.encode(password))
                .roles("SUPER_ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/staff/login",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()
                .requestMatchers("/admin/**")
                .hasRole("SUPER_ADMIN")
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/staff/login")
                .loginProcessingUrl("/staff/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/admin/home", true)
                .failureUrl("/staff/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/staff/logout")
                .logoutSuccessUrl("/staff/login?logout")
            );

        return http.build();
    }
}